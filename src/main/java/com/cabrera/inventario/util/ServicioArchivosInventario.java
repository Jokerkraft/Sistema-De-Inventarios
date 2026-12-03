package com.cabrera.inventario.util;

import com.cabrera.inventario.dao.MovimientoInventarioDAO;
import com.cabrera.inventario.dao.ProductoDAO;
import com.cabrera.inventario.models.MovimientoInventario;
import com.cabrera.inventario.models.Producto;
import com.cabrera.inventario.models.Usuario;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

// Importa y exporta el inventario en formatos CSV y JSON
public class ServicioArchivosInventario {
    // Define el orden de las columnas que se usa al leer y escribir CSV
    private static final List<String> ENCABEZADOS_CSV =
            List.of("codigo", "nombre", "descripcion", "precioCompra", "precioVenta", "stockActual");

    // Guarda los resultados de la importación
    public record ResultadoImportacion(int productosNuevos, int productosActualizados) {}

    // Exporta los productos según la extensión del archivo
    public void exportar(Path archivo, List<Producto> productos) throws IOException {
        // El formato se decide usando la extensión del nombre del archivo
        switch (obtenerExtension(archivo)) {
            case "csv" -> exportarCsv(archivo, productos);
            case "json" -> exportarJson(archivo, productos);
            default -> throw new IOException("El formato debe ser CSV o JSON.");
        }
    }

    // Importa el archivo y guarda los productos válidos
    public ResultadoImportacion importar(Path archivo, ProductoDAO productoDAO,
            MovimientoInventarioDAO movimientoDAO, Usuario usuario) throws IOException {
        // Se necesita un usuario válido para poder guardar los movimientos de stock
        if (usuario == null || usuario.getIdUsuario() <= 0) {
            throw new IOException("No hay un usuario válido para registrar la importación.");
        }

        // Lee el archivo con el método que corresponde a su formato
        List<Producto> productos;
        switch (obtenerExtension(archivo)) {
            case "csv" -> productos = leerCsv(archivo);
            case "json" -> productos = leerJson(archivo);
            default -> throw new IOException("El formato debe ser CSV o JSON.");
        }

        // Valida todo antes de hacer cambios en la base de datos
        validarProductos(productos);
        return guardarProductos(productos, archivo, productoDAO, movimientoDAO, usuario);
    }

    // Escribe los productos en un archivo CSV
    private void exportarCsv(Path archivo, List<Producto> productos) throws IOException {
        // Cada elemento de esta lista será una línea del archivo
        List<String> filas = new ArrayList<>();
        filas.add(String.join(",", ENCABEZADOS_CSV));

        for (Producto producto : productos) {
            // Convierte los datos a texto y separa sus columnas con comas
            filas.add(String.join(",",
                    escaparCsv(producto.getCodigo()),
                    escaparCsv(producto.getNombre()),
                    escaparCsv(producto.getDescripcion()),
                    Double.toString(producto.getPrecioCompra()),
                    Double.toString(producto.getPrecioVenta()),
                    Integer.toString(producto.getStockActual())));
        }

        // El BOM ayuda a Excel a reconocer correctamente los acentos del UTF-8
        String contenido = "\uFEFF" + String.join(System.lineSeparator(), filas);
        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
    }

    // Escribe los productos en un archivo JSON
    private void exportarJson(Path archivo, List<Producto> productos) throws IOException {
        // Un arreglo JSON contiene un objeto por cada producto
        JSONArray datos = new JSONArray();
        for (Producto producto : productos) {
            // Agrega cada dato del producto al objeto JSON
            JSONObject registro = new JSONObject();
            registro.put("codigo", producto.getCodigo());
            registro.put("nombre", producto.getNombre());
            registro.put("descripcion", producto.getDescripcion());
            registro.put("precioCompra", producto.getPrecioCompra());
            registro.put("precioVenta", producto.getPrecioVenta());
            registro.put("stockActual", producto.getStockActual());
            datos.put(registro);
        }
        // El número 2 agrega sangría para que el archivo sea más fácil de leer
        Files.writeString(archivo, datos.toString(2), StandardCharsets.UTF_8);
    }

