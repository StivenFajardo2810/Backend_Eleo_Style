package com.eleostyle.api.modules.catalogo.controller;

import com.eleostyle.api.modules.catalogo.dto.TipoProductoDTO;
import com.eleostyle.api.modules.catalogo.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tipos-producto")
@Tag(name = "Catálogo - Tipos de Producto", description = "Consulta de tipos específicos de prendas por categoría")
public class TipoProductoController {

    private final CatalogoService catalogoService;

    public TipoProductoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    @Operation(summary = "Listar tipos de producto", description = "Retorna los tipos de producto activos, opcionalmente filtrados por id de categoría")
    public ResponseEntity<List<TipoProductoDTO>> listarTiposProducto(
            @RequestParam(required = false, name = "categoriaId") Long categoriaId) {
        return ResponseEntity.ok(catalogoService.listarTiposProducto(categoriaId));
    }
}

