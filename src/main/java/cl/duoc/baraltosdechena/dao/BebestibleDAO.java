package cl.duoc.baraltosdechena.dao;

import cl.duoc.baraltosdechena.conexion.ConexionBD;
import cl.duoc.baraltosdechena.model.Bebestible;
import cl.duoc.baraltosdechena.model.BebidaSinAlcohol;
import cl.duoc.baraltosdechena.model.Cerveza;
import cl.duoc.baraltosdechena.model.Destilado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BebestibleDAO implements IBebestibleDAO {

    private static final String COLUMNAS = "codigo, tipo, nombre, marca, volumen_ml, costo_base, estado, "
            + "grado_alcoholico, categoria, formato, variedad, endulzante, rut_proveedor";

    @Override
    public boolean insertar(Bebestible bebestible) throws SQLException {
        String sql = "INSERT INTO bebestible (" + COLUMNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bebestible.getCodigo());
            ps.setString(2, bebestible.getTipo());
            ps.setString(3, bebestible.getNombre());
            ps.setString(4, bebestible.getMarca());
            ps.setInt(5, bebestible.getVolumenMl());
            ps.setInt(6, bebestible.getCostoBase());
            ps.setString(7, bebestible.getEstado());
            llenarCamposSubtipo(ps, bebestible, 8);
            ps.setString(13, bebestible.getRutProveedor());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Bebestible buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM bebestible WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Bebestible> listarTodos() throws SQLException {
        List<Bebestible> lista = new ArrayList<Bebestible>();
        String sql = "SELECT " + COLUMNAS + " FROM bebestible ORDER BY codigo";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public boolean actualizar(Bebestible bebestible) throws SQLException {
        String sql = "UPDATE bebestible SET tipo = ?, nombre = ?, marca = ?, volumen_ml = ?, costo_base = ?, "
                + "estado = ?, grado_alcoholico = ?, categoria = ?, formato = ?, variedad = ?, endulzante = ?, "
                + "rut_proveedor = ? WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bebestible.getTipo());
            ps.setString(2, bebestible.getNombre());
            ps.setString(3, bebestible.getMarca());
            ps.setInt(4, bebestible.getVolumenMl());
            ps.setInt(5, bebestible.getCostoBase());
            ps.setString(6, bebestible.getEstado());
            llenarCamposSubtipo(ps, bebestible, 7);
            ps.setString(12, bebestible.getRutProveedor());
            ps.setString(13, bebestible.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM bebestible WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    // Llena 5 parametros seguidos: grado_alcoholico, categoria, formato, variedad, endulzante
    private void llenarCamposSubtipo(PreparedStatement ps, Bebestible b, int inicio) throws SQLException {
        if (b instanceof Destilado) {
            Destilado d = (Destilado) b;
            ps.setDouble(inicio, d.getGradoAlcoholico());
            ps.setString(inicio + 1, d.getCategoria());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.VARCHAR);
            ps.setNull(inicio + 4, Types.VARCHAR);
        } else if (b instanceof Cerveza) {
            Cerveza c = (Cerveza) b;
            ps.setDouble(inicio, c.getGradoAlcoholico());
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, c.getFormato());
            ps.setNull(inicio + 3, Types.VARCHAR);
            ps.setNull(inicio + 4, Types.VARCHAR);
        } else if (b instanceof BebidaSinAlcohol) {
            BebidaSinAlcohol s = (BebidaSinAlcohol) b;
            ps.setNull(inicio, Types.DOUBLE);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setString(inicio + 3, s.getVariedad());
            ps.setString(inicio + 4, s.getEndulzante());
        } else {
            throw new SQLException("Tipo de bebestible no soportado: " + b.getClass().getSimpleName());
        }
    }

    private Bebestible mapear(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String marca = rs.getString("marca");
        int volumenMl = rs.getInt("volumen_ml");
        int costoBase = rs.getInt("costo_base");
        String estado = rs.getString("estado");
        String rutProveedor = rs.getString("rut_proveedor");

        if ("DESTILADO".equals(tipo)) {
            return new Destilado(codigo, nombre, marca, volumenMl, costoBase, estado, rutProveedor,
                    rs.getDouble("grado_alcoholico"), rs.getString("categoria"));
        } else if ("CERVEZA".equals(tipo)) {
            return new Cerveza(codigo, nombre, marca, volumenMl, costoBase, estado, rutProveedor,
                    rs.getDouble("grado_alcoholico"), rs.getString("formato"));
        } else if ("BEBIDA_SIN_ALCOHOL".equals(tipo)) {
            return new BebidaSinAlcohol(codigo, nombre, marca, volumenMl, costoBase, estado, rutProveedor,
                    rs.getString("variedad"), rs.getString("endulzante"));
        } else {
            throw new SQLException("Tipo desconocido en la base de datos: " + tipo);
        }
    }
}
