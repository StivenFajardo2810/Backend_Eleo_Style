package com.eleostyle.api.modules.catalogo.controller;

import com.eleostyle.api.modules.catalogo.dto.CreateTipoProductoRequest;
import com.eleostyle.api.modules.catalogo.dto.TipoProductoDTO;
import com.eleostyle.api.modules.catalogo.dto.UpdateTipoProductoRequest;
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
@RequestMapping("/api/tipos-producto")
@Tag(name = "Tipos de Producto", description = "Gestión de tipos de prendas ligados obligatoriamente a una categoría")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class TipoProductoController {

    private final CatalogoService catalogoService;

    public TipoProductoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    @Operation(summary = "Listar tipos de producto (opcionalmente filtrados por categoriaId y/o soloActivos)")
    public ResponseEntity<List<TipoProductoDTO>> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(defaultValue = "true") boolean soloActivos) {
        return ResponseEntity.ok(catalogoService.listarTiposProducto(categoriaId, soloActivos));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener tipo de producto por ID")
    public ResponseEntity<TipoProductoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(catalogoService.obtenerTipoProductoPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear tipo de producto (asociado a una categoría)")
    public ResponseEntity<TipoProductoDTO> crear(@Valid @RequestBody CreateTipoProductoRequest request) {
        TipoProductoDTO nuevo = catalogoService.crearTipoProducto(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar tipo de producto")
    public ResponseEntity<TipoProductoDTO> actualizar(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateTipoProductoRequest request) {
        return ResponseEntity.ok(catalogoService.actualizarTipoProducto(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar tipo de producto (borrado lógico)")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        catalogoService.desactivarTipoProducto(id);
        return ResponseEntity.noContent().build();
    }
}
