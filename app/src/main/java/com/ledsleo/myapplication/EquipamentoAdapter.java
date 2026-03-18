package com.ledsleo.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.BreakIterator;
import java.util.ArrayList;

public class EquipamentoAdapter extends RecyclerView.Adapter<EquipamentoAdapter.ViewHolder> {

    private final ArrayList<Equipamento> equipamentosList;
    private final ArrayList<Equipamento> selecionados;

    public EquipamentoAdapter(ArrayList<Equipamento> equipamentosList) {
        this.equipamentosList = equipamentosList;
        this.selecionados = new ArrayList<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflar o layout individual do item
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_equipamento, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Equipamento equipamento = equipamentosList.get(position);

        // Configurar o texto do equipamento
        holder.tvEquipamento.setText(equipamento.getEquipamento());
        holder.tvPatrimonio.setText(equipamento.getPatrimonio());

        // Alterar a aparência com base na seleção
        if (selecionados.contains(equipamento)) {
            holder.itemView.setBackgroundColor(Color.LTGRAY); // Selecionado
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE); // Não selecionado
        }

        // Listener de clique para selecionar ou desmarcar
        holder.itemView.setOnClickListener(v -> {
            if (selecionados.contains(equipamento)) {
                selecionados.remove(equipamento);
                holder.itemView.setBackgroundColor(Color.WHITE); // Deselecionar
            } else {
                selecionados.add(equipamento);
                holder.itemView.setBackgroundColor(Color.LTGRAY); // Selecionar
            }
        });
    }

    @Override
    public int getItemCount() {
        return equipamentosList.size();
    }

    public ArrayList<Equipamento> getSelecionados() {
        return selecionados;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPatrimonio;
        TextView tvEquipamento;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Associar o TextView ao ViewHolder
            tvEquipamento = itemView.findViewById(R.id.tvEquipamento);
            tvPatrimonio = itemView.findViewById(R.id.tvPatrimonio);
        }
    }
}
