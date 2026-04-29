package com.grupo5.gettoday;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.grupo5.gettoday.databinding.ActivityHomeNegocioBinding;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeNegocioActivity extends BaseActivity {

    private ActivityHomeNegocioBinding binding;

    private int idNegocio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeNegocioBinding.inflate(getLayoutInflater());
        getContenedor().addView(binding.getRoot());

        mostrarMenuNegocio(R.id.navHome);

        // El id del negocio lo guardamos en el login junto al del usuario
        SharedPreferences sesion = getSharedPreferences("sesion", MODE_PRIVATE);
        idNegocio = sesion.getInt("idNegocio", -1);

        cargarDatosNegocio();
        configurarRecycler();
        cargarReservasConfirmadas();
        configurarBotones();
    }

    // Carga los datos del negocio desde la API
    private void cargarDatosNegocio() {
        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.DatosNegocio> llamada = api.getNegocio(idNegocio);

        llamada.enqueue(new Callback<ApiService.DatosNegocio>() {
            @Override
            public void onResponse(Call<ApiService.DatosNegocio> call,
                                   Response<ApiService.DatosNegocio> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiService.DatosNegocio datos = response.body();
                    binding.tvNombreNegocio.setText(datos.nombre_local);
                    binding.tvDireccionNegocio.setText(datos.direccion);
                    binding.tvDescripcionNegocio.setText(datos.descripcion);
                }
            }

            @Override
            public void onFailure(Call<ApiService.DatosNegocio> call, Throwable t) {
                Toast.makeText(HomeNegocioActivity.this,
                        "No se pudieron cargar los datos del negocio",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarRecycler() {
        binding.recyclerReservas.setLayoutManager(new LinearLayoutManager(this));
    }

    // Carga las citas confirmadas del negocio (las que van a venir hoy)
    private void cargarReservasConfirmadas() {
        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosCita>> llamada = api.getCitasNegocio(idNegocio, "confirmada");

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

                    List<ReservaNegocioAdapter.ReservaNegocio> listaReservas = new ArrayList<>();
                    for (ApiService.DatosCita c : citasApi) {
                        ReservaNegocioAdapter.ReservaNegocio reserva =
                                new ReservaNegocioAdapter.ReservaNegocio(
                                        c.id_cita,
                                        "Cliente #" + c.id_cliente,
                                        "Servicio #" + c.id_servicio,
                                        "Empleado #" + c.id_empleado,
                                        c.fecha,
                                        c.hora_inicio,
                                        c.estado
                                );
                        listaReservas.add(reserva);
                    }

                    binding.tvSinReservas.setVisibility(View.GONE);
                    binding.recyclerReservas.setVisibility(View.VISIBLE);

                    // En el home solo mostramos la lista, sin botones de acción
                    // Los botones de completar/no presentado están en PeticionesNegocioActivity
                    ReservaNegocioAdapter adapter = new ReservaNegocioAdapter(
                            HomeNegocioActivity.this, listaReservas, null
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
                Toast.makeText(HomeNegocioActivity.this,
                        "No se pudieron cargar las reservas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBotones() {
        binding.btnEditarNegocio.setOnClickListener(v -> {
            Intent intent = new Intent(this, PerfilNegocioActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargamos al volver de editar el perfil
        cargarDatosNegocio();
        cargarReservasConfirmadas();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}