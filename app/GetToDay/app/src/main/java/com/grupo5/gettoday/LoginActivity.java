package com.grupo5.gettoday;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.grupo5.gettoday.databinding.ActivityLoginBinding;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        configurarBotones();
    }

    private void configurarBotones() {

        // ── BOTÓN ENTRAR ──────────────────────────────────────────
        binding.btnLogin.setOnClickListener(v -> {

            String email    = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString();

            // Validamos que los campos no estén vacíos
            if (email.isEmpty()) {
                binding.layoutEmail.setError("Introduce tu correo electrónico");
                return;
            }
            if (password.isEmpty()) {
                binding.layoutPassword.setError("Introduce tu contraseña");
                return;
            }

            binding.layoutEmail.setError(null);
            binding.layoutPassword.setError(null);

            // Creamos el objeto con los datos del login
            ApiService.PeticionLogin peticion =
                    new ApiService.PeticionLogin(email, password);

            // Llamamos al servidor usando Retrofit
            // Retrofit gestiona el hilo automáticamente,
            // no hace falta crear un Thread como con los Sockets
            ApiService api = RetrofitClient.getApiService();
            Call<ApiService.RespuestaLogin> llamada = api.login(peticion);

            llamada.enqueue(new Callback<ApiService.RespuestaLogin>() {

                // onResponse: el servidor ha respondido (puede ser éxito o error)
                @Override
                public void onResponse(Call<ApiService.RespuestaLogin> call,
                                       Response<ApiService.RespuestaLogin> response) {

                    if (response.isSuccessful() && response.body() != null) {

                        ApiService.RespuestaLogin datos = response.body();

                        // Guardamos el id del usuario en SharedPreferences
                        // para poder usarlo en el resto de pantallas
                        getSharedPreferences("sesion", MODE_PRIVATE)
                                .edit()
                                .putInt("idUsuario", datos.id)
                                .putString("nombre", datos.nombre)
                                .putString("rol", datos.rol)
                                .putInt("idNegocio", datos.id_negocio)
                                .apply();

                        // Navegamos a la pantalla correcta según el rol
                        if ("negocio".equals(datos.rol)) {
                            Intent intent = new Intent(
                                    LoginActivity.this, HomeNegocioActivity.class
                            );
                            startActivity(intent);
                        } else {
                            Intent intent = new Intent(
                                    LoginActivity.this, HomeClienteActivity.class
                            );
                            startActivity(intent);
                        }
                        finish();

                    } else {
                        // El servidor respondió pero con error (credenciales incorrectas)
                        binding.layoutEmail.setError("Email o contraseña incorrectos");
                        binding.layoutPassword.setError("Email o contraseña incorrectos");
                    }
                }

                // onFailure: no se pudo conectar al servidor (sin internet, servidor caído...)
                @Override
                public void onFailure(Call<ApiService.RespuestaLogin> call, Throwable t) {
                    Toast.makeText(
                            LoginActivity.this,
                            "No se puede conectar al servidor",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });

        // ── BOTÓN OLVIDÉ CONTRASEÑA ───────────────────────────────
        binding.btnForgotPassword.setOnClickListener(v -> {

            String email = binding.etEmail.getText().toString().trim();

            if (email.isEmpty()) {
                binding.layoutEmail.setError(
                        "Introduce tu email para recuperar la contraseña"
                );
                return;
            }

            // TODO: conectar con el servidor cuando implemente esta funcionalidad
            Toast.makeText(this,
                    "Se enviará un email de recuperación a " + email,
                    Toast.LENGTH_LONG).show();
        });

        // ── BOTÓN IR A REGISTRO ───────────────────────────────────
        binding.btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegistroActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}