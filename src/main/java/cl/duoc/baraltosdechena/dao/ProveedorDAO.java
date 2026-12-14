package cl.duoc.baraltosdechena.dao;

import cl.duoc.baraltosdechena.conexion.ConexionBD;
import cl.duoc.baraltosdechena.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO implements IProveedorDAO {

    @Override
    public boolean insertar(Proveedor proveedor) throws SQLException {
        String sql = "INSERT INTO proveedor (rut, razon_social, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, proveedor.getRut());
            ps.setString(2, proveedor.getRazonSocial());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getCorreo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Proveedor buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, razon_social, telefono, correo FROM proveedor WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Proveedor.normalizarRut(rut));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Proveedor> listarTodos() throws SQLException {
        List<Proveedor> lista = new ArrayList<Proveedor>();
        String sql = "SELECT rut, razon_social, telefono, correo FROM proveedor ORDER BY razon_social";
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
    public boolean actualizar(Proveedor proveedor) throws SQLException {
        String sql = "UPDATE proveedor SET razon_social = ?, telefono = ?, correo = ? WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, proveedor.getRazonSocial());
            ps.setString(2, proveedor.getTelefono());
            ps.setString(3, proveedor.getCorreo());
            ps.setString(4, proveedor.getRut());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM proveedor WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Proveedor.normalizarRut(rut));
            return ps.executeUpdate() > 0;
        }
    }

    private Proveedor mapear(ResultSet rs) throws SQLException {
        return new Proveedor(
                rs.getString("rut"),
                rs.getString("razon_social"),
                rs.getString("telefono"),
                rs.getString("correo"));
    }
}
