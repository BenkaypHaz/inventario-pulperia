package com.uth.pulperia;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class AlertasActivity extends AppCompatActivity {

    private ListView listaAlertas;
    private TextView txtVacio;
    private DatabaseHelper bd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_alertas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bd = new DatabaseHelper(this);

        listaAlertas = findViewById(R.id.listaAlertas);
        txtVacio = findViewById(R.id.txtVacio);

        listaAlertas.setOnItemClickListener((parent, view, position, id) -> {
            Alerta alerta = (Alerta) parent.getItemAtPosition(position);
            mostrarOpciones(alerta);
        });

        listarAlertas();
    }

    private void listarAlertas() {
        List<Alerta> alertas = bd.obtenerAlertas();
        AlertaAdapter adapter = new AlertaAdapter(this, alertas);
        listaAlertas.setAdapter(adapter);
        txtVacio.setVisibility(alertas.isEmpty() ? TextView.VISIBLE : TextView.GONE);
    }

    private void mostrarOpciones(Alerta alerta) {
        new AlertDialog.Builder(this)
                .setTitle("Alerta")
                .setMessage(alerta.getMensaje() + "\n\nFecha: " + alerta.getFecha() +
                        "\nEstado: " + alerta.getEstado())
                .setPositiveButton("Marcar como vista", (dialog, which) -> {
                    bd.marcarAlertaVista(alerta.getId());
                    listarAlertas();
                })
                .setNegativeButton("Eliminar", (dialog, which) -> {
                    bd.eliminarAlerta(alerta.getId());
                    listarAlertas();
                })
                .setNeutralButton("Cerrar", null)
                .show();
    }
}
