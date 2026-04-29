package com.grupo5.gettoday;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.grupo5.gettoday.databinding.ActivityEmpleadosNegocioBinding;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmpleadosNegocioActivity extends BaseActivity {

    private ActivityEmpleadosNegocioBinding binding;

    private int idNegocio;
    private EmpleadoAdapter adapter;
    private List<EmpleadoAdapter.Empleado> listaEmpleados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityEmpleadosNegocioBinding.inflate(getLayoutInflater());
        getContenedor().addView(binding.getRoot());

        mostrarMenuNegocio(R.id.navEmpleados);

        SharedPreferences sesion = getSharedPreferences("sesion", MODE_PRIVATE);
        idNegocio = sesion.getInt("idNegocio", -1);

        listaEmpleados = new ArrayList<>();

        configurarRecycler();
        cargarEmpleados();
        configurarBotones();
    }

    private void configurarRecycler() {
        binding.recyclerEmpleados.setLayoutManager(new LinearLayoutManager(this));

        // Creamos el adapter con el listener de eliminar
        adapter = new EmpleadoAdapter(listaEmpleados, (empleado, position) -> {
            // Cuando pulsan eliminar llamamos a la API
            eliminarEmpleado(empleado, position);
        });

        binding.recyclerEmpleados.setAdapter(adapter);
    }

    // Carga la lista de empleados del negocio desde la API
    private void cargarEmpleados() {
        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosEmpleado>> llamada = api.getEmpleadosNegocio(idNegocio);

        llamada.enqueue(new Callback<List<ApiService.DatosEmpleado>>() {
            @Override
            public void onResponse(Call<List<ApiService.DatosEmpleado>> call,
                                   Response<List<ApiService.DatosEmpleado>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ApiService.DatosEmpleado> empleadosApi = response.body();

                    listaEmpleados.clear();

                    for (ApiService.DatosEmpleado e : empleadosApi) {
                        listaEmpleados.add(
                                new EmpleadoAdapter.Empleado(e.id_empleado, e.nombre)
                        );
                    }

                    adapter.actualizarLista(listaEmpleados);

                    // Mostramos u ocultamos el mensaje de "sin empleados"
                    if (listaEmpleados.isEmpty()) {
                        binding.tvSinEmpleados.setVisibility(View.VISIBLE);
                        binding.recyclerEmpleados.setVisibility(View.GONE);
                    } else {
                        binding.tvSinEmpleados.setVisibility(View.GONE);
                        binding.recyclerEmpleados.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.DatosEmpleado>> call, Throwable t) {
                Toast.makeText(EmpleadosNegocioActivity.this,
                        "No se pudieron cargar los empleados", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Llama a la API para crear un empleado nuevo
    private void guardarEmpleado(String nombre) {
        ApiService.PeticionEmpleado peticion =
                new ApiService.PeticionEmpleado(idNegocio, nombre);

        binding.btnGuardarEmpleado.setEnabled(false);

        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.RespuestaGeneral> llamada = api.crearEmpleado(peticion);

        llamada.enqueue(new Callback<ApiService.RespuestaGeneral>() {
            @Override
            public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                   Response<ApiService.RespuestaGeneral> response) {
                binding.btnGuardarEmpleado.setEnabled(true);

                if (response.isSuccessful() && response.body() != null
                        && response.body().exito) {

                    Toast.makeText(EmpleadosNegocioActivity.this,
                            nombre + " añadido correctamente", Toast.LENGTH_SHORT).show();

                    // Ocultamos el formulario y limpiamos el campo
                    binding.cardFormEmpleado.setVisibility(View.GONE);
                    binding.etNombreEmpleado.setText("");

                    // Recargamos la lista desde la API para tener el ID real del nuevo empleado
                    cargarEmpleados();
                } else {
                    Toast.makeText(EmpleadosNegocioActivity.this,
                            "Error al añadir el empleado", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                binding.btnGuardarEmpleado.setEnabled(true);
                Toast.makeText(EmpleadosNegocioActivity.this,
                        "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Llama a la API para eliminar un empleado
    private void eliminarEmpleado(EmpleadoAdapter.Empleado empleado, int position) {
        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.RespuestaGeneral> llamada =
                api.eliminarEmpleado(empleado.getIdEmpleado());

        llamada.enqueue(new Callback<ApiService.RespuestaGeneral>() {
            @Override
            public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                   Response<ApiService.RespuestaGeneral> response) {

                if (response.isSuccessful() && response.body() != null
                        && response.body().exito) {

                    Toast.makeText(EmpleadosNegocioActivity.this,
                            empleado.getNombre() + " eliminado", Toast.LENGTH_SHORT).show();

                    // Si no quedan empleados mostramos el mensaje vacío
                    if (listaEmpleados.isEmpty()) {
                        binding.tvSinEmpleados.setVisibility(View.VISIBLE);
                        binding.recyclerEmpleados.setVisibility(View.GONE);
                    }
                } else {
                    // Si el servidor falla volvemos a cargar la lista
                    // porque el adapter ya quitó el item visualmente
                    cargarEmpleados();
                    Toast.makeText(EmpleadosNegocioActivity.this,
                            "Error al eliminar el empleado", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                // Si falla recargamos la lista porque el adapter ya quitó el item
                cargarEmpleados();
                Toast.makeText(EmpleadosNegocioActivity.this,
                        "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBotones() {

        // Botón añadir: muestra el formulario
        binding.btnAnadirEmpleado.setOnClickListener(v -> {
            binding.etNombreEmpleado.setText("");
            binding.layoutNombreEmpleado.setError(null);

            binding.cardFormEmpleado.setVisibility(View.VISIBLE);
            binding.cardFormEmpleado.setAlpha(0f);
            binding.cardFormEmpleado.animate().alpha(1f).setDuration(300).start();
        });

        // Botón cancelar: oculta el formulario
        binding.btnCancelarEmpleado.setOnClickListener(v -> {
            binding.cardFormEmpleado.setVisibility(View.GONE);
            binding.etNombreEmpleado.setText("");
            binding.layoutNombreEmpleado.setError(null);
        });

        // Botón guardar: valida y llama a la API
        binding.btnGuardarEmpleado.setOnClickListener(v -> {
            String nombre = binding.etNombreEmpleado.getText().toString().trim();

            if (nombre.isEmpty()) {
                binding.layoutNombreEmpleado.setError("Introduce el nombre del empleado");
                return;
            }

            binding.layoutNombreEmpleado.setError(null);
            guardarEmpleado(nombre);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}