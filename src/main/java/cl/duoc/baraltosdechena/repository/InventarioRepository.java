package cl.duoc.baraltosdechena.repository;

import cl.duoc.baraltosdechena.dao.IBebestibleDAO;
import cl.duoc.baraltosdechena.dao.IProveedorDAO;
import cl.duoc.baraltosdechena.model.Bebestible;
import cl.duoc.baraltosdechena.model.Proveedor;

import java.sql.SQLException;
import java.util.List;

public class InventarioRepository {

    private final IProveedorDAO proveedorDAO;
    private final IBebestibleDAO bebestibleDAO;

    public InventarioRepository(IProveedorDAO proveedorDAO, IBebestibleDAO bebestibleDAO) {
        if (proveedorDAO == null || bebestibleDAO == null) {
            throw new IllegalArgumentException("Los DAOs no pueden ser nulos.");
        }
        this.proveedorDAO = proveedorDAO;
        this.bebestibleDAO = bebestibleDAO;
    }

    public List<Proveedor> listarProveedores() throws SQLException {
        return proveedorDAO.listarTodos();
    }

    public Proveedor buscarProveedorPorRut(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            return null;
        }
        return proveedorDAO.buscarPorRut(rut);
    }

    public boolean registrarProveedor(Proveedor proveedor) throws SQLException {
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor no puede ser nulo.");
        }
        if (proveedorDAO.buscarPorRut(proveedor.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un proveedor con el RUT " + proveedor.getRut() + ".");
        }
        return proveedorDAO.insertar(proveedor);
    }

    public boolean actualizarProveedor(Proveedor proveedor) throws SQLException {
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor no puede ser nulo.");
        }
        if (proveedorDAO.buscarPorRut(proveedor.getRut()) == null) {
            throw new IllegalArgumentException("No existe un proveedor con el RUT " + proveedor.getRut() + ".");
        }
        return proveedorDAO.actualizar(proveedor);
    }

    public boolean eliminarProveedor(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del proveedor es obligatorio.");
        }
        String rutNormalizado = Proveedor.normalizarRut(rut);
        if (proveedorDAO.buscarPorRut(rutNormalizado) == null) {
            throw new IllegalArgumentException("No existe un proveedor con el RUT " + rutNormalizado + ".");
        }
        List<Bebestible> bebestibles = bebestibleDAO.listarTodos();
        for (Bebestible b : bebestibles) {
            if (rutNormalizado.equals(b.getRutProveedor())) {
                throw new IllegalStateException("No se puede eliminar un proveedor que tiene bebestibles asociados.");
            }
        }
        return proveedorDAO.eliminar(rutNormalizado);
    }

    public List<Bebestible> listarBebestibles() throws SQLException {
        List<Bebestible> bebestibles = bebestibleDAO.listarTodos();
        List<Proveedor> proveedores = proveedorDAO.listarTodos();
        for (Bebestible b : bebestibles) {
            Proveedor proveedor = buscarProveedorEnLista(proveedores, b.getRutProveedor());
            if (proveedor != null) {
                b.setProveedor(proveedor);
            }
        }
        return bebestibles;
    }

    public Bebestible buscarBebestiblePorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        Bebestible bebestible = bebestibleDAO.buscarPorCodigo(codigoNormalizado);
        if (bebestible != null) {
            Proveedor proveedor = proveedorDAO.buscarPorRut(bebestible.getRutProveedor());
            if (proveedor != null) {
                bebestible.setProveedor(proveedor);
            }
        }
        return bebestible;
    }

    public boolean registrarBebestible(Bebestible bebestible) throws SQLException {
        if (bebestible == null) {
            throw new IllegalArgumentException("El bebestible no puede ser nulo.");
        }
        if (bebestibleDAO.buscarPorCodigo(bebestible.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un bebestible con el codigo " + bebestible.getCodigo() + ".");
        }
        Proveedor proveedor = proveedorDAO.buscarPorRut(bebestible.getRutProveedor());
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor indicado no existe.");
        }
        bebestible.setEstado(Bebestible.ESTADO_POR_DEFECTO);
        bebestible.setProveedor(proveedor);
        return bebestibleDAO.insertar(bebestible);
    }

    public boolean editarBebestible(Bebestible bebestible) throws SQLException {
        if (bebestible == null) {
            throw new IllegalArgumentException("El bebestible no puede ser nulo.");
        }
        Bebestible actual = bebestibleDAO.buscarPorCodigo(bebestible.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException("No existe un bebestible con el codigo " + bebestible.getCodigo() + ".");
        }
        if ("Agotado".equals(actual.getEstado())) {
            throw new IllegalStateException("No se puede editar un bebestible en estado Agotado.");
        }
        if (!actual.getTipo().equals(bebestible.getTipo())) {
            throw new IllegalArgumentException("No se puede cambiar el tipo de un bebestible existente.");
        }
        validarCambioEstado(actual.getEstado(), bebestible.getEstado());

        Proveedor proveedor = proveedorDAO.buscarPorRut(bebestible.getRutProveedor());
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor indicado no existe.");
        }
        bebestible.setProveedor(proveedor);
        return bebestibleDAO.actualizar(bebestible);
    }

    public boolean eliminarBebestible(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo del bebestible es obligatorio.");
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        Bebestible actual = bebestibleDAO.buscarPorCodigo(codigoNormalizado);
        if (actual == null) {
            throw new IllegalArgumentException("No existe un bebestible con el codigo " + codigoNormalizado + ".");
        }
        if ("Agotado".equals(actual.getEstado())) {
            throw new IllegalStateException("No se puede eliminar un bebestible en estado Agotado.");
        }
        return bebestibleDAO.eliminar(codigoNormalizado);
    }

    public int contarBebestibles() throws SQLException {
        return bebestibleDAO.listarTodos().size();
    }

    public int calcularTotalPrecioVenta() throws SQLException {
        List<Bebestible> lista = bebestibleDAO.listarTodos();
        int total = 0;
        for (Bebestible b : lista) {
            total = total + b.calcularPrecioVenta();
        }
        return total;
    }

    private void validarCambioEstado(String estadoActual, String estadoNuevo) {
        if (estadoNuevo == null || estadoNuevo.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado del bebestible es obligatorio.");
        }
        if (estadoActual.equals(estadoNuevo)) {
            return;
        }
        String siguiente = Bebestible.obtenerSiguienteEstado(estadoActual);
        if (siguiente == null || !siguiente.equals(estadoNuevo)) {
            throw new IllegalArgumentException(
                    "Cambio de estado no permitido. Desde '" + estadoActual
                    + "' solo puede mantenerse o avanzar a '" + siguiente + "'.");
        }
    }

    private Proveedor buscarProveedorEnLista(List<Proveedor> proveedores, String rut) {
        for (Proveedor p : proveedores) {
            if (p.getRut().equals(rut)) {
                return p;
            }
        }
        return null;
    }
}
