package com.grupo5.gettoday;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PeticionAdapter extends RecyclerView.Adapter<PeticionAdapter.ViewHolder> {

    private List<Peticion> listaPeticiones;

    // Interfaces para avisar a la Activity cuando el negocio
    // pulsa Aceptar o Rechazar en una petición
    public interface OnPeticionListener {
        void onAceptar(Peticion peticion);
        void onRechazar(Peticion peticion);
    }

    private OnPeticionListener listener;

    public PeticionAdapter(List<Peticion> listaPeticiones,
                           OnPeticionListener listener) {
        this.listaPeticiones = listaPeticiones;
        this.listener        = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombreCliente;
        TextView tvServicio;
        TextView tvEmpleado;
        TextView tvFecha;
        TextView tvHora;
        Button   btnAceptar;
        Button   btnRechazar;

        public ViewHolder(View itemView) {
            super(itemView);
            tvNombreCliente = itemView.findViewById(R.id.tvNombreCliente);
            tvServicio      = itemView.findViewById(R.id.tvServicio);
            tvEmpleado      = itemView.findViewById(R.id.tvEmpleado);
            tvFecha         = itemView.findViewById(R.id.tvFecha);
            tvHora          = itemView.findViewById(R.id.tvHora);
            btnAceptar      = itemView.findViewById(R.id.btnAceptar);
            btnRechazar     = itemView.findViewById(R.id.btnRechazar);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_peticion_negocio, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Peticion peticion = listaPeticiones.get(position);

        holder.tvNombreCliente.setText(peticion.getNombreCliente());
        holder.tvServicio.setText(peticion.getNombreServicio());
        holder.tvEmpleado.setText(peticion.getNombreEmpleado());
        holder.tvFecha.setText(peticion.getFecha());
        holder.tvHora.setText(peticion.getHoraInicio());

        // Botón aceptar: avisamos a la Activity y quitamos el item de la lista
        holder.btnAceptar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAceptar(peticion);
            }
            // Quitamos la petición de la lista visualmente
            listaPeticiones.remove(position);
            notifyItemRemoved(position);
        });

        // Botón rechazar: avisamos a la Activity y quitamos el item de la lista
        holder.btnRechazar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRechazar(peticion);
            }
            listaPeticiones.remove(position);
            notifyItemRemoved(position);
        });
    }

    @Override
    public int getItemCount() {
        return listaPeticiones.size();
    }

    public void actualizarLista(List<Peticion> nuevaLista) {
        listaPeticiones = nuevaLista;
        notifyDataSetChanged();
    }

    // ─────────────────────────────────────────────────────────────
    // Clase Peticion: modelo de datos para este adapter.
    // Se rellena con la respuesta de:
    // GET /api/citas/negocio/{id}?estado=pendiente
    // ─────────────────────────────────────────────────────────────
    public static class Peticion {

        private int    idCita;
        private String nombreCliente;
        private String nombreServicio;
        private String nombreEmpleado;
        private String fecha;
        private String horaInicio;

        public Peticion(int idCita, String nombreCliente, String nombreServicio,
                        String nombreEmpleado, String fecha, String horaInicio) {
            this.idCita         = idCita;
            this.nombreCliente  = nombreCliente;
            this.nombreServicio = nombreServicio;
            this.nombreEmpleado = nombreEmpleado;
            this.fecha          = fecha;
            this.horaInicio     = horaInicio;
        }

        public int    getIdCita()          { return idCita; }
        public String getNombreCliente()   { return nombreCliente; }
        public String getNombreServicio()  { return nombreServicio; }
        public String getNombreEmpleado()  { return nombreEmpleado; }
        public String getFecha()           { return fecha; }
        public String getHoraInicio()      { return horaInicio; }
    }
}