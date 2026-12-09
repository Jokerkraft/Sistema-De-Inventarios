
package com.cabrera.inventario.controllers;

import com.cabrera.inventario.models.MovimientoInventario;
import com.cabrera.inventario.models.Producto;
import com.cabrera.inventario.services.DashboardService;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.util.List;
import java.util.Locale;

// Actualiza los indicadores y las graficas del inventario.
public class DashboardController {

    @FXML private Label lblTotalProductos;
    @FXML private Label lblUnidadesTotales;
    @FXML private Label lblValorInventario;
    @FXML private Label lblStockBajo;

    @FXML private PieChart graficaEstadoStock;
    @FXML private BarChart<String, Number> graficaMovimientos;

    private final DashboardService dashboardService = new DashboardService();

    @FXML
    public void initialize() {
        cargarIndicadores();
    }

    // Obtiene los datos y actualiza cada indicador visual.
    @FXML
    public void cargarIndicadores() {
        List<Producto> productos = dashboardService.obtenerProductos();
        List<MovimientoInventario> movimientos = dashboardService.obtenerMovimientos();

        int totalProductos = dashboardService.calcularTotalProductos(productos);
        int unidadesTotales = dashboardService.calcularUnidadesTotales(productos);
        double valorTotal = dashboardService.calcularValorInventario(productos);

        long agotados = dashboardService.contarProductosAgotados(productos);
        long stockBajo = dashboardService.contarProductosStockBajo(productos);
        long stockOptimo = dashboardService.contarProductosStockOptimo(productos);

        lblTotalProductos.setText(String.valueOf(totalProductos));
        lblUnidadesTotales.setText(String.valueOf(unidadesTotales));
        lblValorInventario.setText(String.format(Locale.US, "$%,.2f", valorTotal));
        lblStockBajo.setText(String.valueOf(agotados + stockBajo));

        // Grafica circular: estado de existencias.
        graficaEstadoStock.setData(FXCollections.observableArrayList(
                new PieChart.Data("Stock Optimo (" + stockOptimo + ")", stockOptimo),
                new PieChart.Data("Stock Bajo (" + stockBajo + ")", stockBajo),
                new PieChart.Data("Agotado (" + agotados + ")", agotados)
        ));

        // Grafica de barras: volumen de entradas y salidas.
        int totalEntradas = dashboardService.calcularTotalEntradas(movimientos);
        int totalSalidas = dashboardService.calcularTotalSalidas(movimientos);

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.getData().add(new XYChart.Data<>("Entradas", totalEntradas));
        serie.getData().add(new XYChart.Data<>("Salidas", totalSalidas));

        graficaMovimientos.getData().setAll(serie);
    }

    // Cierra la ventana del dashboard.
    @FXML
    void cerrarVentana(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
