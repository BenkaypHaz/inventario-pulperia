package com.uth.pulperia;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

public class MovimientoAdapter extends BaseAdapter {

    private final Context context;
    private final List<Movimiento> movimientos;

    public MovimientoAdapter(Context context, List<Movimiento> movimientos) {
        this.context = context;
        this.movimientos = movimientos;
    }

    @Override
    public int getCount() {
        return movimientos.size();
    }

    @Override
    public Object getItem(int position) {
        return movimientos.get(position);
    }

    @Override
    public long getItemId(int position) {
        return movimientos.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_movimiento, parent, false);
        }

        TextView txtTitulo = convertView.findViewById(R.id.txtTituloItem);
        TextView txtDetalle = convertView.findViewById(R.id.txtDetalleItem);

        Movimiento movimiento = movimientos.get(position);

        txtTitulo.setText(String.format(Locale.getDefault(), "%s  %s  (%d uds)",
                movimiento.getTipo(), movimiento.getNombreProducto(), movimiento.getCantidad()));

        String detalle = movimiento.getFecha();
        if (movimiento.getNotas() != null && !movimiento.getNotas().isEmpty()) {
            detalle += "  •  " + movimiento.getNotas();
        }
        txtDetalle.setText(detalle);

        return convertView;
    }
}
