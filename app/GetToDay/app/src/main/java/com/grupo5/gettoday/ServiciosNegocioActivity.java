package com.grupo5.gettoday;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.grupo5.gettoday.databinding.ActivityServiciosNegocioBinding;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ServiciosNegocioActivity extends BaseActivity {

    private ActivityServiciosNegocioBinding binding;

    private int idNegocio;
    private ServicioAdapter adapter;
    private List<ServicioAdapter.Servicio> listaServicios;

    // Controla si el formulario está en modo crear o editar
    private boolean modoEdicion = false;
    private int idServicioEditando = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityServiciosNegocioBinding.inflate(getLayoutInflater());
        getContenedor().addView(binding.getRoot());

        mostrarMenuNegocio(R.id.navServicios);

        SharedPreferences sesion = getSharedPreferences("sesion", MODE_PRIVATE);
        idNegocio = sesion.getInt("idNegocio", -1);

        listaServicios = new ArrayList<>();

        configurarRecycler();
        cargarServicios();
        configurarBotones();
    }

    private void configurarRecycler() {
        binding.recyclerServicios.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ServicioAdapter(listaServicios, new ServicioAdapter.OnServicioListener() {

            // Botón editar de cada item: rellena el formulario con los datos del servicio
            @Override
            public void onEditar(ServicioAdapter.Servicio servicio) {
                modoEdicion = true;
                idServicioEditando = servicio.getIdServicio();

                binding.tvTituloFormServicio.setText("Editar servicio");
                binding.etNombreServicio.setText(servicio.getNombreServicio());
                binding.etDescripcionServicio.setText(servicio.getDescripcion());
                binding.etPrecioServicio.setText(String.valueOf(servicio.getPrecio()));
                binding.etDuracionServicio.setText(String.valueOf(servicio.getDuracionMinutos()));

                mostrarFormulario();
            }

            // Botón eliminar de cada item: llama a la API
            @Override
            public void onEliminar(ServicioAdapter.Servicio servicio, int position) {
                eliminarServicio(servicio, position);
            }

            // Botón horarios: de momento aún no está implementado
            @Override
            public void onGestionarHorarios(ServicioAdapter.Servicio servicio) {
                Toast.makeText(ServiciosNegocioActivity.this,
                        "Gestión de horarios próximamente", Toast.LENGTH_SHORT).show();
            }
        });

        binding.recyclerServicios.setAdapter(adapter);
    }

    // Carga la lista de servicios del negocio desde la API
    private void cargarServicios() {
        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosServicio>> llamada = api.getServiciosNegocio(idNegocio);

        llamada.enqueue(new Callback<List<ApiService.DatosServicio>>() {
            @Override
            public void onResponse(Call<List<ApiService.DatosServicio>> call,
                                   Response<List<ApiService.DatosServicio>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ApiService.DatosServicio> serviciosApi = response.body();

                    listaServicios.clear();

                    for (ApiService.DatosServicio s : serviciosApi) {
                        listaServicios.add(new ServicioAdapter.Servicio(
                                s.id_servicio,
                                s.nombre_servicio,
                                "",   // descripcion: si el backend no la devuelve la dejamos vacía
                                s.precio,
                                s.duracion_minutos
                        ));
                    }

                    adapter.actualizarLista(listaServicios);

                    if (listaServicios.isEmpty()) {
                        binding.tvSinServicios.setVisibility(View.VISIBLE);
                        binding.recyclerServicios.setVisibility(View.GONE);
                    } else {
                        binding.tvSinServicios.setVisibility(View.GONE);
                        binding.recyclerServicios.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.DatosServicio>> call, Throwable t) {
                Toast.makeText(ServiciosNegocioActivity.this,
                        "No se pudieron cargar los servicios", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Crea un servicio nuevo en la API
    private void crearServicio(String nombre, String descripcion, int precio, int duracion) {
        ApiService.PeticionServicio peticion = new ApiService.PeticionServicio();
        peticion.id_negocio       = idNegocio;
        peticion.nombre_servicio  = nombre;
        peticion.precio           = precio;
        peticion.duracion_minutos = duracion;

        binding.btnGuardarServicio.setEnabled(false);

        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.RespuestaGeneral> llamada = api.crearServicio(peticion);

        llamada.enqueue(new Callback<ApiService.RespuestaGeneral>() {
            @Override
            public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                   Response<ApiService.RespuestaGeneral> response) {
                binding.btnGuardarServicio.setEnabled(true);

                if (response.isSuccessful() && response.body() != null
                        && response.body().exito) {
                    Toast.makeText(ServiciosNegocioActivity.this,
                            "Servicio añadido correctamente", Toast.LENGTH_SHORT).show();
                    binding.cardFormServicio.setVisibility(View.GONE);
                    limpiarFormulario();
                    cargarServicios();
                } else {
                    Toast.makeText(ServiciosNegocioActivity.this,
                            "Error al añadir el servicio", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                binding.btnGuardarServicio.setEnabled(true);
                Toast.makeText(ServiciosNegocioActivity.this,
                        "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Actualiza un servicio existente en la API
    private void actualizarServicio(String nombre, String descripcion, int precio, int duracion) {
        ApiService.PeticionServicio peticion = new ApiService.PeticionServicio();
        peticion.id_negocio       = idNegocio;
        peticion.nombre_servicio  = nombre;
        peticion.precio           = precio;
        peticion.duracion_minutos = duracion;

        binding.btnGuardarServicio.setEnabled(false);

        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.RespuestaGeneral> llamada =
                api.actualizarServicio(idServicioEditando, peticion);

        llamada.enqueue(new Callback<ApiService.RespuestaGeneral>() {
            @Override
            public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                   Response<ApiService.RespuestaGeneral> response) {
                binding.btnGuardarServicio.setEnabled(true);

                if (response.isSuccessful() && response.body() != null
                        && response.body().exito) {
                    Toast.makeText(ServiciosNegocioActivity.this,
                            "Servicio actualizado correctamente", Toast.LENGTH_SHORT).show();
                    binding.cardFormServicio.setVisibility(View.GONE);
                    limpiarFormulario();
                    modoEdicion = false;
                    idServicioEditando = -1;
                    cargarServicios();
                } else {
                    Toast.makeText(ServiciosNegocioActivity.this,
                            "Error al actualizar el servicio", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                binding.btnGuardarServicio.setEnabled(true);
                Toast.makeText(ServiciosNegocioActivity.this,
                        "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Elimina un servicio en la API
    private void eliminarServicio(ServicioAdapter.Servicio servicio, int position) {
        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.RespuestaGeneral> llamada =
                api.eliminarServicio(servicio.getIdServicio());

        llamada.enqueue(new Callback<ApiService.RespuestaGeneral>() {
            @Override
            public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                   Response<ApiService.RespuestaGeneral> response) {

                if (response.isSuccessful() && response.body() != null
                        && response.body().exito) {
                    Toast.makeText(ServiciosNegocioActivity.this,
                            "Servicio eliminado", Toast.LENGTH_SHORT).show();

                    if (listaServicios.isEmpty()) {
                        binding.tvSinServicios.setVisibility(View.VISIBLE);
                        binding.recyclerServicios.setVisibility(View.GONE);
                    }
                } else {
                    cargarServicios();
                    Toast.makeText(ServiciosNegocioActivity.this,
                            "Error al eliminar el servicio", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                cargarServicios();
                Toast.makeText(ServiciosNegocioActivity.this,
                        "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBotones() {

        // Botón añadir: muestra el formulario en modo crear
        binding.btnAnadirServicio.setOnClickListener(v -> {
            modoEdicion = false;
            idServicioEditando = -1;
            limpiarFormulario();
            binding.tvTituloFormServicio.setText("Nuevo servicio");
            mostrarFormulario();
        });

        // Botón cancelar: oculta el formulario
        binding.btnCancelarServicio.setOnClickListener(v -> {
            binding.cardFormServicio.setVisibility(View.GONE);
            limpiarFormulario();
            modoEdicion = false;
            idServicioEditando = -1;
        });

        // Botón guardar: valida y llama a la API según el modo
        binding.btnGuardarServicio.setOnClickListener(v -> {
            if (validarFormulario()) {
                String nombre      = binding.etNombreServicio.getText().toString().trim();
                String descripcion = binding.etDescripcionServicio.getText().toString().trim();
                int precio         = Integer.parseInt(binding.etPrecioServicio.getText().toString().trim());
                int duracion       = Integer.parseInt(binding.etDuracionServicio.getText().toString().trim());

                if (modoEdicion) {
                    actualizarServicio(nombre, descripcion, precio, duracion);
                } else {
                    crearServicio(nombre, descripcion, precio, duracion);
                }
            }
        });
    }

    private boolean validarFormulario() {
        boolean valido = true;

        if (binding.etNombreServicio.getText().toString().trim().isEmpty()) {
            binding.layoutNombreServicio.setError("Introduce el nombre del servicio");
            valido = false;
        } else {
            binding.layoutNombreServicio.setError(null);
        }

        if (binding.etPrecioServicio.getText().toString().trim().isEmpty()) {
            binding.layoutPrecioServicio.setError("Introduce el precio");
            valido = false;
        } else {
            binding.layoutPrecioServicio.setError(null);
        }

        if (binding.etDuracionServicio.getText().toString().trim().isEmpty()) {
            binding.layoutDuracionServicio.setError("Introduce la duración en minutos");
            valido = false;
        } else {
            binding.layoutDuracionServicio.setError(null);
        }

        return valido;
    }

    private void limpiarFormulario() {
        binding.etNombreServicio.setText("");
        binding.etDescripcionServicio.setText("");
        binding.etPrecioServicio.setText("");
        binding.etDuracionServicio.setText("");
        binding.layoutNombreServicio.setError(null);
        binding.layoutPrecioServicio.setError(null);
        binding.layoutDuracionServicio.setError(null);
    }

    private void mostrarFormulario() {
        binding.cardFormServicio.setVisibility(View.VISIBLE);
        binding.cardFormServicio.setAlpha(0f);
        binding.cardFormServicio.animate().alpha(1f).setDuration(300).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}