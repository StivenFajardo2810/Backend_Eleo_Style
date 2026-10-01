package com.eleostyle.api.modules.cliente.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para actualizar la información de un cliente")
public class UpdateClienteRequest {

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(max = 120, message = "El nombre no puede exceder 120 caracteres")
    @Schema(example = "Laura Restrepo Gómez")
    private String nombre;

    @Size(max = 50, message = "El teléfono no puede exceder 50 caracteres")
    @Schema(example = "3109876543")
    private String telefono;

    @Email(message = "Formato de correo electrónico inválido")
    @Size(max = 150, message = "El correo no puede exceder 150 caracteres")
    @Schema(example = "laura.restrepo@example.com")
    private String email;

    @Size(max = 255, message = "La dirección no puede exceder 255 caracteres")
    @Schema(example = "Carrera 70 #32-10 Casa 4, Medellín")
    private String direccion;

    @Schema(example = "Actualizado: prefiere entregas los fines de semana")
    private String observaciones;

    public UpdateClienteRequest() {
    }

    public UpdateClienteRequest(String nombre, String telefono, String email, String direccion, String observaciones) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.observaciones = observaciones;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
