
package com.example.monitorred.db;

import java.sql.*;
import java.security.MessageDigest;

public class Conexion {
    private static final String URL = "jdbc:sqlite:monitorred.db";

    static {
        inicializar();
    }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    private static void inicializar() {
        try (Connection con = getConexion(); Statement st = con.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS usuarios (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password_hash TEXT NOT NULL," +
                    "activo INTEGER NOT NULL DEFAULT 1," +
                    "creado_en TEXT DEFAULT CURRENT_TIMESTAMP" +
                    ")");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS dispositivos (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nombre TEXT NOT NULL," +
                    "ip TEXT NOT NULL," +
                    "tipo TEXT," +
                    "activo INTEGER NOT NULL DEFAULT 1," +
                    "creado_en TEXT DEFAULT CURRENT_TIMESTAMP" +
                    ")");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS monitoreo (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "dispositivo_id INTEGER," +
                    "ip TEXT NOT NULL," +
                    "exito INTEGER NOT NULL," +
                    "mensaje TEXT," +
                    "ts TEXT DEFAULT CURRENT_TIMESTAMP" +
                    ")");

            // seed admin/admin
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM usuarios WHERE username='admin'")) {
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement ins = con.prepareStatement("INSERT INTO usuarios(username, password_hash, activo) VALUES('admin', ?, 1)")) {
                        ins.setString(1, sha256("admin"));
                        ins.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return input;
        }
    }
}
