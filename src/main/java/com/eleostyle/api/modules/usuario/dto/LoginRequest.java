package com.eleostyle.api.modules.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales para inicio de sesión")
public class LoginRequest {

    @Schema(description = "Correo electrónico del usuario", example = "admin@eleostyle.com")
    private String email;

    @Schema(description = "Nombre de usuario alternativo (opcional)", example = "admin@eleostyle.com")
    private String username;

    @NotBlank(message = "La contraseña es requerida")
    @Schema(description = "Contraseña del usuario", example = "Admin123*")
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        if (email != null && !email.isBlank()) {
            return email.trim();
        }
        if (username != null && !username.isBlank()) {
            return username.trim();
        }
        return null;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

