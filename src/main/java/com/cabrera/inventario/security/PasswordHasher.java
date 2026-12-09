package com.cabrera.inventario.security;

// Interfaz para hashear y verificar contraseñas
public interface PasswordHasher {

    // Hashea una contraseña
    String hash(String contrasena);

    // Verifica si una contraseña coincide con su hash
    boolean verificar(String contrasena, String hash);

}
