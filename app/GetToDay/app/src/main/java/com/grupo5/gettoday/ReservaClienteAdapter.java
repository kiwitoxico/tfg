package com.grupo5.gettoday;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ReservaClienteAdapter extends RecyclerView.Adapter<ReservaClienteAdapter.ViewHolder> {

    // Lista de citas que vamos a mostrar
    private List<Cita> listaCitas;
    private Context context;

    public ReservaClienteAdapter(Context context, List<Cita> listaCitas) {
        this.context = context;
        this.listaCitas = listaCitas;
    }

    // ViewHolder: guarda las referencias a los TextView de cada item
    // para no tener que buscarlos cada vez con findViewById
    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombreNegocio;
        TextView tvServicio;
        TextView tvEmpleado;
        TextView tvFecha;
        TextView tvHora;
        TextView tvEstado;

        public ViewHolder(View itemView) {
            super(itemView);
            tvNombreNegocio = itemView.findViewById(R.id.tvNombreNegocio);
            tvServicio      = itemView.findViewById(R.id.tvServicio);
            tvEmpleado      = itemView.findViewById(R.id.tvEmpleado);
            tvFecha         = itemView.findViewById(R.id.tvFecha);
            tvHora          = itemView.findViewById(R.id.tvHora);
            tvEstado        = itemView.findViewById(R.id.tvEstado);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el layout de cada fila de la lista
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reserva_cliente, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        // Cogemos la cita de la posición actual
        Cita cita = listaCitas.get(position);

        // Rellenamos los datos en los TextView
        holder.tvNombreNegocio.setText(cita.getNombreNegocio());
        holder.tvServicio.setText(cita.getNombreServicio());
        holder.tvEmpleado.setText(cita.getNombreEmpleado());
        holder.tvFecha.setText(cita.getFecha());
        holder.tvHora.setText(cita.getHoraInicio());
        holder.tvEstado.setText(cita.getEstado());

        // Cambiamos el color del chip según el estado de la cita
        colorearChipEstado(holder.tvEstado, cita.getEstado());
    }

    // Método que pone el color correcto al chip de estado
    private void colorearChipEstado(TextView tvEstado, String estado) {
        int colorTexto;
        int colorFondo;

        if (estado.equals("confirmada")) {
            colorTexto = ContextCompat.getColor(context, R.color.estado_confirmada);
            colorFondo = ContextCompat.getColor(context, R.color.estado_confirmada_bg);

        } else if (estado.equals("pendiente")) {
            colorTexto = ContextCompat.getColor(context, R.color.estado_pendiente);
            colorFondo = ContextCompat.getColor(context, R.color.estado_pendiente_bg);

        } else if (estado.equals("cancelada")) {
            colorTexto = ContextCompat.getColor(context, R.color.estado_cancelada);
            colorFondo = ContextCompat.getColor(context, R.color.estado_cancelada_bg);

        } else {
            // Para completada, no_presentado, etc.
            colorTexto = ContextCompat.getColor(context, R.color.texto_secundario);
            colorFondo = ContextCompat.getColor(context, R.color.fondo_pantalla);        }

        tvEstado.setTextColor(colorTexto);
        tvEstado.setBackgroundTintList(ColorStateList.valueOf(colorFondo));
    }

    @Override
    public int getItemCount() {
        return listaCitas.size();
    }

    // Método para actualizar la lista desde la Activity
    // cuando lleguen los datos del servidor
    public void actualizarLista(List<Cita> nuevaLista) {
        listaCitas = nuevaLista;
        notifyDataSetChanged();
    }

    // ─────────────────────────────────────────────────────────────
    // Clase Cita: modelo de datos para este adapter.
    // Cuando el backend esté listo, los campos se rellenan
    // con la respuesta de GET /api/reservas/cliente/{id}
    // ─────────────────────────────────────────────────────────────
    public static class Cita {

        private int idCita;
        private String nombreNegocio;
        private String nombreServicio;
        private String nombreEmpleado;
        private String fecha;
        private String horaInicio;
        private String estado;

        public Cita(int idCita, String nombreNegocio, String nombreServicio,
                    String nombreEmpleado, String fecha, String horaInicio,
                    String estado) {
            this.idCita         = idCita;
            this.nombreNegocio  = nombreNegocio;
            this.nombreServicio = nombreServicio;
            this.nombreEmpleado = nombreEmpleado;
            this.fecha          = fecha;
            this.horaInicio     = horaInicio;
            this.estado         = estado;
        }

        public int getIdCita()            { return idCita; }
        public String getNombreNegocio()  { return nombreNegocio; }
        public String getNombreServicio() { return nombreServicio; }
        public String getNombreEmpleado() { return nombreEmpleado; }
        public String getFecha()          { return fecha; }
        public String getHoraInicio()     { return horaInicio; }
        public String getEstado()         { return estado; }
    }
}