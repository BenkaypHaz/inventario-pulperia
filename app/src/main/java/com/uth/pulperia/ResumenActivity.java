package com.uth.pulperia;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ResumenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_resumen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        DatabaseHelper bd = new DatabaseHelper(this);

        TextView txtTotal = findViewById(R.id.txtTotal);
        ListView listaTop = findViewById(R.id.listaTop);
        TextView txtVacio = findViewById(R.id.txtVacio);

        double total = bd.valorTotalInventario();
        txtTotal.setText(String.format(Locale.getDefault(), "L %.2f", total));

        List<Producto> top = bd.obtenerTopCinco();
        List<String> filas = new ArrayList<>();
        int posicion = 1;
        for (Producto producto : top) {
            double valor = producto.getPrecio() * producto.getStock();
            filas.add(String.format(Locale.getDefault(), "%d. %s  —  L %.2f",
                    posicion, producto.getNombre(), valor));
            posicion++;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, filas);
        listaTop.setAdapter(adapter);
        txtVacio.setVisibility(filas.isEmpty() ? TextView.VISIBLE : TextView.GONE);
    }
}
