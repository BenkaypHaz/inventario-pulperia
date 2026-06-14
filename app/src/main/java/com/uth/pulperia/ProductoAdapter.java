package com.uth.pulperia;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

public class ProductoAdapter extends BaseAdapter {

    private final Context context;
    private final List<Producto> productos;

    public ProductoAdapter(Context context, List<Producto> productos) {
        this.context = context;
        this.productos = productos;
    }

    @Override
    public int getCount() {
        return productos.size();
    }

    @Override
    public Object getItem(int position) {
        return productos.get(position);
    }

    @Override
    public long getItemId(int position) {
        return productos.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_producto, parent, false);
        }

        TextView txtTitulo = convertView.findViewById(R.id.txtTituloItem);
        TextView txtDetalle = convertView.findViewById(R.id.txtDetalleItem);

        Producto producto = productos.get(position);

        txtTitulo.setText(producto.getNombre() + "  (" + producto.getCodigoBarra() + ")");

        String detalle = String.format(Locale.getDefault(), "L %.2f  •  Stock: %d",
                producto.getPrecio(), producto.getStock());
        if (producto.getStock() <= producto.getStockMinimo()) {
            detalle += "  ⚠ stock mínimo";
            txtDetalle.setTextColor(0xFFC62828);
        } else {
            txtDetalle.setTextColor(0xFF666666);
        }
        txtDetalle.setText(detalle);

        return convertView;
    }
}
