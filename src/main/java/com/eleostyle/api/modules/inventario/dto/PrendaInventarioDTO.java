package com.eleostyle.api.modules.inventario.dto;

import com.eleostyle.api.modules.inventario.entity.EstadoInventario;
import com.eleostyle.api.modules.inventario.entity.PrendaInventario;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PrendaInventarioDTO(
        Long id, String referencia, String nombre, Long categoriaId, String categoriaNombre,
        Long tipoProductoId, String tipoProductoNombre, String talla, String color,
        Integer cantidad, BigDecimal precioVenta, EstadoInventario estado, String descripcion,
        LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {

    public static PrendaInventarioDTO fromEntity(PrendaInventario p) {
        return new PrendaInventarioDTO(p.getId(), p.getReferencia(), p.getNombre(),
                p.getCategoria() != null ? p.getCategoria().getId() : null,
                p.getCategoria() != null ? p.getCategoria().getNombre() : null,
                p.getTipoProducto() != null ? p.getTipoProducto().getId() : null,
                p.getTipoProducto() != null ? p.getTipoProducto().getNombre() : null,
                p.getTalla(), p.getColor(), p.getCantidad(), p.getPrecioVenta(), p.getEstado(),
                p.getDescripcion(), p.getFechaCreacion(), p.getFechaActualizacion());
    }
}
