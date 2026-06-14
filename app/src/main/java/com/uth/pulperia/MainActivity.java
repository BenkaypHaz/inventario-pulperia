package com.uth.pulperia;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText edtNombre, edtPrecio, edtStock, edtCodigo, edtStockMinimo;
    private ListView listaProductos;

    private DatabaseHelper bd;

    private int idSeleccionado = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bd = new DatabaseHelper(this);

        edtNombre = findViewById(R.id.edtNombre);
        edtPrecio = findViewById(R.id.edtPrecio);
        edtStock = findViewById(R.id.edtStock);
        edtCodigo = findViewById(R.id.edtCodigo);
        edtStockMinimo = findViewById(R.id.edtStockMinimo);
        listaProductos = findViewById(R.id.listaProductos);

        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnActualizar = findViewById(R.id.btnActualizar);
        Button btnEliminar = findViewById(R.id.btnEliminar);
        Button btnLimpiar = findViewById(R.id.btnLimpiar);
        Button btnMovimientos = findViewById(R.id.btnMovimientos);
        Button btnResumen = findViewById(R.id.btnResumen);
        Button btnAlertas = findViewById(R.id.btnAlertas);

        btnGuardar.setOnClickListener(v -> guardar());
        btnActualizar.setOnClickListener(v -> actualizar());
        btnEliminar.setOnClickListener(v -> eliminar());
        btnLimpiar.setOnClickListener(v -> limpiarFormulario());
        btnMovimientos.setOnClickListener(v ->
                startActivity(new Intent(this, MovimientosActivity.class)));
        btnResumen.setOnClickListener(v ->
                startActivity(new Intent(this, ResumenActivity.class)));
        btnAlertas.setOnClickListener(v ->
                startActivity(new Intent(this, AlertasActivity.class)));

        listaProductos.setOnItemClickListener((parent, view, position, id) -> {
            Producto producto = (Producto) parent.getItemAtPosition(position);
            cargarEnFormulario(producto);
        });

        listarProductos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        listarProductos();
    }

    private void guardar() {
        if (!formularioValido()) {
            return;
        }

        Producto producto = leerFormulario();
        if (!resolverCodigo(producto, 0)) {
            return;
        }

        long id = bd.insertarProducto(producto);
        if (id != -1) {
            Toast.makeText(this, "Producto registrado", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            listarProductos();
        } else {
            Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show();
        }
    }

    private void actualizar() {
        if (idSeleccionado == 0) {
            Toast.makeText(this, "Primero selecciona un producto de la lista", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!formularioValido()) {
            return;
        }

        Producto producto = leerFormulario();
        producto.setId(idSeleccionado);
        if (!resolverCodigo(producto, idSeleccionado)) {
            return;
        }

        int filas = bd.actualizarProducto(producto);
        if (filas > 0) {
            Toast.makeText(this, "Producto actualizado", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            listarProductos();
        } else {
            Toast.makeText(this, "No se pudo actualizar", Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminar() {
        if (idSeleccionado == 0) {
            Toast.makeText(this, "Primero selecciona un producto de la lista", Toast.LENGTH_SHORT).show();
            return;
        }
        int filas = bd.eliminarProducto(idSeleccionado);
        if (filas > 0) {
            Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            listarProductos();
        } else {
            Toast.makeText(this, "No se pudo eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean resolverCodigo(Producto producto, int idActual) {
        String codigo = producto.getCodigoBarra();
        if (TextUtils.isEmpty(codigo)) {
            producto.setCodigoBarra(bd.generarCodigoInterno());
            return true;
        }
        if (bd.existeCodigoBarra(codigo, idActual)) {
            edtCodigo.setError("Ese código de barras ya existe");
            return false;
        }
        return true;
    }

    private void listarProductos() {
        List<Producto> productos = bd.obtenerProductos();
        ProductoAdapter adapter = new ProductoAdapter(this, productos);
        listaProductos.setAdapter(adapter);
    }

    private void cargarEnFormulario(Producto producto) {
        idSeleccionado = producto.getId();
        edtNombre.setText(producto.getNombre());
        edtPrecio.setText(String.valueOf(producto.getPrecio()));
        edtStock.setText(String.valueOf(producto.getStock()));
        edtCodigo.setText(producto.getCodigoBarra());
        edtStockMinimo.setText(String.valueOf(producto.getStockMinimo()));
    }

    private Producto leerFormulario() {
        Producto producto = new Producto();
        producto.setNombre(edtNombre.getText().toString().trim());
        producto.setPrecio(Double.parseDouble(edtPrecio.getText().toString().trim()));
        producto.setStock(Integer.parseInt(edtStock.getText().toString().trim()));
        producto.setCodigoBarra(edtCodigo.getText().toString().trim());

        String minimo = edtStockMinimo.getText().toString().trim();
        producto.setStockMinimo(TextUtils.isEmpty(minimo) ? 5 : Integer.parseInt(minimo));
        return producto;
    }

    private boolean formularioValido() {
        if (TextUtils.isEmpty(edtNombre.getText().toString().trim())) {
            edtNombre.setError("Ingresa el nombre");
            return false;
        }
        if (TextUtils.isEmpty(edtPrecio.getText().toString().trim())) {
            edtPrecio.setError("Ingresa el precio");
            return false;
        }
        if (TextUtils.isEmpty(edtStock.getText().toString().trim())) {
            edtStock.setError("Ingresa el stock");
            return false;
        }
        return true;
    }

    private void limpiarFormulario() {
        idSeleccionado = 0;
        edtNombre.setText("");
        edtPrecio.setText("");
        edtStock.setText("");
        edtCodigo.setText("");
        edtStockMinimo.setText("");
        edtNombre.requestFocus();
    }
}
