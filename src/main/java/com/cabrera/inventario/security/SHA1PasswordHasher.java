package com.cabrera.inventario.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// Implementacion de PasswordHasher usando SHA-1
public class SHA1PasswordHasher implements PasswordHasher {

    // Hashea una contraseña usando SHA-1
    @Override
    public String hash(String contrasena) {
        try {
            // Inicializa el algoritmo SHA-1
            MessageDigest digest = MessageDigest.getInstance("SHA-1");

            // Hashea la contraseña
            byte[] resultado = digest.digest(
                contrasena.getBytes(StandardCharsets.UTF_8)
            );

            // Convierte el resultado a una cadena hexadecimal
            StringBuilder hexadecimal = new StringBuilder();

            // Convierte cada byte a su representacion hexadecimal
            for (byte b : resultado) {
                hexadecimal.append(String.format("%02x", b & 0xff));
            }

            // Retorna la cadena hexadecimal
            return hexadecimal.toString();

        } catch (NoSuchAlgorithmException excepcion) {
            throw new IllegalStateException(
                "No se pudo inicializar SHA-1",
                excepcion
            );
        }
    }

    // Verifica si una contraseña coincide con su hash usando SHA-1
    @Override
    public boolean verificar(String contrasena, String hash) {
        // Verifica si el hash es nulo
        if (hash == null) {
            return false;
        }

        // Verifica si la contraseña coincide con su hash usando SHA-1
        return MessageDigest.isEqual(
            hash(contrasena).getBytes(StandardCharsets.UTF_8),
            hash.getBytes(StandardCharsets.UTF_8)
        );
    }

}
