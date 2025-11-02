
package com.example.monitorred.dao;

import com.example.monitorred.db.Conexion;
import com.example.monitorred.modelo.Dispositivo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DispositivoDAO {

    public void insertar(Dispositivo d) throws SQLException {
        String sql = "INSERT INTO dispositivos(nombre, ip, tipo, activo) VALUES(?,?,?,1)";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getNombre());
            ps.setString(2, d.getIp());
            ps.setString(3, d.getTipo());
            ps.executeUpdate();
        }
    }

    public void actualizar(Dispositivo d) throws SQLException {
        String sql = "UPDATE dispositivos SET nombre=?, ip=?, tipo=? WHERE id=?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getNombre());
            ps.setString(2, d.getIp());
            ps.setString(3, d.getTipo());
            ps.setInt(4, d.getId());
            ps.executeUpdate();
        }
    }

    public void desactivar(int id) throws SQLException {
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement("UPDATE dispositivos SET activo=0 WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
    public void reactivar(int id) throws SQLException {
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement("UPDATE dispositivos SET activo=1 WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public List<Dispositivo> listarPorEstado(Integer activoFilter) throws SQLException {
        String sql = "SELECT id, nombre, ip, tipo, activo FROM dispositivos ";
        if (activoFilter != null) sql += "WHERE activo=? ";
        sql += "ORDER BY id DESC";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (activoFilter != null) ps.setInt(1, activoFilter);
            try (ResultSet rs = ps.executeQuery()) {
                List<Dispositivo> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new Dispositivo(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("ip"),
                            rs.getString("tipo"),
                            rs.getInt("activo")==1
                    ));
                }
                return lista;
            }
        }
    }
}
