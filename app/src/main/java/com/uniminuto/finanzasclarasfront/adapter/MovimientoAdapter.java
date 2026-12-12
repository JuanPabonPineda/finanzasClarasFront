package com.uniminuto.finanzasclarasfront.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uniminuto.finanzasclarasfront.R;
import com.uniminuto.finanzasclarasfront.model.movimientos.movimiento;
import java.util.ArrayList;

public class MovimientoAdapter extends RecyclerView.Adapter<MovimientoAdapter.MovimientoViewHolder> {

    private ArrayList<movimiento> listaMovimientos;
    public MovimientoAdapter(ArrayList<movimiento> listaMovimientos) {
        this.listaMovimientos = listaMovimientos;
    }

    public static class MovimientoViewHolder extends RecyclerView.ViewHolder {

        TextView txtIndicadorTipo;
        TextView txtNombreMovimiento;
        TextView txtCategoriaCuenta;
        TextView txtFechaMovimiento;
        TextView txtValorMovimiento;

        public MovimientoViewHolder(@NonNull View itemView) {
            super(itemView);

            txtIndicadorTipo = itemView.findViewById(R.id.txtIndicadorTipo);
            txtNombreMovimiento = itemView.findViewById(R.id.txtNombreMovimiento);
            txtCategoriaCuenta = itemView.findViewById(R.id.txtCategoriaCuenta);
            txtFechaMovimiento = itemView.findViewById(R.id.txtFechaMovimiento);
            txtValorMovimiento = itemView.findViewById(R.id.txtValorMovimiento);
        }

    }
    @NonNull
    @Override
    public MovimientoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movimiento, parent, false);

        return new MovimientoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovimientoViewHolder holder, int position) {

        movimiento movimientoActual = listaMovimientos.get(position);
        holder.txtNombreMovimiento.setText(movimientoActual.getDescripcion());

        holder.txtCategoriaCuenta.setText(
                movimientoActual.getCategoria() + " · " + movimientoActual.getCuenta()
        );

        holder.txtFechaMovimiento.setText(movimientoActual.getFecha());

        holder.txtValorMovimiento.setText(
                String.format(java.util.Locale.getDefault(), "$%,d", movimientoActual.getMonto())
        );
        if (movimientoActual.getTipo().equals(movimiento.INGRESO)) {

            holder.txtIndicadorTipo.setText("+");
            holder.txtIndicadorTipo.setTextColor(
                    holder.itemView.getContext().getColor(R.color.fc_income)
            );
            holder.txtIndicadorTipo.setBackgroundResource(
                    R.drawable.bg_indicador_ingreso
            );

        } else {

            holder.txtIndicadorTipo.setText("-");
            holder.txtIndicadorTipo.setTextColor(
                    holder.itemView.getContext().getColor(R.color.fc_expense)
            );
            holder.txtIndicadorTipo.setBackgroundResource(
                    R.drawable.bg_indicador_gasto
            );
        }

    }

    public void actualizarLista(ArrayList<movimiento> nuevosMovimientos) {

        // Reemplazar la lista anterior por la nueva
        this.listaMovimientos = nuevosMovimientos;

        // Notifica al RecyclerView los cambios
        notifyDataSetChanged();
    }


    @Override
    public int getItemCount() {
        return listaMovimientos.size();
    }
}