package cl.duoc.baraltosdechena.dao;

import cl.duoc.baraltosdechena.model.Bebestible;

import java.sql.SQLException;
import java.util.List;

public interface IBebestibleDAO {

    boolean insertar(Bebestible bebestible) throws SQLException;

    Bebestible buscarPorCodigo(String codigo) throws SQLException;

    List<Bebestible> listarTodos() throws SQLException;

    boolean actualizar(Bebestible bebestible) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;
}
