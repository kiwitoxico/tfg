package com.grupo5.gettoday;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.grupo5.gettoday.databinding.ActivityPerfilClienteBinding;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilClienteActivity extends BaseActivity {

    private ActivityPerfilClienteBinding binding;

    private int idCliente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityPerfilClienteBinding.inflate(getLayoutInflater());
        getContenedor().addView(binding.getRoot());

        mostrarMenuCliente(R.id.navPerfil);

        SharedPreferences sesion = getSharedPreferences("sesion", MODE_PRIVATE);
        idCliente = sesion.getInt("idUsuario", -1);

        cargarDatosCliente();
        configurarBotones();
    }

    // Carga los datos del cliente desde la API y los muestra en pantalla
    private void cargarDatosCliente() {
        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.DatosUsuario> llamada = api.getUsuario(idCliente);

        llamada.enqueue(new Callback<ApiService.DatosUsuario>() {
            @Override
            public void onResponse(Call<ApiService.DatosUsuario> call,
                                   Response<ApiService.DatosUsuario> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiService.DatosUsuario datos = response.body();
                    binding.tvNombrePerfil.setText(datos.nombre_completo);
                    binding.tvEmailPerfil.setText(datos.email);
                    binding.tvTelefonoPerfil.setText(datos.telefono);
                } else {
                    Toast.makeText(PerfilClienteActivity.this,
                            "Error al cargar los datos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.DatosUsuario> call, Throwable t) {
                Toast.makeText(PerfilClienteActivity.this,
                        "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBotones() {

        // Botón editar: muestra el formulario de edición con los datos actuales
        binding.btnEditar.setOnClickListener(v -> {
            binding.etNombreEditar.setText(binding.tvNombrePerfil.getText().toString());
            binding.etTelefonoEditar.setText(binding.tvTelefonoPerfil.getText().toString());

            binding.cardVista.setVisibility(View.GONE);
            binding.cardEdicion.setVisibility(View.VISIBLE);
            binding.cardEdicion.setAlpha(0f);
            binding.cardEdicion.animate().alpha(1f).setDuration(300).start();
        });

        // Botón cancelar: vuelve al modo vista sin guardar nada
        binding.btnCancelar.setOnClickListener(v -> {
            binding.cardEdicion.setVisibility(View.GONE);
            binding.cardVista.setVisibility(View.VISIBLE);
            binding.layoutNombreEditar.setError(null);
            binding.layoutTelefonoEditar.setError(null);
        });

        // Botón guardar: manda los datos nuevos al servidor
        binding.btnGuardar.setOnClickListener(v -> {

            String nuevoNombre   = binding.etNombreEditar.getText().toString().trim();
            String nuevoTelefono = binding.etTelefonoEditar.getText().toString().trim();

            if (nuevoNombre.isEmpty()) {
                binding.layoutNombreEditar.setError("Introduce tu nombre");
                return;
            }
            if (nuevoTelefono.isEmpty()) {
                binding.layoutTelefonoEditar.setError("Introduce tu teléfono");
                return;
            }

            binding.layoutNombreEditar.setError(null);
            binding.layoutTelefonoEditar.setError(null);

            // Desactivamos el botón para que no lo pulse dos veces
            binding.btnGuardar.setEnabled(false);

            ApiService.PeticionActualizarUsuario peticion =
                    new ApiService.PeticionActualizarUsuario(nuevoNombre, nuevoTelefono);

            ApiService api = RetrofitClient.getApiService();
            Call<ApiService.RespuestaGeneral> llamada =
                    api.actualizarUsuario(idCliente, peticion);

            llamada.enqueue(new Callback<ApiService.RespuestaGeneral>() {
                @Override
                public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                       Response<ApiService.RespuestaGeneral> response) {
                    binding.btnGuardar.setEnabled(true);

                    if (response.isSuccessful() && response.body() != null
                            && response.body().exito) {

                        // Actualizamos los TextView del modo vista con los nuevos datos
                        binding.tvNombrePerfil.setText(nuevoNombre);
                        binding.tvTelefonoPerfil.setText(nuevoTelefono);

                        // Actualizamos también el nombre guardado en sesión
                        getSharedPreferences("sesion", MODE_PRIVATE)
                                .edit()
                                .putString("nombre", nuevoNombre)
                                .apply();

                        // Volvemos al modo vista
                        binding.cardEdicion.setVisibility(View.GONE);
                        binding.cardVista.setVisibility(View.VISIBLE);

                        Toast.makeText(PerfilClienteActivity.this,
                                "Datos actualizados correctamente", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(PerfilClienteActivity.this,
                                "Error al guardar los datos", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                    binding.btnGuardar.setEnabled(true);
                    Toast.makeText(PerfilClienteActivity.this,
                            "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Botón cerrar sesión: borra la sesión y vuelve al login
        binding.btnCerrarSesion.setOnClickListener(v -> {

            // Borramos todos los datos de sesión guardados
            getSharedPreferences("sesion", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            // Vamos al login y limpiamos toda la pila de Activities
            // para que el usuario no pueda volver atrás con el botón Back
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}