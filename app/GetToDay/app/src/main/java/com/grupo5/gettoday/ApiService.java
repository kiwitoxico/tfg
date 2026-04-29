package com.grupo5.gettoday;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

// ApiService declara todas las llamadas que la app hace al servidor.
// Los nombres de los campos coinciden exactamente con lo que espera el servidor.
public interface ApiService {

    // ── AUTENTICACIÓN ─────────────────────────────────────────────

    @POST("api/auth/login")
    Call<RespuestaLogin> login(@Body PeticionLogin peticion);

    @POST("api/auth/register")
    Call<RespuestaGeneral> registrar(@Body PeticionRegistro peticion);


    // ── USUARIOS ──────────────────────────────────────────────────

    @GET("api/usuarios/{id_usuario}")
    Call<DatosUsuario> getUsuario(@Path("id_usuario") int idUsuario);

    @PUT("api/usuarios/{id_usuario}")
    Call<RespuestaGeneral> actualizarUsuario(
            @Path("id_usuario") int idUsuario,
            @Body PeticionActualizarUsuario peticion
    );


    // ── NEGOCIOS ──────────────────────────────────────────────────

    @GET("api/negocios")
    Call<List<DatosNegocio>> getNegocios();

    @GET("api/negocios/{id_negocio}")
    Call<DatosNegocio> getNegocio(@Path("id_negocio") int idNegocio);

    @PUT("api/negocios/{id_negocio}")
    Call<RespuestaGeneral> actualizarNegocio(
            @Path("id_negocio") int idNegocio,
            @Body PeticionActualizarNegocio peticion
    );


    // ── EMPLEADOS ─────────────────────────────────────────────────

    @GET("api/empleados/negocio/{id_negocio}")
    Call<List<DatosEmpleado>> getEmpleadosNegocio(
            @Path("id_negocio") int idNegocio
    );

    @POST("api/empleados")
    Call<RespuestaGeneral> crearEmpleado(@Body PeticionEmpleado peticion);

    @DELETE("api/empleados/{id_empleado}")
    Call<RespuestaGeneral> eliminarEmpleado(
            @Path("id_empleado") int idEmpleado
    );


    // ── SERVICIOS ─────────────────────────────────────────────────

    @GET("api/servicios/negocio/{id_negocio}")
    Call<List<DatosServicio>> getServiciosNegocio(
            @Path("id_negocio") int idNegocio
    );

    @POST("api/servicios")
    Call<RespuestaGeneral> crearServicio(@Body PeticionServicio peticion);

    @PUT("api/servicios/{id_servicio}")
    Call<RespuestaGeneral> actualizarServicio(
            @Path("id_servicio") int idServicio,
            @Body PeticionServicio peticion
    );

    @DELETE("api/servicios/{id_servicio}")
    Call<RespuestaGeneral> eliminarServicio(
            @Path("id_servicio") int idServicio
    );


    // ── HORARIOS ──────────────────────────────────────────────────

    @GET("api/horarios/negocio/{id_negocio}")
    Call<List<DatosHorario>> getHorariosNegocio(
            @Path("id_negocio") int idNegocio
    );


    // ── CITAS ─────────────────────────────────────────────────────

    @POST("api/citas")
    Call<RespuestaGeneral> crearCita(@Body PeticionCita peticion);

    @GET("api/citas/cliente/{id_cliente}")
    Call<List<DatosCita>> getCitasCliente(
            @Path("id_cliente") int idCliente
    );

    @GET("api/citas/negocio/{id_negocio}")
    Call<List<DatosCita>> getCitasNegocio(
            @Path("id_negocio") int idNegocio,
            @Query("estado") String estado
    );

    @PUT("api/citas/{id_cita}")
    Call<RespuestaGeneral> actualizarEstadoCita(
            @Path("id_cita") int idCita,
            @Body PeticionEstadoCita peticion
    );


    // ──────────────────────────────────────────────────────────────
    // CLASES DE PETICIÓN
    // ──────────────────────────────────────────────────────────────

    class PeticionLogin {
        public String email;
        public String password; // el servidor espera "password"

        public PeticionLogin(String email, String password) {
            this.email    = email;
            this.password = password;
        }
    }

    class PeticionRegistro {
        public String nombre;      // el servidor espera "nombre"
        public String email;
        public String telefono;
        public String password;    // el servidor espera "password"
        public String rol;         // "cliente" o "negocio"
        // Solo si rol = "negocio"
        public String nombreLocal;
        public String direccion;
        public String descripcion;
    }

    class PeticionActualizarUsuario {
        public String nombre_completo;
        public String telefono;

        public PeticionActualizarUsuario(String nombre_completo, String telefono) {
            this.nombre_completo = nombre_completo;
            this.telefono        = telefono;
        }
    }

    class PeticionActualizarNegocio {
        public String nombre_local;
        public String direccion;
        public String descripcion;

        public PeticionActualizarNegocio(String nombre_local,
                                         String direccion,
                                         String descripcion) {
            this.nombre_local = nombre_local;
            this.direccion    = direccion;
            this.descripcion  = descripcion;
        }
    }

    class PeticionServicio {
        public int    id_negocio;
        public String nombre_servicio;
        public int    precio;
        public int    duracion_minutos;
    }

    class PeticionEmpleado {
        public int    id_negocio;
        public String nombre;

        public PeticionEmpleado(int id_negocio, String nombre) {
            this.id_negocio = id_negocio;
            this.nombre     = nombre;
        }
    }

    class PeticionCita {
        public int    id_cliente;
        public int    id_servicio;
        public int    id_empleado;
        public String fecha;
        public String hora_inicio;
        public String estado = "pendiente";
    }

    class PeticionEstadoCita {
        public String estado;

        public PeticionEstadoCita(String estado) {
            this.estado = estado;
        }
    }


    // ──────────────────────────────────────────────────────────────
    // CLASES DE RESPUESTA
    // ──────────────────────────────────────────────────────────────

    class RespuestaLogin {
        public int    id;              // el servidor devuelve "id"
        public String nombre;          // el servidor devuelve "nombre"
        public String email;
        public String rol;
        public int    id_negocio;
    }

    class RespuestaGeneral {
        public boolean exito;
        public String  mensaje;
    }

    class DatosUsuario {
        public int    id_usuario;
        public String nombre_completo;
        public String email;
        public String telefono;
        public String rol;
        public String fecha_registro;
    }

    class DatosNegocio {
        public int    id_negocio;
        public int    id_usuario;
        public String nombre_local;
        public String direccion;
        public String descripcion;
    }

    class DatosEmpleado {
        public int    id_empleado;
        public int    id_negocio;
        public String nombre;
    }

    class DatosServicio {
        public int    id_servicio;
        public int    id_negocio;
        public String nombre_servicio;
        public int    precio;
        public int    duracion_minutos;
    }

    class DatosHorario {
        public int    id_horario;
        public int    id_negocio;
        public int    dia_semana;
        public String hora_apertura;
        public String hora_cierre;
    }

    class DatosCita {
        public int    id_cita;
        public int    id_cliente;
        public int    id_servicio;
        public int    id_empleado;
        public String fecha;
        public String hora_inicio;
        public String estado;
    }
}