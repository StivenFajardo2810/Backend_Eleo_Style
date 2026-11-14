package com.eleostyle.api.modules.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de autenticación exitosa con Token JWT")
public class AuthResponse {

    @Schema(description = "Token de acceso JWT")
    private String token;

    @Schema(description = "Token de acceso alternativo para compatibilidad")
    private String accessToken;

    @Schema(description = "Tipo de token", example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "ID del usuario", example = "1")
    private Long id;

    @Schema(description = "Nombre completo del usuario", example = "Administrador Eleo Style")
    private String nombre;

    @Schema(description = "Correo electrónico del usuario", example = "admin@eleostyle.com")
    private String email;

    @Schema(description = "Rol del usuario en el sistema", example = "ROLE_ADMIN")
    private String rol;

    public AuthResponse() {
    }

    public AuthResponse(String token, Long id, String nombre, String email, String rol) {
        this.token = token;
        this.accessToken = token;
        this.tokenType = "Bearer";
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
        this.accessToken = token;
    }

    public String getAccessToken() {
        return accessToken != null ? accessToken : token;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
        if (this.token == null) {
            this.token = accessToken;
        }
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}

