package com.eleostyle.api.modules.inventario.controller;

import com.eleostyle.api.modules.inventario.dto.*;
import com.eleostyle.api.modules.inventario.entity.EstadoInventario;
import com.eleostyle.api.modules.inventario.service.InventarioService;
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
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Gestión independiente de prendas disponibles en el negocio")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class InventarioController {
    private final InventarioService service;

    public InventarioController(InventarioService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar prendas del inventario")
    public ResponseEntity<List<PrendaInventarioDTO>> listar(
            @RequestParam(required = false) EstadoInventario estado,
            @RequestParam(required = false) String termino) {
        return ResponseEntity.ok(service.listar(estado, termino));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrendaInventarioDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @GetMapping("/referencia/{referencia}")
    public ResponseEntity<PrendaInventarioDTO> obtenerPorReferencia(@PathVariable String referencia) {
        return ResponseEntity.ok(service.obtenerPorReferencia(referencia));
    }

    @PostMapping
    public ResponseEntity<PrendaInventarioDTO> crear(@Valid @RequestBody CreatePrendaInventarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PrendaInventarioDTO> actualizar(
            @PathVariable Long id, @Valid @RequestBody UpdatePrendaInventarioRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<PrendaInventarioDTO> actualizarStock(
            @PathVariable Long id, @Valid @RequestBody ActualizarStockRequest request) {
        return ResponseEntity.ok(service.actualizarStock(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        service.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
