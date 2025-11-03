package com.example.studymate1v2;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    private List<Tarea> tareaList;
    private String codigoClase;
    private boolean esJefe; // ✅ indica si puede tachar/eliminar

    // Para controlar qué tareas están expandidas
    private Set<String> tareasExpandidas = new HashSet<>();

    public TareaAdapter(List<Tarea> tareaList, String codigoClase, boolean esJefe) {
        this.tareaList = tareaList;
        this.codigoClase = codigoClase;
        this.esJefe = esJefe;
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tarea tarea = tareaList.get(position);

        holder.tvTitulo.setText(tarea.getTitulo());
        holder.tvFecha.setText("Fecha límite: " + tarea.getFechaLimite());

        // Mostrar descripción expandida o no
        boolean expandida = tareasExpandidas.contains(tarea.getId());
        holder.tvDescripcion.setText(tarea.getDescripcion());
        holder.scrollDescripcion.setVisibility(expandida ? View.VISIBLE : View.GONE);

        // Mostrar botones solo si es jefe y expandida
        if (esJefe && expandida) {
            holder.layoutBotones.setVisibility(View.VISIBLE);
        } else {
            holder.layoutBotones.setVisibility(View.GONE);
        }

        // Tachado y color según completada
        if (tarea.isCompletada()) {
            holder.tvTitulo.setPaintFlags(holder.tvTitulo.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvDescripcion.setTextColor(0xFF888888);
            holder.tvTitulo.setTextColor(0xFF888888);
        } else {
            holder.tvTitulo.setPaintFlags(holder.tvTitulo.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvDescripcion.setTextColor(0xFF444444);
            holder.tvTitulo.setTextColor(0xFF000000);
        }

        // Expandir/cerrar descripción al hacer click en el item
        holder.itemView.setOnClickListener(v -> {
            if (expandida) {
                tareasExpandidas.remove(tarea.getId());
            } else {
                tareasExpandidas.add(tarea.getId());
            }
            notifyItemChanged(position);
        });

        // Botones solo para jefe
        if (esJefe) {
            // Tachar
            holder.btnTachar.setOnClickListener(v -> {
                DatabaseReference tareaRef = FirebaseDatabase.getInstance().getReference("groups")
                        .child(codigoClase)
                        .child("tareas")
                        .child(tarea.getId());

                boolean nuevoEstado = !tarea.isCompletada();
                tareaRef.child("completada").setValue(nuevoEstado);
                tarea.setCompletada(nuevoEstado);
                notifyItemChanged(position);
            });

            // Eliminar
            holder.btnEliminar.setOnClickListener(v -> {
                DatabaseReference tareaRef = FirebaseDatabase.getInstance().getReference("groups")
                        .child(codigoClase)
                        .child("tareas")
                        .child(tarea.getId());
                tareaRef.removeValue();
                Toast.makeText(v.getContext(), "Tarea eliminada", Toast.LENGTH_SHORT).show();
            });
        }
    }

    @Override
    public int getItemCount() {
        return tareaList.size();
    }

    public static class TareaViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvDescripcion, tvFecha;
        LinearLayout layoutBotones;
        Button btnTachar, btnEliminar;
        ScrollView scrollDescripcion;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcion);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            layoutBotones = itemView.findViewById(R.id.layoutBotones);
            btnTachar = itemView.findViewById(R.id.btnTachar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
            scrollDescripcion = itemView.findViewById(R.id.scrollDescripcion);
        }
    }
}
