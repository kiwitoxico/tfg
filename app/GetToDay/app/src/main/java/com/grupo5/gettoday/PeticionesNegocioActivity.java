package com.grupo5.gettoday;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.tabs.TabLayout;
import com.grupo5.gettoday.databinding.ActivityPeticionesNegocioBinding;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PeticionesNegocioActivity extends BaseActivity {

    private ActivityPeticionesNegocioBinding binding;

    private int idNegocio;
    private int pestanaActiva = 0;

    private static final String[] PESTANAS = {
            "Pendientes",
            "Confirmadas",
            "Historial"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityPeticionesNegocioBinding.inflate(getLayoutInflater());
        getContenedor().addView(binding.getRoot());

        mostrarMenuNegocio(R.id.navGestionCitas);

        SharedPreferences sesion = getSharedPreferences("sesion", MODE_PRIVATE);
        idNegocio = sesion.getInt("idNegocio", -1);

        configurarPestanas();
        configurarRecycler();
        cargarCitas(pestanaActiva);
    }

    private void configurarPestanas() {
        for (String pestana : PESTANAS) {
            binding.tabsEstado.addTab(binding.tabsEstado.newTab().setText(pestana));
        }

        binding.tabsEstado.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                pestanaActiva = tab.getPosition();
                cargarCitas(pestanaActiva);
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void configurarRecycler() {
        binding.recyclerCitas.setLayoutManager(new LinearLayoutManager(this));
    }

    // Carga las citas según la pestaña activa
    private void cargarCitas(int posicion) {
        binding.recyclerCitas.setAdapter(null);
        binding.tvSinCitas.setVisibility(View.GONE);

        if (posicion == 0) {
            // Pestaña Pendientes: usamos PeticionAdapter con botones aceptar/rechazar
            cargarPendientes();
        } else if (posicion == 1) {
            // Pestaña Confirmadas: usamos ReservaNegocioAdapter con botones completar/no presentado
            cargarPorEstado("confirmada");
        } else {
            // Pestaña Historial: cargamos completadas, canceladas y no_presentado
            // El backend puede filtrar por "historial" o podemos hacer 3 llamadas
            // De momento llamamos con "completada" y el servidor debería devolver el historial
            cargarPorEstado("completada");
        }
    }

    // Carga las citas pendientes y las muestra con el PeticionAdapter
    private void cargarPendientes() {
        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosCita>> llamada =
                api.getCitasNegocio(idNegocio, "pendiente");

        llamada.enqueue(new Callback<List<ApiService.DatosCita>>() {
            @Override
            public void onResponse(Call<List<ApiService.DatosCita>> call,
                                   Response<List<ApiService.DatosCita>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ApiService.DatosCita> citasApi = response.body();

                    if (citasApi.isEmpty()) {
                        binding.tvSinCitas.setText("No hay citas pendientes de revisar");
                        binding.tvSinCitas.setVisibility(View.VISIBLE);
                        return;
                    }

                    List<PeticionAdapter.Peticion> listaPeticiones = new ArrayList<>();
                    for (ApiService.DatosCita c : citasApi) {
                        listaPeticiones.add(new PeticionAdapter.Peticion(
                                c.id_cita,
                                "Cliente #" + c.id_cliente,
                                "Servicio #" + c.id_servicio,
                                "Empleado #" + c.id_empleado,
                                c.fecha,
                                c.hora_inicio
                        ));
                    }

                    PeticionAdapter adapter = new PeticionAdapter(
                            listaPeticiones,
                            new PeticionAdapter.OnPeticionListener() {
                                @Override
                                public void onAceptar(PeticionAdapter.Peticion peticion) {
                                    cambiarEstadoCita(peticion.getIdCita(), "confirmada");
                                }

                                @Override
                                public void onRechazar(PeticionAdapter.Peticion peticion) {
                                    cambiarEstadoCita(peticion.getIdCita(), "cancelada");
                                }
                            }
                    );

                    binding.recyclerCitas.setAdapter(adapter);

                } else {
                    binding.tvSinCitas.setText("No hay citas pendientes de revisar");
                    binding.tvSinCitas.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.DatosCita>> call, Throwable t) {
                Toast.makeText(PeticionesNegocioActivity.this,
                        "No se pudieron cargar las citas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Carga citas por estado y las muestra con el ReservaNegocioAdapter
    // Se usa para la pestaña Confirmadas y la de Historial
    private void cargarPorEstado(String estado) {
        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosCita>> llamada =
                api.getCitasNegocio(idNegocio, estado);

        llamada.enqueue(new Callback<List<ApiService.DatosCita>>() {
            @Override
            public void onResponse(Call<List<ApiService.DatosCita>> call,
                                   Response<List<ApiService.DatosCita>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ApiService.DatosCita> citasApi = response.body();

                    if (citasApi.isEmpty()) {
                        String mensaje = estado.equals("confirmada")
                                ? "No hay citas confirmadas"
                                : "El historial está vacío";
                        binding.tvSinCitas.setText(mensaje);
                        binding.tvSinCitas.setVisibility(View.VISIBLE);
                        return;
                    }

                    List<ReservaNegocioAdapter.ReservaNegocio> listaReservas = new ArrayList<>();
                    for (ApiService.DatosCita c : citasApi) {
                        listaReservas.add(new ReservaNegocioAdapter.ReservaNegocio(
                                c.id_cita,
                                "Cliente #" + c.id_cliente,
                                "Servicio #" + c.id_servicio,
                                "Empleado #" + c.id_empleado,
                                c.fecha,
                                c.hora_inicio,
                                c.estado
                        ));
                    }

                    ReservaNegocioAdapter adapter = new ReservaNegocioAdapter(
                            PeticionesNegocioActivity.this,
                            listaReservas,
                            new ReservaNegocioAdapter.OnReservaListener() {
                                @Override
                                public void onCompletar(ReservaNegocioAdapter.ReservaNegocio reserva) {
                                    cambiarEstadoCita(reserva.getIdCita(), "completada");
                                }

                                @Override
                                public void onNoPresento(ReservaNegocioAdapter.ReservaNegocio reserva) {
                                    cambiarEstadoCita(reserva.getIdCita(), "no_presentado");
                                }
                            }
                    );

                    binding.recyclerCitas.setAdapter(adapter);

                } else {
                    String mensaje = estado.equals("confirmada")
                            ? "No hay citas confirmadas"
                            : "El historial está vacío";
                    binding.tvSinCitas.setText(mensaje);
                    binding.tvSinCitas.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.DatosCita>> call, Throwable t) {
                Toast.makeText(PeticionesNegocioActivity.this,
                        "No se pudieron cargar las citas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Cambia el estado de una cita en el servidor y recarga la lista
    private void cambiarEstadoCita(int idCita, String nuevoEstado) {
        ApiService.PeticionEstadoCita peticion =
                new ApiService.PeticionEstadoCita(nuevoEstado);

        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.RespuestaGeneral> llamada =
                api.actualizarEstadoCita(idCita, peticion);

        llamada.enqueue(new Callback<ApiService.RespuestaGeneral>() {
            @Override
            public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                   Response<ApiService.RespuestaGeneral> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().exito) {
                    // Recargamos la pestaña actual para reflejar el cambio
                    cargarCitas(pestanaActiva);
                } else {
                    Toast.makeText(PeticionesNegocioActivity.this,
                            "Error al actualizar la cita", Toast.LENGTH_SHORT).show();
                    cargarCitas(pestanaActiva);
                }
            }

            @Override
            public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                Toast.makeText(PeticionesNegocioActivity.this,
                        "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
                cargarCitas(pestanaActiva);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}