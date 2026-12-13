package cl.duoc.baraltosdechena.conexion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class InicializadorBD {

    private static final String RUTA_SCRIPT = "db/bar_altos_de_chena.sql";

    public static void inicializar() throws SQLException {
        String[] sentencias = leerSentencias();

        try (Connection conn = ConexionBD.getConnection();
             Statement st = conn.createStatement()) {
            conn.setAutoCommit(false);
            try {
                for (int i = 0; i < sentencias.length; i++) {
                    String sentencia = sentencias[i].trim();
                    if (!sentencia.isEmpty()) {
                        st.execute(sentencia);
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static String[] leerSentencias() throws SQLException {
        List<String> lineas;
        try {
            lineas = Files.readAllLines(Paths.get(RUTA_SCRIPT), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el script " + RUTA_SCRIPT + ": " + e.getMessage(), e);
        }

        StringBuilder script = new StringBuilder();
        for (String linea : lineas) {
            String limpia = linea.trim();
            if (limpia.isEmpty() || limpia.startsWith("--")) {
                continue;
            }
            script.append(linea).append("\n");
        }
        return script.toString().split(";");
    }
}
