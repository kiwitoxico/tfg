package com.grupo5.gettoday;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.grupo5.gettoday.databinding.ActivityNuevaReservaBinding;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NuevaReservaActivity extends BaseActivity {

    private ActivityNuevaReservaBinding binding;

    private int idCliente;

    // IDs que vamos guardando en cada paso del formulario
    private int    idNegocioSeleccionado  = -1;
    private int    idServicioSeleccionado = -1;
    private int    idEmpleadoSeleccionado = -1;
    private String fechaSeleccionada      = "";
    private String horaSeleccionada       = "";

    // Guardamos las listas de la API para poder coger el ID
    // cuando el usuario selecciona un item del spinner
    private List<ApiService.DatosNegocio>   listaNegocios   = new ArrayList<>();
    private List<ApiService.DatosServicio>  listaServicios  = new ArrayList<>();
    private List<ApiService.DatosEmpleado>  listaEmpleados  = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityNuevaReservaBinding.inflate(getLayoutInflater());
        getContenedor().addView(binding.getRoot());

        mostrarMenuCliente(R.id.navNuevaReserva);

        SharedPreferences sesion = getSharedPreferences("sesion", MODE_PRIVATE);
        idCliente = sesion.getInt("idUsuario", -1);

        cargarNegocios();
        configurarSpinnerNegocio();
        configurarSpinnerServicio();
        configurarSpinnerEmpleado();
        configurarBtnReservar();
    }

    // ── PASO 1: NEGOCIO ───────────────────────────────────────────

    // Carga la lista de negocios desde la API y la pone en el spinner
    private void cargarNegocios() {
        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosNegocio>> llamada = api.getNegocios();

        llamada.enqueue(new Callback<List<ApiService.DatosNegocio>>() {
            @Override
            public void onResponse(Call<List<ApiService.DatosNegocio>> call,
                                   Response<List<ApiService.DatosNegocio>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaNegocios = response.body();

                    // Sacamos solo los nombres para el spinner
                    List<String> nombres = new ArrayList<>();
                    for (ApiService.DatosNegocio n : listaNegocios) {
                        nombres.add(n.nombre_local);
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            NuevaReservaActivity.this,
                            android.R.layout.simple_dropdown_item_1line,
                            nombres
                    );
                    binding.spinnerNegocio.setAdapter(adapter);
                } else {
                    Toast.makeText(NuevaReservaActivity.this,
                            "No se pudieron cargar los negocios", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.DatosNegocio>> call, Throwable t) {
                Toast.makeText(NuevaReservaActivity.this,
                        "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarSpinnerNegocio() {
        binding.spinnerNegocio.setOnItemClickListener((parent, view, position, id) -> {

            // Cogemos el negocio de la lista usando la posición
            ApiService.DatosNegocio negocio = listaNegocios.get(position);
            idNegocioSeleccionado = negocio.id_negocio;

            // Mostramos la info del negocio
            mostrarInfoNegocio(negocio.nombre_local, negocio.direccion, negocio.descripcion);

            // Cargamos los servicios de este negocio
            cargarServicios(idNegocioSeleccionado);

            mostrarCard(binding.cardInfoNegocio);
            mostrarCard(binding.cardServicio);

            // Ocultamos los pasos siguientes por si el usuario cambia de negocio
            binding.cardEmpleado.setVisibility(View.GONE);
            binding.cardHorarios.setVisibility(View.GONE);
            binding.btnReservar.setVisibility(View.GONE);

            idServicioSeleccionado = -1;
            idEmpleadoSeleccionado = -1;
            horaSeleccionada = "";
        });
    }

    private void mostrarInfoNegocio(String nombre, String direccion, String descripcion) {
        binding.tvNombreNegocio.setText(nombre);
        binding.tvDireccionNegocio.setText(direccion != null ? direccion : "");
        binding.tvDescripcionNegocio.setText(descripcion != null ? descripcion : "");
    }

    // ── PASO 2: SERVICIO ──────────────────────────────────────────

    private void cargarServicios(int idNegocio) {
        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosServicio>> llamada = api.getServiciosNegocio(idNegocio);

        llamada.enqueue(new Callback<List<ApiService.DatosServicio>>() {
            @Override
            public void onResponse(Call<List<ApiService.DatosServicio>> call,
                                   Response<List<ApiService.DatosServicio>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaServicios = response.body();

                    List<String> nombres = new ArrayList<>();
                    for (ApiService.DatosServicio s : listaServicios) {
                        // Mostramos nombre y duración para que el cliente sepa cuánto dura
                        nombres.add(s.nombre_servicio + " — " + s.duracion_minutos + " min");
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            NuevaReservaActivity.this,
                            android.R.layout.simple_dropdown_item_1line,
                            nombres
                    );
                    binding.spinnerServicio.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.DatosServicio>> call, Throwable t) {
                Toast.makeText(NuevaReservaActivity.this,
                        "No se pudieron cargar los servicios", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarSpinnerServicio() {
        binding.spinnerServicio.setOnItemClickListener((parent, view, position, id) -> {

            ApiService.DatosServicio servicio = listaServicios.get(position);
            idServicioSeleccionado = servicio.id_servicio;

            cargarEmpleados(idNegocioSeleccionado);

            mostrarCard(binding.cardEmpleado);

            binding.cardHorarios.setVisibility(View.GONE);
            binding.btnReservar.setVisibility(View.GONE);

            idEmpleadoSeleccionado = -1;
            horaSeleccionada = "";
        });
    }

    // ── PASO 3: EMPLEADO ──────────────────────────────────────────

    private void cargarEmpleados(int idNegocio) {
        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosEmpleado>> llamada = api.getEmpleadosNegocio(idNegocio);

        llamada.enqueue(new Callback<List<ApiService.DatosEmpleado>>() {
            @Override
            public void onResponse(Call<List<ApiService.DatosEmpleado>> call,
                                   Response<List<ApiService.DatosEmpleado>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaEmpleados = response.body();

                    List<String> nombres = new ArrayList<>();
                    for (ApiService.DatosEmpleado e : listaEmpleados) {
                        nombres.add(e.nombre);
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            NuevaReservaActivity.this,
                            android.R.layout.simple_dropdown_item_1line,
                            nombres
                    );
                    binding.spinnerEmpleado.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.DatosEmpleado>> call, Throwable t) {
                Toast.makeText(NuevaReservaActivity.this,
                        "No se pudieron cargar los empleados", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarSpinnerEmpleado() {
        binding.spinnerEmpleado.setOnItemClickListener((parent, view, position, id) -> {

            ApiService.DatosEmpleado empleado = listaEmpleados.get(position);
            idEmpleadoSeleccionado = empleado.id_empleado;

            cargarHorarios(idServicioSeleccionado, idEmpleadoSeleccionado);

            mostrarCard(binding.cardHorarios);

            binding.btnReservar.setVisibility(View.GONE);
            horaSeleccionada = "";
        });
    }

    // ── PASO 4: HORARIO ───────────────────────────────────────────

    // Carga los horarios disponibles desde la API
    // De momento usamos los horarios del negocio (la tabla HORARIOS)
    // el backend debería calcular los huecos libres
    private void cargarHorarios(int idServicio, int idEmpleado) {
        binding.recyclerHorarios.setLayoutManager(new LinearLayoutManager(this));

        ApiService api = RetrofitClient.getApiService();
        Call<List<ApiService.DatosHorario>> llamada =
                api.getHorariosNegocio(idNegocioSeleccionado);

        llamada.enqueue(new Callback<List<ApiService.DatosHorario>>() {
            @Override
            public void onResponse(Call<List<ApiService.DatosHorario>> call,
                                   Response<List<ApiService.DatosHorario>> response) {
                if (response.isSuccessful() && response.body() != null
                        && !response.body().isEmpty()) {

                    List<ApiService.DatosHorario> horariosApi = response.body();

                    // Convertimos los horarios al modelo del HorarioAdapter
                    // Por ahora mostramos el horario de apertura/cierre de cada día
                    // Cuando el backend tenga el endpoint de disponibilidad esto cambiará
                    List<HorarioAdapter.Horario> listaHorarios = new ArrayList<>();
                    int contador = 0;
                    for (ApiService.DatosHorario h : horariosApi) {
                        String dia = "Día " + h.dia_semana;
                        listaHorarios.add(new HorarioAdapter.Horario(
                                contador++,
                                dia,
                                h.hora_apertura,
                                h.hora_cierre
                        ));
                    }

                    binding.tvSinHorarios.setVisibility(View.GONE);
                    binding.recyclerHorarios.setVisibility(View.VISIBLE);

                    HorarioAdapter adapter = new HorarioAdapter(listaHorarios, horario -> {
                        // Cuando el usuario elige un horario guardamos la hora
                        // y mostramos el botón de reservar
                        seleccionarHorario(horario.getFecha(), horario.getHoraInicio());
                    });

                    binding.recyclerHorarios.setAdapter(adapter);

                } else {
                    binding.tvSinHorarios.setVisibility(View.VISIBLE);
                    binding.recyclerHorarios.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<ApiService.DatosHorario>> call, Throwable t) {
                Toast.makeText(NuevaReservaActivity.this,
                        "No se pudieron cargar los horarios", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Se llama cuando el usuario selecciona un hueco del HorarioAdapter
    public void seleccionarHorario(String fecha, String hora) {
        fechaSeleccionada = fecha;
        horaSeleccionada  = hora;

        binding.btnReservar.setVisibility(View.VISIBLE);
        binding.btnReservar.setAlpha(0f);
        binding.btnReservar.animate().alpha(1f).setDuration(300).start();
    }

    // ── CONFIRMACIÓN ──────────────────────────────────────────────

    private void configurarBtnReservar() {
        binding.btnReservar.setOnClickListener(v -> {

            if (idNegocioSeleccionado == -1) {
                Toast.makeText(this, "Selecciona un negocio", Toast.LENGTH_SHORT).show();
                return;
            }
            if (idServicioSeleccionado == -1) {
                Toast.makeText(this, "Selecciona un servicio", Toast.LENGTH_SHORT).show();
                return;
            }
            if (idEmpleadoSeleccionado == -1) {
                Toast.makeText(this, "Selecciona un empleado", Toast.LENGTH_SHORT).show();
                return;
            }
            if (horaSeleccionada.isEmpty()) {
                Toast.makeText(this, "Selecciona un horario", Toast.LENGTH_SHORT).show();
                return;
            }

            crearCita();
        });
    }

    // Crea la cita en la base de datos con estado pendiente
    private void crearCita() {
        ApiService.PeticionCita peticion = new ApiService.PeticionCita();
        peticion.id_cliente  = idCliente;
        peticion.id_servicio = idServicioSeleccionado;
        peticion.id_empleado = idEmpleadoSeleccionado;
        peticion.fecha       = fechaSeleccionada;
        peticion.hora_inicio = horaSeleccionada;
        peticion.estado      = "pendiente";

        binding.btnReservar.setEnabled(false);

        ApiService api = RetrofitClient.getApiService();
        Call<ApiService.RespuestaGeneral> llamada = api.crearCita(peticion);

        llamada.enqueue(new Callback<ApiService.RespuestaGeneral>() {
            @Override
            public void onResponse(Call<ApiService.RespuestaGeneral> call,
                                   Response<ApiService.RespuestaGeneral> response) {
                binding.btnReservar.setEnabled(true);

                if (response.isSuccessful() && response.body() != null
                        && response.body().exito) {

                    Toast.makeText(NuevaReservaActivity.this,
                            "Petición enviada correctamente.\nEl negocio la revisará pronto.",
                            Toast.LENGTH_LONG).show();

                    // Resetear toda la pantalla para hacer otra reserva si quiere
                    idNegocioSeleccionado  = -1;
                    idServicioSeleccionado = -1;
                    idEmpleadoSeleccionado = -1;
                    fechaSeleccionada      = "";
                    horaSeleccionada       = "";

                    binding.spinnerNegocio.setText("");
                    binding.cardInfoNegocio.setVisibility(View.GONE);
                    binding.cardServicio.setVisibility(View.GONE);
                    binding.cardEmpleado.setVisibility(View.GONE);
                    binding.cardHorarios.setVisibility(View.GONE);
                    binding.btnReservar.setVisibility(View.GONE);

                } else {
                    Toast.makeText(NuevaReservaActivity.this,
                            "Error al enviar la petición. Inténtalo de nuevo.",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.RespuestaGeneral> call, Throwable t) {
                binding.btnReservar.setEnabled(true);
                Toast.makeText(NuevaReservaActivity.this,
                        "No se pudo conectar al servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarCard(View card) {
        card.setVisibility(View.VISIBLE);
        card.setAlpha(0f);
        card.animate().alpha(1f).setDuration(300).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}