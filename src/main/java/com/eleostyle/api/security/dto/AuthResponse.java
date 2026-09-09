package com.eleostyle.api.security.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para la respuesta exitosa de autenticación.
 */
@Schema(description = "Respuesta de autenticación con token JWT y datos básicos del usuario")
public class AuthResponse {

    @Schema(description = "Token de acceso JWT")
    private String token;

    @Schema(example = "Bearer", description = "Tipo de esquema de autorización")
    private String tipo = "Bearer";

    @Schema(example = "1", description = "Identificador del usuario")
    private Long id;

    @Schema(example = "Administrador Eleo Style", description = "Nombre completo del usuario")
    private String nombre;

    @Schema(example = "admin@eleostyle.com", description = "Correo electrónico del usuario")
    private String email;

    @Schema(example = "ROLE_ADMIN", description = "Rol asignado en el sistema")
    private String rol;

    public AuthResponse() {
    }

    public AuthResponse(String token, Long id, String nombre, String email, String rol) {
        this.token = token;
        this.tipo = "Bearer";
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
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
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
