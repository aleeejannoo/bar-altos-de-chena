package cl.duoc.baraltosdechena.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    private static final String HOST = "localhost";
    private static final String PUERTO = "3306";
    private static final String BASE_DATOS = "bar_altos_de_chena";
    private static final String PARAMETROS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS + PARAMETROS;
    private static final String URL_SERVIDOR = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + PARAMETROS;

    private static final String USUARIO = "root";
    private static final String CLAVE = "root";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    // Conexion sin base seleccionada, para poder crearla si todavia no existe
    public static Connection getConnectionServidor() throws SQLException {
        return DriverManager.getConnection(URL_SERVIDOR, USUARIO, CLAVE);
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
                 ResultSet rs = st.executeQuery("SELECT DATABASE()")) {
                if (rs.next()) {
                    System.out.println("Base de datos en uso: " + rs.getString(1));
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
