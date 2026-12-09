package com.cabrera.inventario.services;

import com.cabrera.inventario.dao.ProductoDAO;
import com.cabrera.inventario.dao.ProductoDAOImpl;
import com.cabrera.inventario.models.Producto;

import java.util.List;

// Gestiona las operaciones y reglas de negocio de los productos.
public class ProductoService {

    private final ProductoDAO productoDAO;

    public ProductoService() {
        this.productoDAO = new ProductoDAOImpl();
    }

    public ProductoService(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    // Obtiene todos los productos registrados.
    public List<Producto> obtenerTodos() {
        return productoDAO.obtenerTodos();
    }

    // Valida los datos y registra un producto nuevo.
    public boolean registrar(Producto producto) {
        if (producto == null
                || producto.getCodigo() == null
                || producto.getNombre() == null
                || producto.getCodigo().isBlank()
                || producto.getNombre().isBlank()
                || !Double.isFinite(producto.getPrecioCompra())
                || producto.getPrecioCompra() < 0) {
            return false;
        }

        for (Producto existente : productoDAO.obtenerTodos()) {
            if (existente.getCodigo().equalsIgnoreCase(producto.getCodigo())
                    || existente.getNombre().equalsIgnoreCase(producto.getNombre())) {
                return false;
            }
        }

        return productoDAO.crear(producto);
    }

    // Valida y actualiza los datos de un producto existente.
    public boolean actualizar(Producto producto) {
        if (producto == null
                || producto.getIdProducto() <= 0
                || producto.getNombre() == null
                || producto.getNombre().isBlank()
                || !Double.isFinite(producto.getPrecioVenta())
                || producto.getPrecioVenta() < 0) {
            return false;
        }

        return productoDAO.actualizar(producto);
    }
}