package com.eleostyle.api.modules.pedido.service;

import com.eleostyle.api.common.dto.PageResponse;
import com.eleostyle.api.common.exception.BusinessRuleException;
import com.eleostyle.api.common.exception.ResourceNotFoundException;
import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import com.eleostyle.api.modules.cliente.entity.Cliente;
import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import com.eleostyle.api.modules.medida.dto.CreateMedidaRequest;
import com.eleostyle.api.modules.medida.dto.MedidaDTO;
import com.eleostyle.api.modules.medida.entity.MedidaPedido;
import com.eleostyle.api.modules.medida.repository.MedidaPedidoRepository;
import com.eleostyle.api.modules.pedido.dto.*;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.HistorialEstado;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import com.eleostyle.api.modules.pedido.repository.HistorialEstadoRepository;
import com.eleostyle.api.modules.pedido.repository.PedidoRepository;
import com.eleostyle.api.modules.usuario.entity.Usuario;
import com.eleostyle.api.modules.usuario.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Servicio transaccional que gestiona el núcleo de negocio para pedidos, medidas y trazabilidad.
 */
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final CategoriaRepository categoriaRepository;
    private final TipoProductoRepository tipoProductoRepository;
    private final MedidaPedidoRepository medidaPedidoRepository;
    private final HistorialEstadoRepository historialEstadoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ClienteRepository clienteRepository,
                         CategoriaRepository categoriaRepository,
                         TipoProductoRepository tipoProductoRepository,
                         MedidaPedidoRepository medidaPedidoRepository,
                         HistorialEstadoRepository historialEstadoRepository,
                         UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.categoriaRepository = categoriaRepository;
        this.tipoProductoRepository = tipoProductoRepository;
        this.medidaPedidoRepository = medidaPedidoRepository;
        this.historialEstadoRepository = historialEstadoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // ─────────────────── CREACIÓN DE PEDIDOS ───────────────────

    @Transactional
    public PedidoDTO crear(CreatePedidoRequest request, String usuarioEmail) {
        // Validaciones temporales
        if (request.getFechaEstimadaEntrega().isBefore(request.getFechaInicio())) {
            throw new BusinessRuleException("La fecha estimada de entrega no puede ser anterior a la fecha de inicio.");
        }

        // Validación de Cliente
        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", request.getClienteId()));

        // Validación de Categoría
        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", request.getCategoriaId()));
        if (!Boolean.TRUE.equals(categoria.getActivo())) {
            throw new BusinessRuleException("No se puede asociar un pedido a una categoría inactiva.");
        }

        // Validación de Tipo de Producto
        TipoProducto tipoProducto = tipoProductoRepository.findById(request.getTipoProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("TipoProducto", "id", request.getTipoProductoId()));
        if (!Boolean.TRUE.equals(tipoProducto.getActivo())) {
            throw new BusinessRuleException("No se puede asociar un pedido a un tipo de producto inactivo.");
        }
        if (!tipoProducto.getCategoria().getId().equals(categoria.getId())) {
            throw new BusinessRuleException("El tipo de producto '" + tipoProducto.getNombre() +
                    "' no pertenece a la categoría seleccionada '" + categoria.getNombre() + "'.");
        }

        // Generar código único determinista
        String codigo = generarCodigoPedido();

        // Construcción de Pedido
        Pedido pedido = new Pedido();
        pedido.setCodigo(codigo);
        pedido.setCliente(cliente);
        pedido.setCategoria(categoria);
        pedido.setTipoProducto(tipoProducto);
        pedido.setFechaInicio(request.getFechaInicio());
        pedido.setFechaEstimadaEntrega(request.getFechaEstimadaEntrega());
        pedido.setPrecio(request.getPrecio());
        pedido.setDescripcion(request.getDescripcion().trim());
        pedido.setNotas(request.getNotas());
        pedido.setEstado(EstadoPedido.EN_PROCESO);

        // Medidas iniciales
        if (request.getMedidas() != null && !request.getMedidas().isEmpty()) {
            for (CreateMedidaRequest m : request.getMedidas()) {
                MedidaPedido medida = new MedidaPedido();
                medida.setPedido(pedido);
                medida.setNombreMedida(m.getNombreMedida().trim());
                medida.setValor(m.getValor());
                medida.setUnidad(m.getUnidad() != null && !m.getUnidad().isBlank() ? m.getUnidad() : "cm");
                pedido.getMedidas().add(medida);
            }
        }

        Pedido guardado = pedidoRepository.save(pedido);

        // Registro de auditoría inicial
        Usuario usuario = usuarioEmail != null ? usuarioRepository.findByEmail(usuarioEmail).orElse(null) : null;
        HistorialEstado historialInicial = new HistorialEstado(
                null,
                guardado,
                null,
                EstadoPedido.EN_PROCESO,
                "Creación inicial del pedido",
                usuario
        );
        historialEstadoRepository.save(historialInicial);
        guardado.getHistorialEstados().add(historialInicial);

        return PedidoDTO.fromEntity(guardado);
    }

    // ─────────────────── CONSULTA Y BÚSQUEDA ───────────────────

    @Transactional(readOnly = true)
    public PedidoDTO obtenerPorId(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", "id", id));
        return PedidoDTO.fromEntity(pedido);
    }

    @Transactional(readOnly = true)
    public PedidoDTO obtenerPorCodigo(String codigo) {
        Pedido pedido = pedidoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", "codigo", codigo));
        return PedidoDTO.fromEntity(pedido);
    }

    @Transactional(readOnly = true)
    public PageResponse<PedidoResumenDTO> buscarPaginado(
            EstadoPedido estado,
            Long clienteId,
            Long categoriaId,
            String termino,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        int validPage = Math.max(0, page);
        int validSize = size > 0 ? size : 10;
        String sortField = (sortBy != null && !sortBy.isBlank()) ? sortBy : "fechaCreacion";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(validPage, validSize, Sort.by(direction, sortField));
        String filtroTermino = (termino != null && !termino.trim().isEmpty()) ? termino.trim() : null;

        Page<Pedido> pedidosPage = pedidoRepository.buscarPorFiltros(
                estado, clienteId, categoriaId, filtroTermino, pageable
        );

        Page<PedidoResumenDTO> dtoPage = pedidosPage.map(PedidoResumenDTO::fromEntity);
        return PageResponse.fromPage(dtoPage);
    }

    // ─────────────────── ACTUALIZACIÓN ───────────────────

    @Transactional
    public PedidoDTO actualizar(Long id, UpdatePedidoRequest request) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", "id", id));

        if (pedido.getEstado() == EstadoPedido.ENTREGADO) {
            throw new BusinessRuleException("No se pueden modificar los datos generales de un pedido que ya ha sido entregado.");
        }

        if (request.getFechaEstimadaEntrega().isBefore(request.getFechaInicio())) {
            throw new BusinessRuleException("La fecha estimada de entrega no puede ser anterior a la fecha de inicio.");
        }

        // Validación de Categoría
        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", request.getCategoriaId()));
        if (!Boolean.TRUE.equals(categoria.getActivo()) && !categoria.getId().equals(pedido.getCategoria().getId())) {
            throw new BusinessRuleException("No se puede cambiar a una categoría inactiva.");
        }

        // Validación de Tipo de Producto
        TipoProducto tipoProducto = tipoProductoRepository.findById(request.getTipoProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("TipoProducto", "id", request.getTipoProductoId()));
        if (!Boolean.TRUE.equals(tipoProducto.getActivo()) && !tipoProducto.getId().equals(pedido.getTipoProducto().getId())) {
            throw new BusinessRuleException("No se puede cambiar a un tipo de producto inactivo.");
        }
        if (!tipoProducto.getCategoria().getId().equals(categoria.getId())) {
            throw new BusinessRuleException("El tipo de producto '" + tipoProducto.getNombre() +
                    "' no pertenece a la categoría '" + categoria.getNombre() + "'.");
        }

        pedido.setCategoria(categoria);
        pedido.setTipoProducto(tipoProducto);
        pedido.setFechaInicio(request.getFechaInicio());
        pedido.setFechaEstimadaEntrega(request.getFechaEstimadaEntrega());
        pedido.setPrecio(request.getPrecio());
        pedido.setDescripcion(request.getDescripcion().trim());
        pedido.setNotas(request.getNotas());

        return PedidoDTO.fromEntity(pedidoRepository.save(pedido));
    }

    // ─────────────────── TRANSICIÓN DE ESTADOS ───────────────────

    @Transactional
    public PedidoDTO cambiarEstado(Long id, CambiarEstadoPedidoRequest request, String usuarioEmail) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", "id", id));

        if (pedido.getEstado() == request.getNuevoEstado()) {
            throw new BusinessRuleException("El pedido ya se encuentra en el estado " + request.getNuevoEstado() + ".");
        }

        EstadoPedido estadoAnterior = pedido.getEstado();
        EstadoPedido nuevoEstado = request.getNuevoEstado();

        // Regla: si pasa a ENTREGADO, asigna fechaEntregaReal actual. Si sale de ENTREGADO, limpia fechaEntregaReal.
        if (nuevoEstado == EstadoPedido.ENTREGADO) {
            pedido.setFechaEntregaReal(LocalDate.now());
        } else if (estadoAnterior == EstadoPedido.ENTREGADO) {
            pedido.setFechaEntregaReal(null);
        }

        pedido.setEstado(nuevoEstado);

        // Registrar auditoría de estado
        Usuario usuario = usuarioEmail != null ? usuarioRepository.findByEmail(usuarioEmail).orElse(null) : null;
        HistorialEstado historial = new HistorialEstado(
                null,
                pedido,
                estadoAnterior,
                nuevoEstado,
                request.getMotivoONota(),
                usuario
        );
        historialEstadoRepository.save(historial);
        pedido.getHistorialEstados().add(0, historial);

        return PedidoDTO.fromEntity(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<HistorialEstadoDTO> obtenerHistorial(Long pedidoId) {
        if (!pedidoRepository.existsById(pedidoId)) {
            throw new ResourceNotFoundException("Pedido", "id", pedidoId);
        }
        return historialEstadoRepository.findByPedidoIdOrderByFechaCambioDesc(pedidoId)
                .stream()
                .map(HistorialEstadoDTO::fromEntity)
                .toList();
    }

    // ─────────────────── GESTIÓN DE MEDIDAS ───────────────────

    @Transactional
    public MedidaDTO agregarMedida(Long pedidoId, CreateMedidaRequest request) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", "id", pedidoId));

        if (pedido.getEstado() == EstadoPedido.ENTREGADO) {
            throw new BusinessRuleException("No se pueden agregar medidas a un pedido entregado.");
        }

        MedidaPedido medida = new MedidaPedido();
        medida.setPedido(pedido);
        medida.setNombreMedida(request.getNombreMedida().trim());
        medida.setValor(request.getValor());
        medida.setUnidad(request.getUnidad() != null && !request.getUnidad().isBlank() ? request.getUnidad() : "cm");

        MedidaPedido guardada = medidaPedidoRepository.save(medida);
        return MedidaDTO.fromEntity(guardada);
    }

    @Transactional
    public void eliminarMedida(Long pedidoId, Long medidaId) {
        if (!pedidoRepository.existsById(pedidoId)) {
            throw new ResourceNotFoundException("Pedido", "id", pedidoId);
        }

        MedidaPedido medida = medidaPedidoRepository.findByIdAndPedidoId(medidaId, pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("MedidaPedido", "id", medidaId));

        medidaPedidoRepository.delete(medida);
    }

    // ─────────────────── ELIMINACIÓN ───────────────────

    @Transactional
    public void eliminar(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", "id", id));
        pedidoRepository.delete(pedido);
    }

    // ─────────────────── GENERADOR DE CÓDIGO DETERMINISTA ───────────────────

    private String generarCodigoPedido() {
        int anio = LocalDate.now().getYear();
        long totalPedidos = pedidoRepository.count();
        long consecutivo = totalPedidos + 1;
        String codigo = String.format("PED-%d-%04d", anio, consecutivo);

        while (pedidoRepository.existsByCodigo(codigo)) {
            consecutivo++;
            codigo = String.format("PED-%d-%04d", anio, consecutivo);
        }

        return codigo;
    }
}
