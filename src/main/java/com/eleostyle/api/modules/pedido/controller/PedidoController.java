package com.eleostyle.api.modules.pedido.controller;

import com.eleostyle.api.common.dto.PageResponse;
import com.eleostyle.api.modules.pedido.dto.CambiarEstadoRequest;
import com.eleostyle.api.modules.pedido.dto.ConsultaClienteDTO;
import com.eleostyle.api.modules.pedido.dto.MedidaRequest;
import com.eleostyle.api.modules.pedido.dto.PedidoDTO;
import com.eleostyle.api.modules.pedido.dto.PedidoRequest;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Gestión integral de pedidos de confección y seguimiento de estados")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @Operation(summary = "Listar pedidos paginados con filtros")
    public ResponseEntity<PageResponse<PedidoDTO>> listar(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String termino,
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "fechaCreacion,desc") String sort) {

        String busqueda = query != null && !query.isBlank() ? query : termino;

        Sort sortObj = Sort.by(Sort.Direction.DESC, "id");
        if (sort != null && !sort.isBlank()) {
            try {
                if (sort.contains(",")) {
                    String[] parts = sort.split(",");
                    String prop = parts[0].trim();
                    Sort.Direction dir = parts.length > 1 && parts[1].trim().equalsIgnoreCase("asc")
                            ? Sort.Direction.ASC
                            : Sort.Direction.DESC;
                    sortObj = Sort.by(dir, prop);
                } else {
                    sortObj = Sort.by(Sort.Direction.DESC, sort.trim());
                }
            } catch (Exception e) {
                sortObj = Sort.by(Sort.Direction.DESC, "id");
            }
        }

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), sortObj);
        Page<PedidoDTO> resultado = pedidoService.buscarPaginado(estado, clienteId, categoriaId, busqueda, pageable);

        return ResponseEntity.ok(new PageResponse<>(resultado));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle completo de un pedido por ID")
    public ResponseEntity<PedidoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerPorId(id));
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Obtener detalle de un pedido por su código único")
    public ResponseEntity<PedidoDTO> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(pedidoService.obtenerPorCodigo(codigo));
    }

    @GetMapping("/consulta-publica")
    @Operation(summary = "Consultar perfil de cliente y todos sus pedidos mediante celular, correo o código")
    public ResponseEntity<ConsultaClienteDTO> consultarPorContacto(
            @RequestParam(required = false) String contacto,
            @RequestParam(required = false) String termino,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String telefono) {

        String valor = contacto;
        if (valor == null || valor.isBlank())
            valor = termino;
        if (valor == null || valor.isBlank())
            valor = email;
        if (valor == null || valor.isBlank())
            valor = telefono;

        return ResponseEntity.ok(pedidoService.consultarPedidosPorContacto(valor));
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo pedido con medidas")
    public ResponseEntity<PedidoDTO> crear(@Valid @RequestBody PedidoRequest request) {
        PedidoDTO nuevo = pedidoService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar información de un pedido existente")
    public ResponseEntity<PedidoDTO> actualizar(@PathVariable Long id, @Valid @RequestBody PedidoRequest request) {
        return ResponseEntity.ok(pedidoService.actualizar(id, request));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de un pedido y registrar trazabilidad")
    public ResponseEntity<PedidoDTO> cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest request) {
        return ResponseEntity.ok(pedidoService.cambiarEstado(id, request));
    }

    @PostMapping("/{id}/medidas")
    @Operation(summary = "Actualizar las medidas corporales de un pedido")
    public ResponseEntity<List<PedidoDTO.MedidaDTO>> actualizarMedidas(
            @PathVariable Long id,
            @RequestBody List<MedidaRequest> medidas) {
        return ResponseEntity.ok(pedidoService.actualizarMedidas(id, medidas));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un pedido")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
