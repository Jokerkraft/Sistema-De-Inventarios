package com.cabrera.inventario.strategies;

import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// Obtiene una referencia de precio desde un servicio externo compatible con JSON
public class PrecioAPIStrategy implements PrecioStrategy{

    // Solicita el precio remoto y lo convierte a la moneda usada como sugerencia
    @Override
    public double calcularPrecio(String codigoProducto, double precioBase) {
        System.out.println("Consultando precio sugerido en la API externa...");

        try {

            // Usamos FakeStoreAPI (una API pública y gratuita que encontramos en internet) para simular la búsqueda de productos

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("https://fakestoreapi.com/products/1")) // Simulamos buscar el producto 1
                    .GET()
                    .build();

            // Enviamos la petición y obtenemos la respuesta
            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() == 200) {
                // Conveirte el objeto a formato JSON
                JSONObject json = new JSONObject(respuesta.body());
                double precioApi = json.getDouble("price");

                // Usa el precio de la API como referencia de ajuste porcentual sobre el precioBase ingresado
                double factorAjuste = 1.0 + ((precioApi % 25) / 100.0); // Un ejemplo entre +1% y +24%
                double precioSugerido = precioBase * factorAjuste;

                System.out.println("¡Precio sugerido calculado con referencia API!: $" + precioSugerido);
                return precioSugerido;
            }

        } catch (Exception e) {
            System.err.println("Error al conectar con la API: " + e.getMessage());
        }

        // Si la API falla o el producto no existe, retornamos el precio base como respaldo
        return precioBase;
    }
}
