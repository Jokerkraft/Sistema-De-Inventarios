
package com.cabrera.inventario.services;

import com.cabrera.inventario.dao.MovimientoInventarioDAO;
import com.cabrera.inventario.dao.MovimientoInventarioDAOImpl;
import com.cabrera.inventario.dao.ProductoDAO;
import com.cabrera.inventario.dao.ProductoDAOImpl;
import com.cabrera.inventario.models.MovimientoInventario;
import com.cabrera.inventario.models.Producto;

import java.util.List;

// Gestiona las operaciones y reglas de negocio de los movimientos.
public class MovimientoService {

    private final ProductoDAO productoDAO;
    private final MovimientoInventarioDAO movimientoDAO;

    public MovimientoService() {
        this.productoDAO = new ProductoDAOImpl();
        this.movimientoDAO = new MovimientoInventarioDAOImpl();
    }

    public MovimientoService(
            ProductoDAO productoDAO,
            MovimientoInventarioDAO movimientoDAO) {
        this.productoDAO = productoDAO;
        this.movimientoDAO = movimientoDAO;
    }

    // Obtiene los productos disponibles para registrar movimientos.
    public List<Producto> obtenerProductos() {
        return productoDAO.obtenerTodos();
    }

    // Obtiene los movimientos más recientes.
    public List<MovimientoInventario> obtenerMovimientosRecientes(int limite) {
        if (limite <= 0) {
            throw new IllegalArgumentException("El límite debe ser mayor que cero.");
        }

        return movimientoDAO.obtenerRecientes(limite);
    }

    // Obtiene todos los movimientos registrados.
    public List<MovimientoInventario> obtenerTodos() {
        return movimientoDAO.obtenerTodos();
    }

    // Valida y registra un movimiento de inventario.
    public boolean registrarMovimiento(MovimientoInventario movimiento) {
        if (movimiento == null
                || movimiento.getIdProducto() <= 0
                || movimiento.getIdUsuario() <= 0
                || movimiento.getCantidad() <= 0
                || (!"ENTRADA".equalsIgnoreCase(movimiento.getTipo())
                && !"SALIDA".equalsIgnoreCase(movimiento.getTipo()))) {
            return false;
        }

        return movimientoDAO.registrarMovimiento(movimiento);
    }
}
