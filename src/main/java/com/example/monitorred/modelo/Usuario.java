
package com.example.monitorred.modelo;

public class Usuario {
    private Integer id;
    private String username;
    private boolean activo;

    public Usuario(Integer id, String username, boolean activo) {
        this.id = id; this.username = username; this.activo = activo;
    }
    public Integer getId(){ return id; }
    public String getUsername(){ return username; }
    public boolean isActivo(){ return activo; }
    public void setActivo(boolean a){ this.activo = a; }
}
