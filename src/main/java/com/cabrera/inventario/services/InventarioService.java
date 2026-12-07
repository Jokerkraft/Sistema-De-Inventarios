package com.cabrera.inventario.services;

import com.cabrera.inventario.dao.ProductoDAO;
import com.cabrera.inventario.models.Producto;
import com.cabrera.inventario.util.OrdenadorGenerico;

import java.util.Comparator;
import java.util.List;

// Administra las consultas y operaciones generales del inventario.
public class InventarioService {

    private final ProductoDAO productoDAO;

    private static final int UMBRAL_STOCK_BAJO = 5;

    public InventarioService(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    // Obtiene todos los productos ordenados por nombre.
    public List<Producto> obtenerProductosOrdenados() {
        return OrdenadorGenerico.ordenar(
                productoDAO.obtenerTodos(),
                Comparator.comparing(
                        Producto::getNombre,
                        String.CASE_INSENSITIVE_ORDER
                )
        );
    }

    // Cuenta los productos que tienen existencias bajas.
    public long contarProductosStockBajo(List<Producto> productos) {
        return productos.stream()
                .filter(producto ->
                        producto.getStockActual() <= UMBRAL_STOCK_BAJO)
                .count();
    }

    public int obtenerUmbralStockBajo() {
        return UMBRAL_STOCK_BAJO;
    }
}
