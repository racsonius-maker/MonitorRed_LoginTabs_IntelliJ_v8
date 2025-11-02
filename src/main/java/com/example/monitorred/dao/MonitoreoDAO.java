
package com.example.monitorred.dao;

import com.example.monitorred.db.Conexion;
import com.example.monitorred.modelo.MonitoreoRegistro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MonitoreoDAO {
    public void insertar(Integer dispositivoId, String ip, boolean exito, String mensaje) throws SQLException {
        String sql = "INSERT INTO monitoreo(dispositivo_id, ip, exito, mensaje) VALUES(?,?,?,?)";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            if(dispositivoId == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, dispositivoId);
            ps.setString(2, ip);
            ps.setInt(3, exito ? 1 : 0);
            ps.setString(4, mensaje);
            ps.executeUpdate();
        }
    }

    public List<MonitoreoRegistro> listar(boolean soloFallos, int limite) throws SQLException {
        String sql = "SELECT id, dispositivo_id, ip, exito, mensaje, ts FROM monitoreo ";
        if (soloFallos) sql += "WHERE exito=0 ";
        sql += "ORDER BY id DESC LIMIT ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                List<MonitoreoRegistro> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new MonitoreoRegistro(
                        rs.getInt("id"),
                        (rs.getObject("dispositivo_id")==null ? null : rs.getInt("dispositivo_id")),
                        rs.getString("ip"),
                        rs.getInt("exito")==1,
                        rs.getString("mensaje"),
                        rs.getString("ts")
                    ));
                }
                return lista;
            }
        }
    }
}
