package com.grupo5.gettoday;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class EmpleadoAdapter extends RecyclerView.Adapter<EmpleadoAdapter.ViewHolder> {

    private List<Empleado> listaEmpleados;

    // Interface para avisar a la Activity cuando se pulsa Eliminar
    public interface OnEliminarEmpleadoListener {
        void onEliminar(Empleado empleado, int position);
    }

    private OnEliminarEmpleadoListener listener;

    public EmpleadoAdapter(List<Empleado> listaEmpleados,
                           OnEliminarEmpleadoListener listener) {
        this.listaEmpleados = listaEmpleados;
        this.listener       = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombreEmpleado;
        Button   btnEliminarEmpleado;

        public ViewHolder(View itemView) {
            super(itemView);
            tvNombreEmpleado    = itemView.findViewById(R.id.tvNombreEmpleado);
            btnEliminarEmpleado = itemView.findViewById(R.id.btnEliminarEmpleado);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_empleado_negocio, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Empleado empleado = listaEmpleados.get(position);

        holder.tvNombreEmpleado.setText(empleado.getNombre());

        // Cuando se pulsa eliminar avisamos a la Activity
        // y quitamos el item de la lista visualmente
        holder.btnEliminarEmpleado.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminar(empleado, position);
            }
            listaEmpleados.remove(position);
            notifyItemRemoved(position);
        });
    }

    @Override
    public int getItemCount() {
        return listaEmpleados.size();
    }

    public void actualizarLista(List<Empleado> nuevaLista) {
        listaEmpleados = nuevaLista;
        notifyDataSetChanged();
    }

    // ─────────────────────────────────────────────────────────────
    // Clase Empleado: modelo de datos para este adapter.
    // Se rellena con la respuesta de:
    // GET /api/empleados/negocio/{id_negocio}
    // ─────────────────────────────────────────────────────────────
    public static class Empleado {

        private int    idEmpleado;
        private String nombre;

        public Empleado(int idEmpleado, String nombre) {
            this.idEmpleado = idEmpleado;
            this.nombre     = nombre;
        }

        public int    getIdEmpleado() { return idEmpleado; }
        public String getNombre()     { return nombre; }
    }
}