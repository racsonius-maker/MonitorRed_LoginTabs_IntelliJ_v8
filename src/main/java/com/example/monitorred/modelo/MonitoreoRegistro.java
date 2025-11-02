
package com.example.monitorred.modelo;

public class MonitoreoRegistro {
    private Integer id;
    private Integer dispositivoId;
    private String ip;
    private boolean exito;
    private String mensaje;
    private String ts;

    public MonitoreoRegistro(Integer id, Integer dispositivoId, String ip, boolean exito, String mensaje, String ts){
        this.id=id; this.dispositivoId=dispositivoId; this.ip=ip; this.exito=exito; this.mensaje=mensaje; this.ts=ts;
    }

    public Integer getId(){ return id; }
    public Integer getDispositivoId(){ return dispositivoId; }
    public String getIp(){ return ip; }
    public boolean isExito(){ return exito; }
    public String getMensaje(){ return mensaje; }
    public String getTs(){ return ts; }
}
