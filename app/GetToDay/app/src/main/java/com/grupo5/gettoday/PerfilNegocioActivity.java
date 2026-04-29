package com.grupo5.gettoday;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.grupo5.gettoday.databinding.ActivityPerfilNegocioBinding;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilNegocioActivity extends BaseActivity {

    private ActivityPerfilNegocioBinding binding;

    private int idUsuario;
    private int idNegocio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityPerfilNegocioBinding.inflate(getLayoutInflater());
        getContenedor().addView(binding.getRoot());

        mostrarMenuNegocio(R.id.navPerfil);

        SharedPreferences sesion = getSharedPreferences("sesion", MODE_PRIVATE);
        idUsuario = sesion.getInt("idUsuario", -1);
        idNegocio = sesion.getInt("idNegocio", -1);

        cargarDatos();
        configurarBotones();
    }

    // Carga los datos del negocio y del propietario desde la API
    private void cargarDatos() {
        cargarDatosNegocio();
        cargarDatosUsuario();
    }

    private void cargarDatosNegocio() {
        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.DatosNegocio> llamada = api.getNegocio(idNegocio);

        llamada.enqueue(new Callback<ApiService.DatosNegocio>() {
            @Override
            public void onResponse(Call<ApiService.DatosNegocio> call,
                                   Response<ApiService.DatosNegocio> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiService.DatosNegocio datos = response.body();
                    binding.tvNombreNegocioPerfil.setText(datos.nombre_local);
                    binding.tvDireccionNegocioPerfil.setText(datos.direccion);
                    binding.tvDescripcionNegocioPerfil.setText(datos.descripcion);
                }
            }

            @Override
            public void onFailure(Call<ApiService.DatosNegocio> call, Throwable t) {
                Toast.makeText(PerfilNegocioActivity.this,
                        "No se pudieron cargar los datos del negocio",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarDatosUsuario() {
        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.DatosUsuario> llamada = api.getUsuario(idUsuario);

        llamada.enqueue(new Callback<ApiService.DatosUsuario>() {
            @Override
            public void onResponse(Call<ApiService.DatosUsuario> call,
                                   Response<ApiService.DatosUsuario> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiService.DatosUsuario datos = response.body();
                    binding.tvNombreUsuario.setText(datos.nombre_completo);
                    binding.tvEmailUsuario.setText(datos.email);
                    binding.tvTelefonoUsuario.setText(datos.telefono);
                }
            }

            @Override
            public void onFailure(Call<ApiService.DatosUsuario> call, Throwable t) {
                Toast.makeText(PerfilNegocioActivity.this,
                        "No se pudieron cargar los datos del propietario",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBotones() {

        // Botón editar: rellena los campos con los datos actuales
        binding.btnEditar.setOnClickListener(v -> {
            binding.etNombreNegocioEditar.setText(
                    binding.tvNombreNegocioPerfil.getText().toString());
            binding.etDireccionEditar.setText(
                    binding.tvDireccionNegocioPerfil.getText().toString());
            binding.etDescripcionEditar.setText(
                    binding.tvDescripcionNegocioPerfil.getText().toString());
            binding.etNombreUsuarioEditar.setText(
                    binding.tvNombreUsuario.getText().toString());
            binding.etTelefonoEditar.setText(
                    binding.tvTelefonoUsuario.getText().toString());

            binding.cardVista.setVisibility(View.GONE);
            binding.cardEdicion.setVisibility(View.VISIBLE);
            binding.cardEdicion.setAlpha(0f);
            binding.cardEdicion.animate().alpha(1f).setDuration(300).start();
        });

        // Botón cancelar: vuelve al modo vista sin guardar
        binding.btnCancelar.setOnClickListener(v -> {
            binding.cardEdicion.setVisibility(View.GONE);
            binding.cardVista.setVisibility(View.VISIBLE);
            binding.layoutNombreNegocioEditar.setError(null);
            binding.layoutDireccionEditar.setError(null);
            binding.layoutNombreUsuarioEditar.setError(null);
            binding.layoutTelefonoEditar.setError(null);
        });

        // Botón guardar: manda los datos al servidor
        // Hay que hacer DOS llamadas: una para el negocio y otra para el usuario
        binding.btnGuardar.setOnClickListener(v -> {
            if (validarFormulario()) {

                String nuevoNombreNegocio  = binding.etNombreNegocioEditar.getText().toString().trim();
                String nuevaDireccion      = binding.etDireccionEditar.getText().toString().trim();
                String nuevaDescripcion    = binding.etDescripcionEditar.getText().toString().trim();
                String nuevoNombreUsuario  = binding.etNombreUsuarioEditar.getText().toString().trim();
                String nuevoTelefono       = binding.etTelefonoEditar.getText().toString().trim();

                binding.btnGuardar.setEnabled(false);

                // Primera llamada: actualizar datos del negocio
                ApiService.PeticionActualizarNegocio peticionNegocio =
                        new ApiService.PeticionActualizarNegocio(
                                nuevoNombreNegocio, nuevaDireccion, nuevaDescripcion
                        );

                ApiService api = RetrofitClient.getApiService();
                Call<ApiService.RespuestaGeneral> llamadaNegocio =
                        api.actualizarNegocio(idNegocio, peticionNegocio);

                llamadaNegocio.enqueue(new Callback<ApiService.RespuestaGeneral>() {
                    @Override
                    public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                           Response<ApiService.RespuestaGeneral> response) {

                        if (response.isSuccessful() && response.body() != null
                                && response.body().exito) {

                            // Si el negocio se guardó bien, ahora actualizamos el usuario
                            ApiService.PeticionActualizarUsuario peticionUsuario =
                                    new ApiService.PeticionActualizarUsuario(
                                            nuevoNombreUsuario, nuevoTelefono
                                    );

                            Call<ApiService.RespuestaGeneral> llamadaUsuario =
                                    api.actualizarUsuario(idUsuario, peticionUsuario);

                            llamadaUsuario.enqueue(new Callback<ApiService.RespuestaGeneral>() {
                                @Override
                                public void onResponse(Call<ApiService.RespuestaGeneral> call2,
                                                       Response<ApiService.RespuestaGeneral> response2) {
                                    binding.btnGuardar.setEnabled(true);

                                    if (response2.isSuccessful() && response2.body() != null
                                            && response2.body().exito) {

                                        // Actualizamos los TextView del modo vista
                                        binding.tvNombreNegocioPerfil.setText(nuevoNombreNegocio);
                                        binding.tvDireccionNegocioPerfil.setText(nuevaDireccion);
                                        binding.tvDescripcionNegocioPerfil.setText(nuevaDescripcion);
                                        binding.tvNombreUsuario.setText(nuevoNombreUsuario);
                                        binding.tvTelefonoUsuario.setText(nuevoTelefono);

                                        // Actualizamos el nombre en sesión
                                        getSharedPreferences("sesion", MODE_PRIVATE)
                                                .edit()
                                                .putString("nombre", nuevoNombreUsuario)
                                                .apply();

                                        binding.cardEdicion.setVisibility(View.GONE);
                                        binding.cardVista.setVisibility(View.VISIBLE);

                                        Toast.makeText(PerfilNegocioActivity.this,
                                                "Datos actualizados correctamente",
                                                Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(PerfilNegocioActivity.this,
                                                "Error al guardar los datos del propietario",
                                                Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<ApiService.RespuestaGeneral> call2,
                                                      Throwable t) {
                                    binding.btnGuardar.setEnabled(true);
                                    Toast.makeText(PerfilNegocioActivity.this,
                                            "No se pudo conectar al servidor",
                                            Toast.LENGTH_SHORT).show();
                                }
                            });

                        } else {
                            binding.btnGuardar.setEnabled(true);
                            Toast.makeText(PerfilNegocioActivity.this,
                                    "Error al guardar los datos del negocio",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                        binding.btnGuardar.setEnabled(true);
                        Toast.makeText(PerfilNegocioActivity.this,
                                "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        // Botón cerrar sesión: borra la sesión y vuelve al login
        binding.btnCerrarSesion.setOnClickListener(v -> {
            getSharedPreferences("sesion", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private boolean validarFormulario() {
        boolean valido = true;

        if (binding.etNombreNegocioEditar.getText().toString().trim().isEmpty()) {
            binding.layoutNombreNegocioEditar.setError("Introduce el nombre del negocio");
            valido = false;
        } else {
            binding.layoutNombreNegocioEditar.setError(null);
        }

        if (binding.etDireccionEditar.getText().toString().trim().isEmpty()) {
            binding.layoutDireccionEditar.setError("Introduce la dirección");
            valido = false;
        } else {
            binding.layoutDireccionEditar.setError(null);
        }

        if (binding.etNombreUsuarioEditar.getText().toString().trim().isEmpty()) {
            binding.layoutNombreUsuarioEditar.setError("Introduce tu nombre");
            valido = false;
        } else {
            binding.layoutNombreUsuarioEditar.setError(null);
        }

        if (binding.etTelefonoEditar.getText().toString().trim().isEmpty()) {
            binding.layoutTelefonoEditar.setError("Introduce tu teléfono");
            valido = false;
        } else {
            binding.layoutTelefonoEditar.setError(null);
        }

        return valido;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}