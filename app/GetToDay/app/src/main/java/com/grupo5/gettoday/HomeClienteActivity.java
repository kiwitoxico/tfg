package com.grupo5.gettoday;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.widget.Toast;
import com.grupo5.gettoday.databinding.ActivityHomeClienteBinding;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeClienteActivity extends BaseActivity {

    private ActivityHomeClienteBinding binding;

    // Guardamos el id del cliente para las llamadas a la API
    private int idCliente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeClienteBinding.inflate(getLayoutInflater());
        getContenedor().addView(binding.getRoot());

        mostrarMenuCliente(R.id.navHome);

        // Cogemos el id del usuario de la sesión guardada en el login
        SharedPreferences sesion = getSharedPreferences("sesion", MODE_PRIVATE);
        idCliente = sesion.getInt("idUsuario", -1);

        configurarDatosCliente(sesion);
        configurarRecycler();
        cargarReservas();
        configurarBotones();
    }

    // Rellena los datos del cliente que ya guardamos en el login
    // No hace falta llamar a la API otra vez porque ya los tenemos
    private void configurarDatosCliente(SharedPreferences sesion) {
        String nombre = sesion.getString("nombre", "Usuario");
        binding.tvNombreCliente.setText(nombre);

        // El email y teléfono los cargamos desde la API
        cargarDatosUsuario();
    }

    // Llama a la API para obtener el email y teléfono del cliente
    private void cargarDatosUsuario() {
        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.DatosUsuario> llamada = api.getUsuario(idCliente);

        llamada.enqueue(new Callback<ApiService.DatosUsuario>() {
            @Override
            public void onResponse(Call<ApiService.DatosUsuario> call,
                                   Response<ApiService.DatosUsuario> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiService.DatosUsuario datos = response.body();
                    binding.tvNombreCliente.setText(datos.nombre_completo);
                    binding.tvEmailCliente.setText(datos.email);
                    binding.tvTelefonoCliente.setText(datos.telefono);
                }
            }

            @Override
            public void onFailure(Call<ApiService.DatosUsuario> call, Throwable t) {
                // Si falla ponemos los datos de la sesión al menos
                SharedPreferences sesion = getSharedPreferences("sesion", MODE_PRIVATE);
                binding.tvNombreCliente.setText(sesion.getString("nombre", ""));
                binding.tvEmailCliente.setText("");
                binding.tvTelefonoCliente.setText("");
            }
        });
    }

    private void configurarRecycler() {
        binding.recyclerReservas.setLayoutManager(new LinearLayoutManager(this));
    }

    // Carga las reservas del cliente desde la API
    private void cargarReservas() {
        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosCita>> llamada = api.getCitasCliente(idCliente);

        llamada.enqueue(new Callback<List<ApiService.DatosCita>>() {
            @Override
            public void onResponse(Call<List<ApiService.DatosCita>> call,
                                   Response<List<ApiService.DatosCita>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ApiService.DatosCita> citasApi = response.body();

                    if (citasApi.isEmpty()) {
                        binding.tvSinReservas.setVisibility(View.VISIBLE);
                        binding.recyclerReservas.setVisibility(View.GONE);
                        return;
                    }

                    // Convertimos los datos de la API al modelo del adapter
                    List<ReservaClienteAdapter.Cita> listaCitas = new ArrayList<>();
                    for (ApiService.DatosCita c : citasApi) {
                        // El servidor devuelve IDs, usamos los campos que tiene
                        // Los nombres de negocio/servicio/empleado los ponemos
                        // con el ID de momento hasta que el backend los incluya
                        ReservaClienteAdapter.Cita cita = new ReservaClienteAdapter.Cita(
                                c.id_cita,
                                "Negocio",           // el backend debería devolver el nombre
                                "Servicio #" + c.id_servicio,
                                "Empleado #" + c.id_empleado,
                                c.fecha,
                                c.hora_inicio,
                                c.estado
                        );
                        listaCitas.add(cita);
                    }

                    binding.tvSinReservas.setVisibility(View.GONE);
                    binding.recyclerReservas.setVisibility(View.VISIBLE);

                    ReservaClienteAdapter adapter = new ReservaClienteAdapter(
                            HomeClienteActivity.this, listaCitas
                    );
                    binding.recyclerReservas.setAdapter(adapter);

                } else {
                    binding.tvSinReservas.setVisibility(View.VISIBLE);
                    binding.recyclerReservas.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.DatosCita>> call, Throwable t) {
                binding.tvSinReservas.setVisibility(View.VISIBLE);
                binding.recyclerReservas.setVisibility(View.GONE);
                Toast.makeText(HomeClienteActivity.this,
                        "No se pudieron cargar las reservas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBotones() {
        binding.btnEditarPerfil.setOnClickListener(v -> {
            Intent intent = new Intent(this, PerfilClienteActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargamos los datos cada vez que volvemos a esta pantalla
        // por si el usuario editó su perfil
        cargarDatosUsuario();
        cargarReservas();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}