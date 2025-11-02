
package com.example.monitorred.dao;

import com.example.monitorred.db.Conexion;
import com.example.monitorred.modelo.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public Usuario autenticar(String username, String password) throws SQLException {
        String sql = "SELECT id, username, activo FROM usuarios WHERE username=? AND password_hash=? AND activo=1";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Conexion.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("id"), rs.getString("username"), rs.getInt("activo")==1);
                }
            }
        }
        return null;
    }

    public void crear(String username, String password) throws SQLException {
        String sql = "INSERT INTO usuarios(username, password_hash, activo) VALUES(?,?,1)";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Conexion.sha256(password));
            ps.executeUpdate();
        }
    }

    public void cambiarPassword(int id, String newPassword) throws SQLException {
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement("UPDATE usuarios SET password_hash=? WHERE id=?")) {
            ps.setString(1, Conexion.sha256(newPassword));
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void desactivar(int id) throws SQLException {
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement("UPDATE usuarios SET activo=0 WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
    public void reactivar(int id) throws SQLException {
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement("UPDATE usuarios SET activo=1 WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public List<Usuario> listar(boolean soloActivos) throws SQLException {
        String sql = "SELECT id, username, activo FROM usuarios " + (soloActivos ? "WHERE activo=1 " : "") + "ORDER BY id DESC";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<Usuario> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new Usuario(rs.getInt("id"), rs.getString("username"), rs.getInt("activo")==1));
            }
            return lista;
        }
    }
}
