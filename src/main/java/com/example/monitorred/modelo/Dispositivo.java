
package com.example.monitorred.modelo;

public class Dispositivo {
    private Integer id;
    private String nombre;
    private String ip;
    private String tipo;
    private boolean activo;

    public Dispositivo(Integer id, String nombre, String ip, String tipo, boolean activo) {
        this.id = id; this.nombre = nombre; this.ip = ip; this.tipo = tipo; this.activo = activo;
    }
    public Dispositivo(String nombre, String ip, String tipo) { this(null, nombre, ip, tipo, true); }
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
