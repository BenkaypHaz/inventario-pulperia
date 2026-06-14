package com.uth.pulperia;

public class Alerta {

    private int id;
    private int productoId;
    private String tipo;
    private String mensaje;
    private String fecha;
    private String estado;
    private String nombreProducto;

    public Alerta() {
    }

    public Alerta(int id, int productoId, String tipo, String mensaje,
                  String fecha, String estado, String nombreProducto) {
        this.id = id;
        this.productoId = productoId;
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.fecha = fecha;
        this.estado = estado;
        this.nombreProducto = nombreProducto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }
}
