package com.uth.pulperia;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MovimientosActivity extends AppCompatActivity {

    private Spinner spnProducto;
    private Spinner spnTipo;
    private EditText edtCantidad;
    private EditText edtNotas;
    private ListView listaMovimientos;
    private TextView txtVacio;

    private DatabaseHelper bd;
    private List<Producto> productos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_movimientos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bd = new DatabaseHelper(this);

        spnProducto = findViewById(R.id.spnProducto);
        spnTipo = findViewById(R.id.spnTipo);
        edtCantidad = findViewById(R.id.edtCantidad);
        edtNotas = findViewById(R.id.edtNotas);
        listaMovimientos = findViewById(R.id.listaMovimientos);
        txtVacio = findViewById(R.id.txtVacio);

        ArrayAdapter<String> adapterTipo = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, new String[]{"Entrada", "Salida"});
        spnTipo.setAdapter(adapterTipo);

        Button btnRegistrar = findViewById(R.id.btnRegistrar);
        btnRegistrar.setOnClickListener(v -> registrar());

        cargarProductos();
        listarMovimientos();
    }

    private void cargarProductos() {
        productos = bd.obtenerProductos();
        List<String> nombres = new ArrayList<>();
        for (Producto producto : productos) {
            nombres.add(producto.getNombre() + " (stock: " + producto.getStock() + ")");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, nombres);
        spnProducto.setAdapter(adapter);
    }

    private void registrar() {
        if (productos.isEmpty()) {
            Toast.makeText(this, "Primero registra productos", Toast.LENGTH_SHORT).show();
            return;
        }

        String textoCantidad = edtCantidad.getText().toString().trim();
        if (TextUtils.isEmpty(textoCantidad)) {
            edtCantidad.setError("Ingresa la cantidad");
            return;
        }

        int cantidad = Integer.parseInt(textoCantidad);
        if (cantidad <= 0) {
            edtCantidad.setError("La cantidad debe ser mayor a cero");
            return;
        }

        Producto producto = productos.get(spnProducto.getSelectedItemPosition());
        String tipo = spnTipo.getSelectedItem().toString();

        if (tipo.equals("Salida") && cantidad > producto.getStock()) {
            Toast.makeText(this, "No hay suficiente stock disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        String notas = edtNotas.getText().toString().trim();
        int nuevoStock = bd.registrarMovimiento(producto, cantidad, tipo, notas);

        Toast.makeText(this, "Movimiento registrado. Nuevo stock: " + nuevoStock, Toast.LENGTH_SHORT).show();
        if (nuevoStock <= producto.getStockMinimo()) {
            Toast.makeText(this, "⚠ " + producto.getNombre() + " alcanzó el stock mínimo",
                    Toast.LENGTH_LONG).show();
        }

        edtCantidad.setText("");
        edtNotas.setText("");
        cargarProductos();
        listarMovimientos();
    }

    private void listarMovimientos() {
        List<Movimiento> movimientos = bd.obtenerMovimientos();
        MovimientoAdapter adapter = new MovimientoAdapter(this, movimientos);
        listaMovimientos.setAdapter(adapter);
        txtVacio.setVisibility(movimientos.isEmpty() ? TextView.VISIBLE : TextView.GONE);
    }
}
