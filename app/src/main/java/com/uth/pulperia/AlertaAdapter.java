package com.uth.pulperia;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class AlertaAdapter extends BaseAdapter {

    private final Context context;
    private final List<Alerta> alertas;

    public AlertaAdapter(Context context, List<Alerta> alertas) {
        this.context = context;
        this.alertas = alertas;
    }

    @Override
    public int getCount() {
        return alertas.size();
    }

    @Override
    public Object getItem(int position) {
        return alertas.get(position);
    }

    @Override
    public long getItemId(int position) {
        return alertas.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_alerta, parent, false);
        }

        TextView txtTitulo = convertView.findViewById(R.id.txtTituloItem);
        TextView txtDetalle = convertView.findViewById(R.id.txtDetalleItem);

        Alerta alerta = alertas.get(position);

        txtTitulo.setText(alerta.getMensaje());
        txtDetalle.setText(alerta.getFecha() + "  •  " + alerta.getEstado());

        if (alerta.getEstado().equals("PENDIENTE")) {
            txtTitulo.setTextColor(0xFFC62828);
        } else {
            txtTitulo.setTextColor(0xFF222222);
        }

        return convertView;
    }
}
