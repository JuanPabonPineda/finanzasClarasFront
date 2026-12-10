package com.uniminuto.finanzasclarasfront.model.movimientos;

public class movimiento {
    // declaro los tipos de movimientos
    public static final String INGRESO = "INGRESO";
    public static final String GASTO = "GASTO";

    // estos son los atributos
    private long id;
    private String tipo;
    private long monto;
    private String cuenta;
    private String categoria;
    private String fecha;
    private String descripcion;

    // creo el constructor vacio
    public movimiento() {
    }

    // creo el Constructor principal
    public movimiento(String tipo, long monto, String cuenta,
                      String categoria, String fecha, String descripcion) {
        this.tipo = tipo;
        this.monto = monto;
        this.cuenta = cuenta;
        this.categoria = categoria;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    // estos son los Métodos para consultar y modificar los atributos

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public long getMonto() {
        return monto;
    }

    public void setMonto(long monto) {
        this.monto = monto;
    }

    public String getCuenta() {
        return cuenta;
    }

    public void setCuenta(String cuenta) {
        this.cuenta = cuenta;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
