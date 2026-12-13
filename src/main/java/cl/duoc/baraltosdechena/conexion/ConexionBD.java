package cl.duoc.baraltosdechena.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:bar_altos_de_chena.db";
    private static final String USUARIO = "";
    private static final String CLAVE = "";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USUARIO, CLAVE);

        // SQLite deja las claves foraneas desactivadas por defecto en cada conexion nueva
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void cerrarConexion(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            if (!conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println("No se pudo cerrar la conexion: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Connection conn = null;
        try {
            conn = getConnection();
            System.out.println("Conexion establecida con la base de datos");

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("PRAGMA foreign_keys")) {
                if (rs.next()) {
                    int estado = rs.getInt(1);
                    if (estado == 1) {
                        System.out.println("Claves foraneas activadas: " + estado);
                    } else {
                        System.out.println("Claves foraneas desactivadas: " + estado);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al conectar con la base de datos: " + e.getMessage());
        } finally {
            cerrarConexion(conn);
            System.out.println("Conexion cerrada");
        }
    }
}