    // Lee los productos de un archivo CSV
    private List<Producto> leerCsv(Path archivo) throws IOException {
        // Lee el contenido usando UTF-8 para conservar los caracteres especiales
        String contenido = Files.readString(archivo, StandardCharsets.UTF_8);
        // Quita el BOM si el archivo lo tiene, porque no forma parte del encabezado
        if (contenido.startsWith("\uFEFF")) {
            contenido = contenido.substring(1);
        }

        // Separa el contenido en filas y columnas
        List<List<String>> filas = analizarCsv(contenido);
        // Comprueba que las columnas estén en el orden esperado
        if (filas.isEmpty() || !filas.get(0).equals(ENCABEZADOS_CSV)) {
            throw new IOException("El CSV debe iniciar con: " + String.join(",", ENCABEZADOS_CSV));
        }

        // La primera fila son los encabezados, por eso se empieza desde la segunda
        List<Producto> productos = new ArrayList<>();
        for (int i = 1; i < filas.size(); i++) {
            List<String> fila = filas.get(i);
            // Ignora líneas vacías que pueda tener el archivo
            if (fila.size() == 1 && fila.get(0).isBlank()) {
                continue;
            }
            // Cada producto debe tener una columna para cada encabezado
            if (fila.size() != ENCABEZADOS_CSV.size()) {
                throw new IOException("La fila " + (i + 1) + " no tiene seis columnas.");
            }
            // Convierte los datos de la fila en un objeto Producto
            productos.add(crearProducto(fila, i + 1));
        }
        return productos;
    }

