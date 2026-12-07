
package com.cabrera.inventario.services;

import com.cabrera.inventario.dao.ProveedorDAO;
import com.cabrera.inventario.dao.ProveedorDAOImpl;
import com.cabrera.inventario.models.Proveedor;

import java.util.List;

// Gestiona las operaciones y reglas de negocio de los proveedores.
public class ProveedorService {

    private final ProveedorDAO proveedorDAO;

    public ProveedorService() {
        this.proveedorDAO = new ProveedorDAOImpl();
    }

    public ProveedorService(ProveedorDAO proveedorDAO) {
        this.proveedorDAO = proveedorDAO;
    }

    // Obtiene todos los proveedores registrados.
    public List<Proveedor> obtenerTodos() {
        return proveedorDAO.obtenerTodos();
    }

    // Registra o actualiza un proveedor según su identificador.
    public boolean guardar(Proveedor proveedor) {
        if (proveedor == null || proveedor.getNombre() == null
                || proveedor.getNombre().trim().isEmpty()) {
            return false;
        }

        if (proveedor.getIdProveedor() == 0) {
            return proveedorDAO.crear(proveedor);
        }

        return proveedorDAO.actualizar(proveedor);
    }

    // Elimina un proveedor mediante su identificador.
    public boolean eliminar(int idProveedor) {
        if (idProveedor <= 0) {
            return false;
        }

        return proveedorDAO.eliminar(idProveedor);
    }
}
