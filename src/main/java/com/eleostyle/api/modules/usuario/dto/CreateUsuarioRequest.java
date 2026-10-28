package com.eleostyle.api.modules.usuario.dto;

import com.eleostyle.api.modules.usuario.entity.RolUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para la creación de un nuevo usuario en el sistema.
 */
@Schema(description = "Datos requeridos para dar de alta a un usuario")
public class CreateUsuarioRequest {

    @NotBlank(message = "El nombre del usuario es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder los 100 caracteres")
    @Schema(example = "Administrador Eleo Style")
    private String nombre;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "Formato de correo electrónico inválido")
    @Size(max = 150, message = "El correo no puede exceder los 150 caracteres")
    @Schema(example = "admin@eleostyle.com")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    @Schema(example = "Admin123*")
    private String password;

    @Schema(description = "Rol del usuario. Solo existe ROLE_ADMIN.", example = "ROLE_ADMIN")
    private RolUsuario rol = RolUsuario.ROLE_ADMIN;

    public CreateUsuarioRequest() {
    }

    public CreateUsuarioRequest(String nombre, String email, String password, RolUsuario rol) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.rol = rol != null ? rol : RolUsuario.ROLE_ADMIN;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }
}
