package com.grupo5.gettoday;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ReservaNegocioAdapter extends RecyclerView.Adapter<ReservaNegocioAdapter.ViewHolder> {

    private List<ReservaNegocio> listaReservas;
    private Context context;

    // Interface para los botones de acción sobre la reserva
    public interface OnReservaListener {
        void onCompletar(ReservaNegocio reserva);
        void onNoPresento(ReservaNegocio reserva);
    }

    private OnReservaListener listener;

    public ReservaNegocioAdapter(Context context, List<ReservaNegocio> listaReservas,
                                 OnReservaListener listener) {
        this.context       = context;
        this.listaReservas = listaReservas;
        this.listener      = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombreCliente;
        TextView tvEstado;
        TextView tvServicio;
        TextView tvEmpleado;
        TextView tvFecha;
        TextView tvHora;
        Button   btnCompletar;
        Button   btnNoPresento;

        public ViewHolder(View itemView) {
            super(itemView);
            tvNombreCliente = itemView.findViewById(R.id.tvNombreCliente);
            tvEstado        = itemView.findViewById(R.id.tvEstado);
            tvServicio      = itemView.findViewById(R.id.tvServicio);
            tvEmpleado      = itemView.findViewById(R.id.tvEmpleado);
            tvFecha         = itemView.findViewById(R.id.tvFecha);
            tvHora          = itemView.findViewById(R.id.tvHora);
            btnCompletar    = itemView.findViewById(R.id.btnCompletar);
            btnNoPresento   = itemView.findViewById(R.id.btnNoPresento);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reserva_negocio, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        ReservaNegocio reserva = listaReservas.get(position);

        holder.tvNombreCliente.setText(reserva.getNombreCliente());
        holder.tvServicio.setText(reserva.getNombreServicio());
        holder.tvEmpleado.setText(reserva.getNombreEmpleado());
        holder.tvFecha.setText(reserva.getFecha());
        holder.tvHora.setText(reserva.getHoraInicio());
        holder.tvEstado.setText(reserva.getEstado());

        // Coloreamos el chip según el estado
        colorearChipEstado(holder.tvEstado, reserva.getEstado());

        // Los botones solo se muestran si la cita está confirmada.
        // En el historial (completada, cancelada, no_presentado) se ocultan.
        if (reserva.getEstado().equals("confirmada")) {
            holder.btnCompletar.setVisibility(View.VISIBLE);
            holder.btnNoPresento.setVisibility(View.VISIBLE);
        } else {
            holder.btnCompletar.setVisibility(View.GONE);
            holder.btnNoPresento.setVisibility(View.GONE);
        }

        holder.btnCompletar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCompletar(reserva);
            }
        });

        holder.btnNoPresento.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNoPresento(reserva);
            }
        });
    }

    // Pone el color del chip según el estado de la cita
    private void colorearChipEstado(TextView tvEstado, String estado) {
        int colorTexto;
        int colorFondo;

        if (estado.equals("confirmada")) {
            colorTexto = ContextCompat.getColor(context, R.color.estado_confirmada);
            colorFondo = ContextCompat.getColor(context, R.color.estado_confirmada_bg);

        } else if (estado.equals("completada")) {
            colorTexto = ContextCompat.getColor(context, R.color.estado_completada);
            colorFondo = ContextCompat.getColor(context, R.color.estado_completada_bg);

        } else if (estado.equals("cancelada")) {
            colorTexto = ContextCompat.getColor(context, R.color.estado_cancelada);
            colorFondo = ContextCompat.getColor(context, R.color.estado_cancelada_bg);

        } else if (estado.equals("no_presentado")) {
            colorTexto = ContextCompat.getColor(context, R.color.estado_no_presentado);
            colorFondo = ContextCompat.getColor(context, R.color.estado_no_presentado_bg);

        } else {
            colorTexto = ContextCompat.getColor(context, R.color.texto_secundario);
            colorFondo = ContextCompat.getColor(context, R.color.fondo_pantalla);        }

        tvEstado.setTextColor(colorTexto);
        tvEstado.setBackgroundTintList(ColorStateList.valueOf(colorFondo));
    }

    @Override
    public int getItemCount() {
        return listaReservas.size();
    }

    public void actualizarLista(List<ReservaNegocio> nuevaLista) {
        listaReservas = nuevaLista;
        notifyDataSetChanged();
    }

    // ─────────────────────────────────────────────────────────────
    // Clase ReservaNegocio: modelo de datos para este adapter.
    // Se rellena con la respuesta de:
    // GET /api/citas/negocio/{id}?estado=confirmada  (pestaña Confirmadas)
    // GET /api/citas/negocio/{id}?estado=historial   (pestaña Historial)
    // ─────────────────────────────────────────────────────────────
    public static class ReservaNegocio {

        private int    idCita;
        private String nombreCliente;
        private String nombreServicio;
        private String nombreEmpleado;
        private String fecha;
        private String horaInicio;
        private String estado;

        public ReservaNegocio(int idCita, String nombreCliente, String nombreServicio,
                              String nombreEmpleado, String fecha, String horaInicio,
                              String estado) {
            this.idCita         = idCita;
            this.nombreCliente  = nombreCliente;
            this.nombreServicio = nombreServicio;
            this.nombreEmpleado = nombreEmpleado;
            this.fecha          = fecha;
            this.horaInicio     = horaInicio;
            this.estado         = estado;
        }

        public int    getIdCita()          { return idCita; }
        public String getNombreCliente()   { return nombreCliente; }
        public String getNombreServicio()  { return nombreServicio; }
        public String getNombreEmpleado()  { return nombreEmpleado; }
        public String getFecha()           { return fecha; }
        public String getHoraInicio()      { return horaInicio; }
        public String getEstado()          { return estado; }
    }
}