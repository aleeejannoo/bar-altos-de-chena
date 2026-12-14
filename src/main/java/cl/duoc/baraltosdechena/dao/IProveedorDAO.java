package cl.duoc.baraltosdechena.dao;

import cl.duoc.baraltosdechena.model.Proveedor;

import java.sql.SQLException;
import java.util.List;

public interface IProveedorDAO {

    boolean insertar(Proveedor proveedor) throws SQLException;

    Proveedor buscarPorRut(String rut) throws SQLException;

    List<Proveedor> listarTodos() throws SQLException;

    boolean actualizar(Proveedor proveedor) throws SQLException;

    boolean eliminar(String rut) throws SQLException;
}
