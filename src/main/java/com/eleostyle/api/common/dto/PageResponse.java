package com.eleostyle.api.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Respuesta paginada genérica compatible con el frontend")
public class PageResponse<T> {

    @Schema(description = "Lista de elementos de la página actual")
    private List<T> content = new ArrayList<>();

    // Propiedades en español (requeridas por el frontend de Eleo Style)
    @Schema(description = "Número de página actual (base 0)")
    private int pagina;

    @Schema(description = "Cantidad de elementos por página")
    private int tamano;

    @Schema(description = "Total general de elementos existentes")
    private long totalElementos;

    @Schema(description = "Total de páginas disponibles")
    private int totalPaginas;

    @Schema(description = "Indica si es la última página")
    private boolean esUltima;

    // Propiedades en inglés (para compatibilidad estándar Spring Data)
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;

    public PageResponse() {
    }

    public PageResponse(Page<T> pageResult) {
        this.content = pageResult.getContent();
        this.pagina = pageResult.getNumber();
        this.page = pageResult.getNumber();
        this.tamano = pageResult.getSize();
        this.size = pageResult.getSize();
        this.totalElementos = pageResult.getTotalElements();
        this.totalElements = pageResult.getTotalElements();
        this.totalPaginas = pageResult.getTotalPages();
        this.totalPages = pageResult.getTotalPages();
        this.esUltima = pageResult.isLast();
        this.last = pageResult.isLast();
    }

    public PageResponse(List<T> list) {
        this.content = list != null ? list : new ArrayList<>();
        this.pagina = 0;
        this.page = 0;
        this.tamano = this.content.size();
        this.size = this.content.size();
        this.totalElementos = this.content.size();
        this.totalElements = this.content.size();
        this.totalPaginas = this.content.isEmpty() ? 0 : 1;
        this.totalPages = this.content.isEmpty() ? 0 : 1;
        this.esUltima = true;
        this.last = true;
    }

    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public int getPagina() {
        return pagina;
    }

    public void setPagina(int pagina) {
        this.pagina = pagina;
        this.page = pagina;
    }

    public int getTamano() {
        return tamano;
    }

    public void setTamano(int tamano) {
        this.tamano = tamano;
        this.size = tamano;
    }

    public long getTotalElementos() {
        return totalElementos;
    }

    public void setTotalElementos(long totalElementos) {
        this.totalElementos = totalElementos;
        this.totalElements = totalElementos;
    }

    public int getTotalPaginas() {
        return totalPaginas;
    }

    public void setTotalPaginas(int totalPaginas) {
        this.totalPaginas = totalPaginas;
        this.totalPages = totalPaginas;
    }

    public boolean isEsUltima() {
        return esUltima;
    }

    public void setEsUltima(boolean esUltima) {
        this.esUltima = esUltima;
        this.last = esUltima;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isLast() {
        return last;
    }
}

