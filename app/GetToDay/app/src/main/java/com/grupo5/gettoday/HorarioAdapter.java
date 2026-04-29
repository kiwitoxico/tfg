package com.grupo5.gettoday;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HorarioAdapter extends RecyclerView.Adapter<HorarioAdapter.ViewHolder> {

    private List<Horario> listaHorarios;

    // Interface para avisar a la Activity cuando el usuario
    // pulsa el botón "Seleccionar" en un horario
    public interface OnHorarioSeleccionadoListener {
        void onSeleccionar(Horario horario);
    }

    private OnHorarioSeleccionadoListener listener;

    public HorarioAdapter(List<Horario> listaHorarios,
                          OnHorarioSeleccionadoListener listener) {
        this.listaHorarios = listaHorarios;
        this.listener      = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvFechaHorario;
        TextView tvHoraHorario;
        Button   btnSeleccionarHorario;

        public ViewHolder(View itemView) {
            super(itemView);
            tvFechaHorario        = itemView.findViewById(R.id.tvFechaHorario);
            tvHoraHorario         = itemView.findViewById(R.id.tvHoraHorario);
            btnSeleccionarHorario = itemView.findViewById(R.id.btnSeleccionarHorario);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_horario, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Horario horario = listaHorarios.get(position);

        holder.tvFechaHorario.setText(horario.getFecha());

        // Mostramos el rango de hora: "09:00 — 09:30"
        String rangoHora = horario.getHoraInicio() + " — " + horario.getHoraFin();
        holder.tvHoraHorario.setText(rangoHora);

        // Cuando el usuario pulsa "Seleccionar" avisamos a la Activity
        holder.btnSeleccionarHorario.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSeleccionar(horario);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaHorarios.size();
    }

    public void actualizarLista(List<Horario> nuevaLista) {
        listaHorarios = nuevaLista;
        notifyDataSetChanged();
    }

    // ─────────────────────────────────────────────────────────────
    // Clase Horario: modelo de datos para este adapter.
    // Se rellena con la respuesta de:
    // GET /api/horarios/servicio/{id_servicio}
    // El backend devuelve solo los horarios disponibles
    // (disponible = true en la tabla HORARIOS)
    // ─────────────────────────────────────────────────────────────
    public static class Horario {

        private int    idHorario;
        private String fecha;
        private String horaInicio;
        private String horaFin;

        public Horario(int idHorario, String fecha,
                       String horaInicio, String horaFin) {
            this.idHorario  = idHorario;
            this.fecha      = fecha;
            this.horaInicio = horaInicio;
            this.horaFin    = horaFin;
        }

        public int    getIdHorario()  { return idHorario; }
        public String getFecha()      { return fecha; }
        public String getHoraInicio() { return horaInicio; }
        public String getHoraFin()    { return horaFin; }
    }
}