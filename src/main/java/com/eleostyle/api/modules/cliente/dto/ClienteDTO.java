package com.eleostyle.api.modules.cliente.dto;

import com.eleostyle.api.modules.cliente.entity.Cliente;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Datos detallados del cliente")
public class ClienteDTO {

    private Long id;
    private String nombre;
    private String telefono;
    private String email;
    private String direccion;
    private String observaciones;
    private LocalDateTime fechaCreacion;
    private Integer totalPedidos;

    public ClienteDTO() {
    }

    public ClienteDTO(Long id, String nombre, String telefono, String email, String direccion,
                      String observaciones, LocalDateTime fechaCreacion, Integer totalPedidos) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.observaciones = observaciones;
        this.fechaCreacion = fechaCreacion;
        this.totalPedidos = totalPedidos;
    }

    public static ClienteDTO fromEntity(Cliente cliente) {
        if (cliente == null) return null;
        int pedidosCount = cliente.getPedidos() != null ? cliente.getPedidos().size() : 0;
        return new ClienteDTO(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getTelefono(),
                cliente.getEmail(),
                cliente.getDireccion(),
                cliente.getObservaciones(),
                cliente.getFechaCreacion(),
                pedidosCount
        );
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

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Integer getTotalPedidos() {
        return totalPedidos;
    }

    public void setTotalPedidos(Integer totalPedidos) {
        this.totalPedidos = totalPedidos;
    }
}
