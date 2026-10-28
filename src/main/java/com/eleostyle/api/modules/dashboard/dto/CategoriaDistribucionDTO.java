package com.eleostyle.api.modules.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Distribución y conteo de pedidos agrupados por categoría")
public class CategoriaDistribucionDTO {

    @Schema(description = "ID de la categoría", example = "1")
    private Long categoriaId;

    @Schema(description = "Nombre de la categoría", example = "Vestidos")
    private String categoriaNombre;

    @Schema(description = "Total de pedidos registrados en esta categoría", example = "15")
    private long totalPedidos;

    public CategoriaDistribucionDTO() {
    }

    public CategoriaDistribucionDTO(Long categoriaId, String categoriaNombre, long totalPedidos) {
        this.categoriaId = categoriaId;
        this.categoriaNombre = categoriaNombre;
        this.totalPedidos = totalPedidos;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }

    public long getTotalPedidos() {
        return totalPedidos;
    }

    public void setTotalPedidos(long totalPedidos) {
        this.totalPedidos = totalPedidos;
    }
}