    // Separa las columnas del CSV y respeta las comillas
    private List<List<String>> analizarCsv(String contenido) throws IOException {
        List<List<String>> filas = new ArrayList<>();
        List<String> fila = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        // Indica si el lector está dentro de un campo entre comillas
        boolean entreComillas = false;

        for (int i = 0; i < contenido.length(); i++) {
            char caracter = contenido.charAt(i);
            if (caracter == '"') {
                // Dos comillas seguidas representan una comilla dentro del valor
                if (entreComillas && i + 1 < contenido.length() && contenido.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else {
                    // Una comilla abre o cierra un campo de texto
                    entreComillas = !entreComillas;
                }
            } else if (caracter == ',' && !entreComillas) {
                // Una coma fuera de comillas marca el final de una columna
                fila.add(campo.toString());
                campo.setLength(0);
            } else if ((caracter == '\n' || caracter == '\r') && !entreComillas) {
                // Acepta saltos de línea de Windows y de otros sistemas
                if (caracter == '\r' && i + 1 < contenido.length() && contenido.charAt(i + 1) == '\n') {
                    i++;
                }
                fila.add(campo.toString());
                filas.add(fila);
                fila = new ArrayList<>();
                campo.setLength(0);
            } else {
                // Agrega al campo cualquier carácter que no sea un separador
                campo.append(caracter);
            }
        }

        // Un campo que se abrió con comillas debe cerrarse antes de terminar el archivo
        if (entreComillas) {
            throw new IOException("El CSV contiene un campo con comillas sin cerrar.");
        }
        // Guarda la última fila, que puede no terminar con un salto de línea
        if (campo.length() > 0 || !fila.isEmpty()) {
            fila.add(campo.toString());
            filas.add(fila);
        }
        return filas;
    }

    // Lee los productos de un archivo JSON
    private List<Producto> leerJson(Path archivo) throws IOException {
        try {
            // Convierte el texto del archivo en una lista de objetos JSON
            JSONArray datos = new JSONArray(Files.readString(archivo, StandardCharsets.UTF_8));
            List<Producto> productos = new ArrayList<>();
            for (int i = 0; i < datos.length(); i++) {
                JSONObject registro = datos.getJSONObject(i);
                // Obtiene los datos en el mismo orden que usa crearProducto
                List<String> valores = List.of(
                        registro.getString("codigo"),
                        registro.getString("nombre"),
                        registro.optString("descripcion", ""),
                        registro.get("precioCompra").toString(),
                        registro.get("precioVenta").toString(),
                        registro.get("stockActual").toString());
                // Convierte los datos del objeto JSON en un producto
                productos.add(crearProducto(valores, i + 1));
            }
            return productos;
        } catch (RuntimeException e) {
            // Informa que el contenido JSON no tiene los campos esperados
            throw new IOException("El JSON no tiene el formato esperado para productos.", e);
        }
    }

    // Convierte los datos de una fila en un producto
    private Producto crearProducto(List<String> valores, int fila) throws IOException {
        try {
            // Los precios y el stock se convierten de texto a números
            return new Producto(
                    0,
                    valores.get(0).trim(),
                    valores.get(1).trim(),
                    valores.get(2).trim(),
                    Double.parseDouble(valores.get(3).trim()),
                    Double.parseDouble(valores.get(4).trim()),
                    Integer.parseInt(valores.get(5).trim()));
        } catch (NumberFormatException e) {
            // Agrega el número de fila para que sea más fácil encontrar el dato incorrecto
            throw new IOException("Precio o stock inválido en la fila/registro " + fila + ".", e);
        }
    }

    // Revisa que los productos tengan datos válidos
    private void validarProductos(List<Producto> productos) throws IOException {
        // El conjunto permite detectar códigos repetidos sin importar mayúsculas
        Set<String> codigos = new HashSet<>();

        for (int i = 0; i < productos.size(); i++) {
            Producto producto = productos.get(i);
            // Normaliza el código para comparar, por ejemplo, ABC con abc
            String codigo = producto.getCodigo().toLowerCase(Locale.ROOT);

            // El código y el nombre no pueden quedar vacíos
            if (producto.getCodigo().isBlank() || producto.getNombre().isBlank()) {
                throw new IOException("El código y el nombre son obligatorios (registro " + (i + 1) + ").");
            }
            // Los precios y el stock no pueden ser negativos ni tener valores inválidos
            if (!Double.isFinite(producto.getPrecioCompra()) || producto.getPrecioCompra() < 0
                    || !Double.isFinite(producto.getPrecioVenta()) || producto.getPrecioVenta() < 0
                    || producto.getStockActual() < 0) {
                throw new IOException("Precio o stock fuera de rango (registro " + (i + 1) + ").");
            }
            // Si el código ya estaba en el conjunto, el archivo tiene un duplicado
            if (!codigos.add(codigo)) {
                throw new IOException("El archivo repite el código " + producto.getCodigo() + ".");
            }
        }
    }

    // Guarda los productos y registra los cambios de existencias
    private ResultadoImportacion guardarProductos(List<Producto> productos, Path archivo,
            ProductoDAO productoDAO, MovimientoInventarioDAO movimientoDAO, Usuario usuario) throws IOException {
        int nuevos = 0;
        int actualizados = 0;

        for (Producto importado : productos) {
            Producto existente = productoDAO.obtenerPorCodigo(importado.getCodigo());
            boolean esNuevo = existente == null;
            // Se guarda el stock anterior para calcular después la diferencia
            int stockAnterior = esNuevo ? 0 : existente.getStockActual();
            int idProducto = esNuevo ? 0 : existente.getIdProducto();

            // Conserva el ID del producto existente y sus existencias actuales
            Producto producto = new Producto(idProducto, importado.getCodigo(), importado.getNombre(),
                    importado.getDescripcion(), importado.getPrecioCompra(), importado.getPrecioVenta(),
                    stockAnterior);
            // Crea el producto si no existe o actualiza sus datos si ya está registrado
            boolean guardado = esNuevo
                    ? productoDAO.crear(producto)
                    : productoDAO.actualizar(producto);
            if (!guardado) {
                throw new IOException("La importación se detuvo. Se procesaron "
                        + nuevos + " productos nuevos y " + actualizados + " actualizados.");
            }

            // Calcula cuánto debe aumentar o disminuir el stock para igualar el archivo
            int diferenciaStock = importado.getStockActual() - stockAnterior;
            if (diferenciaStock != 0
                    && !registrarAjuste(movimientoDAO, producto, diferenciaStock, archivo, usuario)) {
                // Revierte el cambio del producto si no se pudo registrar su movimiento
                if (esNuevo) {
                    productoDAO.eliminar(producto.getIdProducto());
                } else {
                    productoDAO.actualizar(existente);
                }
                throw new IOException("No se pudo registrar el ajuste de stock para "
                        + importado.getCodigo() + ". La importación se detuvo.");
            }

            // Cuenta si el producto fue creado o actualizado
            if (esNuevo) {
                nuevos++;
            } else {
                actualizados++;
            }
        }
        return new ResultadoImportacion(nuevos, actualizados);
    }

    // Registra el ajuste de existencias como entrada o salida
    private boolean registrarAjuste(MovimientoInventarioDAO movimientoDAO, Producto producto, int diferencia,
            Path archivo, Usuario usuario) {
        // Una diferencia positiva es entrada y una negativa es salida
        String tipo = diferencia > 0 ? "ENTRADA" : "SALIDA";
        // El movimiento conserva quién lo hizo y de qué archivo provino
        MovimientoInventario movimiento = new MovimientoInventario(
                0, tipo, producto.getIdProducto(), Math.abs(diferencia),
                "Ajuste por importación desde " + archivo.getFileName(),
                null, "IMPORTACION", usuario.getIdUsuario());
        return movimientoDAO.registrarMovimiento(movimiento);
    }

    // Agrega comillas a los campos CSV que las necesitan
    private String escaparCsv(String valor) {
        // Reemplaza valores nulos por texto vacío para evitar errores
        String seguro = valor == null ? "" : valor;
        // Agrega comillas si el texto contiene una coma, comillas o un salto de línea
        if (seguro.contains(",") || seguro.contains("\"") || seguro.contains("\n") || seguro.contains("\r")) {
            // Duplica las comillas internas, como establece el formato CSV
            return "\"" + seguro.replace("\"", "\"\"") + "\"";
        }
        return seguro;
    }

    // Obtiene la extensión del archivo en minúsculas
    private String obtenerExtension(Path archivo) {
        String nombre = archivo.getFileName().toString();
        int punto = nombre.lastIndexOf('.');
        // Si no hay punto, el archivo no tiene extensión
        if (punto < 0) {
            return "";
        }
        // Pasa la extensión a minúsculas para aceptar CSV, Csv o csv
        return nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
    }
}
