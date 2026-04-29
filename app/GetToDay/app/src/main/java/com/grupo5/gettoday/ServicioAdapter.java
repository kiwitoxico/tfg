package com.grupo5.gettoday;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ServicioAdapter extends RecyclerView.Adapter<ServicioAdapter.ViewHolder> {

    private List<Servicio> listaServicios;

    // Interface con los tres botones que tiene cada item de servicio
    public interface OnServicioListener {
        void onEditar(Servicio servicio);
        void onEliminar(Servicio servicio, int position);
        void onGestionarHorarios(Servicio servicio);
    }

    private OnServicioListener listener;

    public ServicioAdapter(List<Servicio> listaServicios,
                           OnServicioListener listener) {
        this.listaServicios = listaServicios;
        this.listener       = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombreServicio;
        TextView tvDescripcionServicio;
        TextView tvPrecioServicio;
        TextView tvDuracionServicio;
        Button   btnEditarServicio;
        Button   btnEliminarServicio;
        Button   btnGestionarHorarios;

        public ViewHolder(View itemView) {
            super(itemView);
            tvNombreServicio      = itemView.findViewById(R.id.tvNombreServicio);
            tvDescripcionServicio = itemView.findViewById(R.id.tvDescripcionServicio);
            tvPrecioServicio      = itemView.findViewById(R.id.tvPrecioServicio);
            tvDuracionServicio    = itemView.findViewById(R.id.tvDuracionServicio);
            btnEditarServicio     = itemView.findViewById(R.id.btnEditarServicio);
            btnEliminarServicio   = itemView.findViewById(R.id.btnEliminarServicio);
            btnGestionarHorarios  = itemView.findViewById(R.id.btnGestionarHorarios);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_servicio_negocio, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Servicio servicio = listaServicios.get(position);

        holder.tvNombreServicio.setText(servicio.getNombreServicio());
        holder.tvDescripcionServicio.setText(servicio.getDescripcion());

        // Formateamos precio y duración con su unidad
        holder.tvPrecioServicio.setText("Precio: " + servicio.getPrecio() + "€");
        holder.tvDuracionServicio.setText("Duración: " + servicio.getDuracionMinutos() + " min");

        // Botón editar: carga los datos del servicio en el formulario
        holder.btnEditarServicio.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditar(servicio);
            }
        });

        // Botón eliminar: avisa a la Activity y quita el item de la lista
        holder.btnEliminarServicio.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminar(servicio, position);
            }
            listaServicios.remove(position);
            notifyItemRemoved(position);
        });

        // Botón horarios: navega a la pantalla de horarios del servicio
        holder.btnGestionarHorarios.setOnClickListener(v -> {
            if (listener != null) {
                listener.onGestionarHorarios(servicio);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaServicios.size();
    }

    public void actualizarLista(List<Servicio> nuevaLista) {
        listaServicios = nuevaLista;
        notifyDataSetChanged();
    }

    // ─────────────────────────────────────────────────────────────
    // Clase Servicio: modelo de datos para este adapter.
    // Se rellena con la respuesta de:
    // GET /api/servicios/negocio/{id_negocio}
    // ─────────────────────────────────────────────────────────────
    public static class Servicio {

        private int    idServicio;
        private String nombreServicio;
        private String descripcion;
        private int    precio;
        private int    duracionMinutos;

        public Servicio(int idServicio, String nombreServicio, String descripcion,
                        int precio, int duracionMinutos) {
            this.idServicio      = idServicio;
            this.nombreServicio  = nombreServicio;
            this.descripcion     = descripcion;
            this.precio          = precio;
            this.duracionMinutos = duracionMinutos;
        }

        public int    getIdServicio()       { return idServicio; }
        public String getNombreServicio()   { return nombreServicio; }
        public String getDescripcion()      { return descripcion; }
        public int    getPrecio()           { return precio; }
        public int    getDuracionMinutos()  { return duracionMinutos; }
    }
}