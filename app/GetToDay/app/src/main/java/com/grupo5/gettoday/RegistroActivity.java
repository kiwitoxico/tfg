package com.grupo5.gettoday;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.grupo5.gettoday.databinding.ActivityRegistroBinding;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroActivity extends AppCompatActivity {

    private ActivityRegistroBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegistroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configurarToggleRol();
        configurarBotones();
    }

    private void configurarToggleRol() {

        binding.toggleRol.addOnButtonCheckedListener((group, checkedId, isChecked) -> {

            if (!isChecked) return;

            if (checkedId == R.id.btnRolNegocio) {
                binding.cardDatosNegocio.setVisibility(View.VISIBLE);
                binding.cardDatosNegocio.setAlpha(0f);
                binding.cardDatosNegocio.animate().alpha(1f).setDuration(300).start();

            } else if (checkedId == R.id.btnRolCliente) {
                binding.cardDatosNegocio.setVisibility(View.GONE);
            }
        });
    }

    private void configurarBotones() {

        // ── BOTÓN VOLVER ──────────────────────────────────────────
        binding.btnVolver.setOnClickListener(v -> finish());

        // ── BOTÓN CREAR CUENTA ────────────────────────────────────
        binding.btnCrearCuenta.setOnClickListener(v -> {
            if (validarFormulario()) {
                enviarRegistro();
            }
        });
    }

    private void enviarRegistro() {

        // Recogemos todos los valores del formulario
        ApiService.PeticionRegistro peticion = new ApiService.PeticionRegistro();
        peticion.nombre        = binding.etNombre.getText().toString().trim();
        peticion.email         = binding.etEmail.getText().toString().trim();
        peticion.telefono      = binding.etTelefono.getText().toString().trim();
        peticion.password      = binding.etPassword.getText().toString();

        // El rol depende del botón seleccionado
        if (binding.toggleRol.getCheckedButtonId() == R.id.btnRolNegocio) {
            peticion.rol          = "negocio";
            peticion.nombreLocal  = binding.etNombreLocal.getText().toString().trim();
            peticion.direccion    = binding.etDireccion.getText().toString().trim();
            peticion.descripcion  = binding.etDescripcion.getText().toString().trim();
        } else {
            peticion.rol = "cliente";
        }

        // Desactivamos el botón para que no lo pulse dos veces
        binding.btnCrearCuenta.setEnabled(false);

        // Llamada al servidor POST /api/auth/register
        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.RespuestaGeneral> llamada = api.registrar(peticion);

        llamada.enqueue(new Callback<ApiService.RespuestaGeneral>() {

            @Override
            public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                   Response<ApiService.RespuestaGeneral> response) {

                binding.btnCrearCuenta.setEnabled(true);

                if (response.isSuccessful() && response.body() != null
                        && response.body().exito) {

                    // Todo bien, volvemos al login
                    Toast.makeText(RegistroActivity.this,
                            "Cuenta creada correctamente. ¡Ya puedes iniciar sesión!",
                            Toast.LENGTH_LONG).show();
                    finish();

                } else {
                    // El servidor respondió pero con error (email ya en uso, etc.)
                    Toast.makeText(RegistroActivity.this,
                            "Error al crear la cuenta. Prueba con otro email.",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                binding.btnCrearCuenta.setEnabled(true);
                Toast.makeText(RegistroActivity.this,
                        "No se puede conectar al servidor",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validarFormulario() {

        String nombre          = binding.etNombre.getText().toString().trim();
        String email           = binding.etEmail.getText().toString().trim();
        String telefono        = binding.etTelefono.getText().toString().trim();
        String password        = binding.etPassword.getText().toString();
        String passwordConfirm = binding.etPasswordConfirm.getText().toString();

        boolean valido = true;

        // ── VALIDAR NOMBRE ────────────────────────────────────────
        if (nombre.isEmpty()) {
            binding.layoutNombre.setError("Introduce tu nombre completo");
            valido = false;
        } else {
            binding.layoutNombre.setError(null);
        }

        // ── VALIDAR EMAIL ─────────────────────────────────────────
        if (email.isEmpty()) {
            binding.layoutEmail.setError("Introduce tu correo electrónico");
            valido = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.layoutEmail.setError("El formato del email no es válido");
            valido = false;
        } else {
            binding.layoutEmail.setError(null);
        }

        // ── VALIDAR TELÉFONO ──────────────────────────────────────
        if (telefono.isEmpty()) {
            binding.layoutTelefono.setError("Introduce tu teléfono");
            valido = false;
        } else {
            binding.layoutTelefono.setError(null);
        }

        // ── VALIDAR CONTRASEÑA ────────────────────────────────────
        if (password.isEmpty()) {
            binding.layoutPassword.setError("Introduce una contraseña");
            valido = false;
        } else if (password.length() < 6) {
            binding.layoutPassword.setError("La contraseña debe tener al menos 6 caracteres");
            valido = false;
        } else {
            binding.layoutPassword.setError(null);
        }

        // ── VALIDAR CONFIRMAR CONTRASEÑA ──────────────────────────
        if (passwordConfirm.isEmpty()) {
            binding.layoutPasswordConfirm.setError("Confirma tu contraseña");
            valido = false;
        } else if (!password.equals(passwordConfirm)) {
            binding.layoutPasswordConfirm.setError("Las contraseñas no coinciden");
            valido = false;
        } else {
            binding.layoutPasswordConfirm.setError(null);
        }

        // ── VALIDAR ROL SELECCIONADO ──────────────────────────────
        if (binding.toggleRol.getCheckedButtonId() == View.NO_ID) {
            Toast.makeText(this,
                    "Selecciona si eres cliente o negocio",
                    Toast.LENGTH_SHORT).show();
            valido = false;
        }

        // ── VALIDAR DATOS DEL NEGOCIO (solo si es negocio) ────────
        if (binding.cardDatosNegocio.getVisibility() == View.VISIBLE) {
            String nombreLocal = binding.etNombreLocal.getText().toString().trim();
            if (nombreLocal.isEmpty()) {
                binding.layoutNombreLocal.setError("Introduce el nombre de tu negocio");
                valido = false;
            } else {
                binding.layoutNombreLocal.setError(null);
            }
        }

        return valido;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}