package com.eleostyle.api.modules.catalogo.controller;

import com.eleostyle.api.modules.catalogo.dto.CategoriaDTO;
import com.eleostyle.api.modules.catalogo.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Catálogo - Categorías", description = "Consulta de categorías de prendas y confección")
public class CategoriaController {

    private final CatalogoService catalogoService;

    public CategoriaController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    @Operation(summary = "Listar categorías activas", description = "Retorna la lista de categorías con sus tipos de producto asociados")
    public ResponseEntity<List<CategoriaDTO>> listarCategorias() {
        return ResponseEntity.ok(catalogoService.listarCategoriasActivas());
    }
}

