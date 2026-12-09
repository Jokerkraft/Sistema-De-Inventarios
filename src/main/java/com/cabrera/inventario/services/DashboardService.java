
package com.cabrera.inventario.services;

import com.cabrera.inventario.models.MovimientoInventario;
import com.cabrera.inventario.models.Producto;

import java.util.List;

// Gestiona los datos y calculos del dashboard.
public class DashboardService {

    private final ProductoService productoService;
    private final MovimientoService movimientoService;

    private static final int UMBRAL_STOCK_BAJO = 5;

    public DashboardService() {
        this.productoService = new ProductoService();
        this.movimientoService = new MovimientoService();
    }

    public DashboardService(
            ProductoService productoService,
            MovimientoService movimientoService) {
        this.productoService = productoService;
        this.movimientoService = movimientoService;
    }

    // Obtiene todos los productos registrados.
    public List<Producto> obtenerProductos() {
        return productoService.obtenerTodos();
    }

    // Obtiene todos los movimientos registrados.
    public List<MovimientoInventario> obtenerMovimientos() {
        return movimientoService.obtenerTodos();
    }

    // Calcula el numero total de productos.
    public int calcularTotalProductos(List<Producto> productos) {
        return productos.size();
    }

    // Calcula las unidades existentes en el inventario.
    public int calcularUnidadesTotales(List<Producto> productos) {
        return productos.stream()
                .mapToInt(Producto::getStockActual)
                .sum();
    }

    // Calcula el valor total del inventario.
    public double calcularValorInventario(List<Producto> productos) {
        return productos.stream()
                .mapToDouble(producto ->
                        producto.getPrecioVenta() * producto.getStockActual())
                .sum();
    }

    // Cuenta los productos agotados.
    public long contarProductosAgotados(List<Producto> productos) {
        return productos.stream()
                .filter(producto -> producto.getStockActual() == 0)
                .count();
    }

    // Cuenta los productos con existencias bajas.
    public long contarProductosStockBajo(List<Producto> productos) {
        return productos.stream()
                .filter(producto ->
                        producto.getStockActual() > 0
                                && producto.getStockActual() <= UMBRAL_STOCK_BAJO)
                .count();
    }

    // Cuenta los productos con existencias optimas.
    public long contarProductosStockOptimo(List<Producto> productos) {
        return productos.stream()
                .filter(producto ->
                        producto.getStockActual() > UMBRAL_STOCK_BAJO)
                .count();
    }

    // Calcula la cantidad total de entradas.
    public int calcularTotalEntradas(List<MovimientoInventario> movimientos) {
        return movimientos.stream()
                .filter(movimiento ->
                        "ENTRADA".equalsIgnoreCase(movimiento.getTipo()))
                .mapToInt(MovimientoInventario::getCantidad)
                .sum();
    }

    // Calcula la cantidad total de salidas.
    public int calcularTotalSalidas(List<MovimientoInventario> movimientos) {
        return movimientos.stream()
                .filter(movimiento ->
                        "SALIDA".equalsIgnoreCase(movimiento.getTipo()))
                .mapToInt(MovimientoInventario::getCantidad)
                .sum();
    }
}
