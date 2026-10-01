package com.eleostyle.api.modules.usuario.dto;

import com.eleostyle.api.modules.usuario.entity.RolUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO para actualizar los datos de un usuario existente.
 */
@Schema(description = "Datos modificables del usuario")
public class UpdateUsuarioRequest {

    @NotBlank(message = "El nombre del usuario es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder los 100 caracteres")
    @Schema(example = "Administrador Eleo Style")
    private String nombre;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "Formato de correo electrónico inválido")
    @Size(max = 150, message = "El correo no puede exceder los 150 caracteres")
    @Schema(example = "admin@eleostyle.com")
    private String email;

    @NotNull(message = "El estado activo es obligatorio")
    @Schema(example = "true")
    private Boolean activo;

    public UpdateUsuarioRequest() {
    }

    public UpdateUsuarioRequest(String nombre, String email, Boolean activo) {
        this.nombre = nombre;
        this.email = email;
        this.activo = activo;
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

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
