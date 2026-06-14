package com.uth.pulperia;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "pulperia.db";
    private static final int VERSION_BD = 1;

    public static final String TABLA_PRODUCTS = "products";
    public static final String TABLA_MOVEMENTS = "movements";
    public static final String TABLA_ALERTS = "alerts";

    public DatabaseHelper(@Nullable Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLA_PRODUCTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "price REAL, " +
                "stock INTEGER, " +
                "barcode TEXT, " +
                "min_stock INTEGER, " +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE " + TABLA_MOVEMENTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "product_id INTEGER, " +
                "qty INTEGER, " +
                "type TEXT, " +
                "date TEXT, " +
                "notes TEXT)");

        db.execSQL("CREATE TABLE " + TABLA_ALERTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "product_id INTEGER, " +
                "alert_type TEXT, " +
                "message TEXT, " +
                "date TEXT, " +
                "status TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_MOVEMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_ALERTS);
        onCreate(db);
    }

    private String ahora() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
    }

    public String generarCodigoInterno() {
        return "INT-" + System.currentTimeMillis();
    }

    public boolean existeCodigoBarra(String codigo, int excluirId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_PRODUCTS, new String[]{"id"},
                "barcode = ? AND id <> ?",
                new String[]{codigo, String.valueOf(excluirId)}, null, null, null);
        boolean existe = cursor.getCount() > 0;
        cursor.close();
        return existe;
    }

    public long insertarProducto(Producto producto) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("name", producto.getNombre());
        valores.put("price", producto.getPrecio());
        valores.put("stock", producto.getStock());
        valores.put("barcode", producto.getCodigoBarra());
        valores.put("min_stock", producto.getStockMinimo());
        valores.put("created_at", ahora());
        long id = db.insert(TABLA_PRODUCTS, null, valores);
        db.close();
        return id;
    }

    public int actualizarProducto(Producto producto) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("name", producto.getNombre());
        valores.put("price", producto.getPrecio());
        valores.put("stock", producto.getStock());
        valores.put("barcode", producto.getCodigoBarra());
        valores.put("min_stock", producto.getStockMinimo());
        int filas = db.update(TABLA_PRODUCTS, valores, "id = ?",
                new String[]{String.valueOf(producto.getId())});
        db.close();
        return filas;
    }

    public int eliminarProducto(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLA_MOVEMENTS, "product_id = ?", new String[]{String.valueOf(id)});
        db.delete(TABLA_ALERTS, "product_id = ?", new String[]{String.valueOf(id)});
        int filas = db.delete(TABLA_PRODUCTS, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return filas;
    }

    public List<Producto> obtenerProductos() {
        List<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_PRODUCTS, null, null, null, null, null, "id DESC");

        if (cursor.moveToFirst()) {
            do {
                lista.add(leerProducto(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public List<Producto> obtenerTopCinco() {
        List<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_PRODUCTS, null, null, null, null, null,
                "(price * stock) DESC", "5");

        if (cursor.moveToFirst()) {
            do {
                lista.add(leerProducto(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    private Producto leerProducto(Cursor cursor) {
        return new Producto(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("price")),
                cursor.getInt(cursor.getColumnIndexOrThrow("stock")),
                cursor.getString(cursor.getColumnIndexOrThrow("barcode")),
                cursor.getInt(cursor.getColumnIndexOrThrow("min_stock")),
                cursor.getString(cursor.getColumnIndexOrThrow("created_at"))
        );
    }

    public double valorTotalInventario() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(price * stock) FROM " + TABLA_PRODUCTS, null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public int registrarMovimiento(Producto producto, int cantidad, String tipo, String notas) {
        SQLiteDatabase db = getWritableDatabase();

        int nuevoStock = producto.getStock();
        if (tipo.equals("Entrada")) {
            nuevoStock += cantidad;
        } else {
            nuevoStock -= cantidad;
        }
        if (nuevoStock < 0) {
            nuevoStock = 0;
        }

        String fecha = ahora();

        ContentValues movimiento = new ContentValues();
        movimiento.put("product_id", producto.getId());
        movimiento.put("qty", cantidad);
        movimiento.put("type", tipo);
        movimiento.put("date", fecha);
        movimiento.put("notes", notas);
        db.insert(TABLA_MOVEMENTS, null, movimiento);

        ContentValues actualizar = new ContentValues();
        actualizar.put("stock", nuevoStock);
        db.update(TABLA_PRODUCTS, actualizar, "id = ?",
                new String[]{String.valueOf(producto.getId())});

        if (nuevoStock <= producto.getStockMinimo()) {
            ContentValues alerta = new ContentValues();
            alerta.put("product_id", producto.getId());
            alerta.put("alert_type", "STOCK_MINIMO");
            alerta.put("message", "El producto " + producto.getNombre() +
                    " alcanzó el stock mínimo (" + nuevoStock + " unidades)");
            alerta.put("date", fecha);
            alerta.put("status", "PENDIENTE");
            db.insert(TABLA_ALERTS, null, alerta);
        }

        db.close();
        return nuevoStock;
    }

    public List<Movimiento> obtenerMovimientos() {
        List<Movimiento> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT m.id, m.product_id, m.qty, m.type, m.date, m.notes, p.name " +
                        "FROM " + TABLA_MOVEMENTS + " m " +
                        "LEFT JOIN " + TABLA_PRODUCTS + " p ON m.product_id = p.id " +
                        "ORDER BY m.id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                lista.add(new Movimiento(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getInt(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public List<Alerta> obtenerAlertas() {
        List<Alerta> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT a.id, a.product_id, a.alert_type, a.message, a.date, a.status, p.name " +
                        "FROM " + TABLA_ALERTS + " a " +
                        "LEFT JOIN " + TABLA_PRODUCTS + " p ON a.product_id = p.id " +
                        "ORDER BY a.id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                lista.add(new Alerta(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public int contarAlertasPendientes() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_ALERTS, new String[]{"id"},
                "status = ?", new String[]{"PENDIENTE"}, null, null, null);
        int total = cursor.getCount();
        cursor.close();
        db.close();
        return total;
    }

    public void marcarAlertaVista(int id) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("status", "VISTA");
        db.update(TABLA_ALERTS, valores, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void eliminarAlerta(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLA_ALERTS, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}
