package com.eleostyle.api.modules.pedido.dto;

import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.HistorialEstado;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Registro de auditoría del cambio de estado de un pedido")
public class HistorialEstadoDTO {

    @Schema(description = "ID del registro de historial", example = "1")
    private Long id;

    @Schema(description = "Estado previo del pedido (null en la creación)", example = "EN_PROCESO")
    private EstadoPedido estadoAnterior;

    @Schema(description = "Nuevo estado asignado", example = "LISTO_PARA_ENTREGAR")
    private EstadoPedido estadoNuevo;

    @Schema(description = "Motivo, observación o nota del cambio", example = "Prenda confeccionada y planchada")
    private String motivoONota;

    @Schema(description = "Nombre o correo del usuario que realizó el cambio", example = "admin@eleostyle.com")
    private String cambiadoPorUsuario;

    @Schema(description = "Fecha y hora exacta del cambio")
    private LocalDateTime fechaCambio;

    public HistorialEstadoDTO() {
    }

    public HistorialEstadoDTO(Long id, EstadoPedido estadoAnterior, EstadoPedido estadoNuevo,
                              String motivoONota, String cambiadoPorUsuario, LocalDateTime fechaCambio) {
        this.id = id;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.motivoONota = motivoONota;
        this.cambiadoPorUsuario = cambiadoPorUsuario;
        this.fechaCambio = fechaCambio;
    }

    public static HistorialEstadoDTO fromEntity(HistorialEstado entity) {
        if (entity == null) {
            return null;
        }
        String usuarioNombre = entity.getCambiadoPorUsuario() != null
                ? entity.getCambiadoPorUsuario().getEmail()
                : "Sistema";

        return new HistorialEstadoDTO(
                entity.getId(),
                entity.getEstadoAnterior(),
                entity.getEstadoNuevo(),
                entity.getMotivoONota(),
                usuarioNombre,
                entity.getFechaCambio()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EstadoPedido getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(EstadoPedido estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public EstadoPedido getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(EstadoPedido estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public String getMotivoONota() {
        return motivoONota;
    }

    public void setMotivoONota(String motivoONota) {
        this.motivoONota = motivoONota;
    }

    public String getCambiadoPorUsuario() {
        return cambiadoPorUsuario;
    }

    public void setCambiadoPorUsuario(String cambiadoPorUsuario) {
        this.cambiadoPorUsuario = cambiadoPorUsuario;
    }

    public LocalDateTime getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(LocalDateTime fechaCambio) {
        this.fechaCambio = fechaCambio;
    }
}
