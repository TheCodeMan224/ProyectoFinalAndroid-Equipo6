package com.tuapp.proyectofinaldeandroidequipo6.componentes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tuapp.proyectofinaldeandroidequipo6.R;
import com.tuapp.proyectofinaldeandroidequipo6.entidades.Gasto;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GastoAdapter extends RecyclerView.Adapter<GastoAdapter.GastoViewHolder> {

    public interface OnEliminarClickListener {
        void onEliminarClick(int position, Gasto gasto);
    }

    private final List<Gasto> gastos = new ArrayList<>();
    private OnEliminarClickListener listener;

    public void setOnEliminarClickListener(OnEliminarClickListener listener) {
        this.listener = listener;
    }

    public void setGastos(List<Gasto> nuevosGastos) {
        gastos.clear();
        if (nuevosGastos != null) {
            gastos.addAll(nuevosGastos);
        }
        notifyDataSetChanged();
    }

    public void eliminarEnPosicion(int position) {
        if (position >= 0 && position < gastos.size()) {
            gastos.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, gastos.size());
        }
    }

    public Gasto getGastoEn(int position) {
        if (position >= 0 && position < gastos.size()) {
            return gastos.get(position);
        }
        return null;
    }

    public List<Gasto> getGastos() {
        return new ArrayList<>(gastos);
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
        Gasto gasto = gastos.get(position);

        String descripcion = gasto.getDescripcion() != null ? gasto.getDescripcion() : "Gasto";
        String categoria   = gasto.getCategoria() != null ? gasto.getCategoria() : "";
        String concepto    = categoria.isEmpty() ? descripcion : descripcion + " (" + categoria + ")";
        String fecha       = gasto.getFecha() != null ? gasto.getFecha() : "";
        String monto       = String.format(Locale.US, "$%.2f", gasto.getCantidad());

        holder.tvConceptoGasto.setText(concepto);
        holder.tvFechaGasto.setText(fecha);
        holder.tvMontoGasto.setText(monto);

        holder.btnEliminarGasto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    int pos = holder.getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        listener.onEliminarClick(pos, gastos.get(pos));
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return gastos.size();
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