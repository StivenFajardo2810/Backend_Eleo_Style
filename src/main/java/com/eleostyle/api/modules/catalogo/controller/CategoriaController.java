package com.eleostyle.api.modules.catalogo.controller;

import com.eleostyle.api.modules.catalogo.dto.CategoriaDTO;
import com.eleostyle.api.modules.catalogo.dto.CreateCategoriaRequest;
import com.eleostyle.api.modules.catalogo.dto.UpdateCategoriaRequest;
import com.eleostyle.api.modules.catalogo.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Gestión de categorías de prendas con borrado lógico")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class CategoriaController {

    private final CatalogoService catalogoService;

    public CategoriaController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    @Operation(summary = "Listar categorías (por defecto solo activas, o todas con soloActivas=false)")
    public ResponseEntity<List<CategoriaDTO>> listar(
            @RequestParam(defaultValue = "true") boolean soloActivas) {
        return ResponseEntity.ok(catalogoService.listarCategorias(soloActivas));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría por ID e incluir sus tipos de producto asociados")
    public ResponseEntity<CategoriaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(catalogoService.obtenerCategoriaPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear nueva categoría")
    public ResponseEntity<CategoriaDTO> crear(@Valid @RequestBody CreateCategoriaRequest request) {
        CategoriaDTO nueva = catalogoService.crearCategoria(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría")
    public ResponseEntity<CategoriaDTO> actualizar(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateCategoriaRequest request) {
        return ResponseEntity.ok(catalogoService.actualizarCategoria(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar categoría (borrado lógico, desactiva también sus tipos)")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        catalogoService.desactivarCategoria(id);
        return ResponseEntity.noContent().build();
    }
}
