package com.eleostyle.api.modules.pedido.controller;

import com.eleostyle.api.common.dto.PageResponse;
import com.eleostyle.api.modules.medida.dto.CreateMedidaRequest;
import com.eleostyle.api.modules.medida.dto.MedidaDTO;
import com.eleostyle.api.modules.pedido.dto.*;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Núcleo del negocio: gestión integral de pedidos, medidas corporales y trazabilidad")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @Operation(summary = "Buscar pedidos de forma avanzada con filtros combinados y paginación")
    public ResponseEntity<PageResponse<PedidoResumenDTO>> buscar(
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String termino,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fechaCreacion") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        return ResponseEntity.ok(pedidoService.buscarPaginado(
                estado, clienteId, categoriaId, termino, page, size, sortBy, sortDir
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener el detalle completo de un pedido con medidas e historial")
    public ResponseEntity<PedidoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerPorId(id));
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Consultar pedido por su código único")
    public ResponseEntity<PedidoDTO> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(pedidoService.obtenerPorCodigo(codigo));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo pedido de confección con medidas iniciales opcionales")
    public ResponseEntity<PedidoDTO> crear(@Valid @RequestBody CreatePedidoRequest request,
                                           Authentication authentication) {
        String userEmail = authentication != null ? authentication.getName() : null;
        PedidoDTO nuevoPedido = pedidoService.crear(request, userEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPedido);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar información general de un pedido (mientras no esté entregado)")
    public ResponseEntity<PedidoDTO> actualizar(@PathVariable Long id,
                                                @Valid @RequestBody UpdatePedidoRequest request) {
        return ResponseEntity.ok(pedidoService.actualizar(id, request));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Transicionar estado del pedido (registrando autoría en auditoría)")
    public ResponseEntity<PedidoDTO> cambiarEstado(@PathVariable Long id,
                                                   @Valid @RequestBody CambiarEstadoPedidoRequest request,
                                                   Authentication authentication) {
        String userEmail = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(pedidoService.cambiarEstado(id, request, userEmail));
    }

    @GetMapping("/{id}/historial")
    @Operation(summary = "Consultar el historial cronológico de cambios de estado del pedido")
    public ResponseEntity<List<HistorialEstadoDTO>> obtenerHistorial(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerHistorial(id));
    }

    @PostMapping("/{id}/medidas")
    @Operation(summary = "Agregar una nueva medida corporal a un pedido")
    public ResponseEntity<MedidaDTO> agregarMedida(@PathVariable Long id,
                                                   @Valid @RequestBody CreateMedidaRequest request) {
        MedidaDTO nuevaMedida = pedidoService.agregarMedida(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaMedida);
    }

    @DeleteMapping("/{id}/medidas/{medidaId}")
    @Operation(summary = "Eliminar una medida específica de un pedido")
    public ResponseEntity<Void> eliminarMedida(@PathVariable Long id,
                                               @PathVariable Long medidaId) {
        pedidoService.eliminarMedida(id, medidaId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un pedido del sistema")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
