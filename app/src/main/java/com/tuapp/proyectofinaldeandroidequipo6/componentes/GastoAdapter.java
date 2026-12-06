package com.tuapp.proyectofinaldeandroidequipo6.componentes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tuapp.proyectofinaldeandroidequipo6.R;

import java.util.ArrayList;
import java.util.List;

public class GastoAdapter extends RecyclerView.Adapter<GastoAdapter.GastoViewHolder> {

    public interface OnEliminarClickListener {
        void onEliminarClick(int position);
    }

    private final List<String> conceptos = new ArrayList<>();
    private final List<String> fechas = new ArrayList<>();
    private final List<String> montos = new ArrayList<>();
    private OnEliminarClickListener listener;

    public void setOnEliminarClickListener(OnEliminarClickListener listener) {
        this.listener = listener;
    }

    public void setDatos(List<String> nuevosConceptos, List<String> nuevasFechas, List<String> nuevosMontos) {
        conceptos.clear();
        fechas.clear();
        montos.clear();

        if (nuevosConceptos != null) {
            conceptos.addAll(nuevosConceptos);
        }
        if (nuevasFechas != null) {
            fechas.addAll(nuevasFechas);
        }
        if (nuevosMontos != null) {
            montos.addAll(nuevosMontos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GastoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gasto, parent, false);
        return new GastoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull GastoViewHolder holder, int position) {
        String concepto = position < conceptos.size() ? conceptos.get(position) : "Gasto";
        String fecha = position < fechas.size() ? fechas.get(position) : "";
        String monto = position < montos.size() ? montos.get(position) : "$0.00";

        holder.tvConceptoGasto.setText(concepto);
        holder.tvFechaGasto.setText(fecha);
        holder.tvMontoGasto.setText(monto);

        holder.btnEliminarGasto.setOnClickListener(v -> {
            if (listener != null) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onEliminarClick(pos);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return conceptos.size();
    }

    public static class GastoViewHolder extends RecyclerView.ViewHolder {
        TextView tvConceptoGasto;
        TextView tvFechaGasto;
        TextView tvMontoGasto;
        ImageButton btnEliminarGasto;

        public GastoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvConceptoGasto = itemView.findViewById(R.id.tvConceptoGasto);
            tvFechaGasto = itemView.findViewById(R.id.tvFechaGasto);
            tvMontoGasto = itemView.findViewById(R.id.tvMontoGasto);
            btnEliminarGasto = itemView.findViewById(R.id.btnEliminarGasto);
        }
    }
}