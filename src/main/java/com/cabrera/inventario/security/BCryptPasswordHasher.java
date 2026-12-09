package com.cabrera.inventario.security;

import org.mindrot.jbcrypt.BCrypt;

// Implementación de PasswordHasher usando BCrypt
public class BCryptPasswordHasher implements PasswordHasher {

    // Hashea una contraseña usando BCrypt
    @Override
    public String hash(String contrasena) {
        return BCrypt.hashpw(
            contrasena,
            BCrypt.gensalt(12)
        );
    }

    // Verifica si una contraseña coincide con su hash usando BCrypt
    @Override
    public boolean verificar(String contrasena, String hash) {
        try {
            return BCrypt.checkpw(contrasena, hash);
        } catch (IllegalArgumentException excepcion) {
            return false;
        }
    }
}