package com.salvaarance.habitat.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.salvaarance.habitat.R;
import com.salvaarance.habitat.model.Vivienda;

import java.util.List;

public class ViviendaAdapter extends RecyclerView.Adapter<ViviendaAdapter.ViviendaHolder> {
    private List<Vivienda> viviendas;
    private OnItemClickListener itemListener;

    public ViviendaAdapter(List<Vivienda> viviendas, OnItemClickListener listener) {
        this.viviendas = viviendas;
        this.itemListener = listener;
    }

    public void setViviendas(List<Vivienda> viviendas) {
        this.viviendas = viviendas;
        notifyDataSetChanged();
    }

    public static class ViviendaHolder extends RecyclerView.ViewHolder {

        ImageView ivMiniatura;
        TextView tvTitulo;
        TextView tvUbicacion;
        TextView tvCaracteristicas;
        TextView tvPrecio;

        public ViviendaHolder(@NonNull View itemView) {
            super(itemView);
            ivMiniatura = itemView.findViewById(R.id.ivMiniatura);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvUbicacion = itemView.findViewById(R.id.tvUbicacion);
            tvCaracteristicas = itemView.findViewById(R.id.tvCaracteristicas);
            tvPrecio = itemView.findViewById(R.id.tvPrecio);
        }

        public void assignData(Vivienda vivienda, final OnItemClickListener onItemClickListener) {
            ivMiniatura.setImageResource(vivienda.getImagenDrawableId());
            tvTitulo.setText(vivienda.getTitulo());
            tvUbicacion.setText(vivienda.getCiudad() + ", " + vivienda.getDireccion());
            tvCaracteristicas.setText(vivienda.getHabitaciones() + " hab · " + vivienda.getM2() + " m2");
            tvPrecio.setText(vivienda.getPrecioFormateado());

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onItemClickListener.onItemClick(vivienda);
                }
            });
        }
    }

    @NonNull
    @Override
    public ViviendaAdapter.ViviendaHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vivienda, parent, false);
        return new ViviendaHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViviendaAdapter.ViviendaHolder holder, int position) {
        holder.assignData(viviendas.get(position), itemListener);
    }

    @Override
    public int getItemCount() {
        return viviendas.size();
    }

    public interface OnItemClickListener {
        void onItemClick(Vivienda vivienda);
    }
}
