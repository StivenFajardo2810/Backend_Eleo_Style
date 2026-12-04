package com.eleostyle.api.modules.pedido.service;

import com.eleostyle.api.common.mail.EmailService;
import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import com.eleostyle.api.modules.cliente.dto.ClienteDTO;
import com.eleostyle.api.modules.cliente.entity.Cliente;
import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import com.eleostyle.api.modules.medida.entity.MedidaPedido;
import com.eleostyle.api.modules.pedido.dto.CambiarEstadoRequest;
import com.eleostyle.api.modules.pedido.dto.ConsultaClienteDTO;
import com.eleostyle.api.modules.pedido.dto.MedidaRequest;
import com.eleostyle.api.modules.pedido.dto.PedidoDTO;
import com.eleostyle.api.modules.pedido.dto.PedidoRequest;
import com.eleostyle.api.modules.pedido.dto.PedidoSeguimientoDTO;
import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.HistorialEstado;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import com.eleostyle.api.modules.pedido.repository.HistorialEstadoRepository;
import com.eleostyle.api.modules.pedido.repository.PedidoRepository;
import com.eleostyle.api.modules.usuario.entity.Usuario;
import com.eleostyle.api.modules.usuario.repository.UsuarioRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final CategoriaRepository categoriaRepository;
    private final TipoProductoRepository tipoProductoRepository;
    private final HistorialEstadoRepository historialEstadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;

    public PedidoService(PedidoRepository pedidoRepository,
                         ClienteRepository clienteRepository,
                         CategoriaRepository categoriaRepository,
                         TipoProductoRepository tipoProductoRepository,
                         HistorialEstadoRepository historialEstadoRepository,
                         UsuarioRepository usuarioRepository,
                         EmailService emailService) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.categoriaRepository = categoriaRepository;
        this.tipoProductoRepository = tipoProductoRepository;
        this.historialEstadoRepository = historialEstadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.emailService = emailService;
    }

    @Transactional(readOnly = true)
    public List<PedidoDTO> listarTodos() {
        return pedidoRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<PedidoDTO> buscarPaginado(EstadoPedido estado, Long clienteId, Long categoriaId, String termino,
            Pageable pageable) {
        boolean sinFiltros = (estado == null && clienteId == null && categoriaId == null
                && (termino == null || termino.isBlank()));

        if (sinFiltros) {
            return pedidoRepository.findAll(pageable).map(this::mapToDTO);
        }

        Specification<Pedido> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (estado != null) {
                predicates.add(cb.equal(root.get("estado"), estado));
            }
            if (clienteId != null) {
                predicates.add(cb.equal(root.get("cliente").get("id"), clienteId));
            }
            if (categoriaId != null) {
                predicates.add(cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (termino != null && !termino.isBlank()) {
                String pattern = "%" + termino.trim().toLowerCase() + "%";
                Predicate porCodigo = cb.like(cb.lower(root.get("codigo")), pattern);
                Predicate porCliente = cb.like(cb.lower(root.get("cliente").get("nombre")), pattern);
                predicates.add(cb.or(porCodigo, porCliente));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return pedidoRepository.findAll(spec, pageable).map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public PedidoDTO obtenerPorId(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        return mapToDTO(pedido);
    }

    @Transactional(readOnly = true)
    public PedidoDTO obtenerPorCodigo(String codigo) {
        Pedido pedido = pedidoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Pedido no encontrado con código: " + codigo));
        return mapToDTO(pedido);
    }

    @Transactional
    public PedidoDTO crear(PedidoRequest request) {
        validarFechas(request.getFechaInicio(), request.getFechaEstimadaEntrega());

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente no encontrado"));

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoría no encontrada"));

        TipoProducto tipoProducto = tipoProductoRepository.findById(request.getTipoProductoId())
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de producto no encontrado"));

        String codigoGenerado = generarCodigo();

        EstadoPedido estadoInicial = request.getEstado() != null ? request.getEstado() : EstadoPedido.EN_PROCESO;

        Pedido pedido = new Pedido(
                null,
                codigoGenerado,
                cliente,
                categoria,
                tipoProducto,
                request.getFechaInicio(),
                request.getFechaEstimadaEntrega(),
                request.getPrecio(),
                request.getDescripcion(),
                estadoInicial,
                request.getNotas());

        if (request.getMedidas() != null) {
            for (MedidaRequest m : request.getMedidas()) {
                MedidaPedido medida = new MedidaPedido(null, pedido, m.getNombreMedida(), m.getValor(), m.getUnidad());
                pedido.addMedida(medida);
            }
        }

        Pedido guardado = pedidoRepository.save(pedido);

        // Registrar trazabilidad inicial
        HistorialEstado historial = new HistorialEstado(
                null,
                guardado,
                null,
                estadoInicial,
                "Creación inicial del pedido",
                null);
        historialEstadoRepository.save(historial);

        return mapToDTO(guardado);
    }

    @Transactional
    public PedidoDTO actualizar(Long id, PedidoRequest request) {
        validarFechas(request.getFechaInicio(), request.getFechaEstimadaEntrega());

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente no encontrado"));

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoría no encontrada"));

        TipoProducto tipoProducto = tipoProductoRepository.findById(request.getTipoProductoId())
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de producto no encontrado"));

        pedido.setCliente(cliente);
        pedido.setCategoria(categoria);
        pedido.setTipoProducto(tipoProducto);
        pedido.setFechaInicio(request.getFechaInicio());
        pedido.setFechaEstimadaEntrega(request.getFechaEstimadaEntrega());
        pedido.setPrecio(request.getPrecio());
        pedido.setDescripcion(request.getDescripcion());
        pedido.setNotas(request.getNotas());

        // Actualizar medidas
        pedido.getMedidas().clear();
        if (request.getMedidas() != null) {
            for (MedidaRequest m : request.getMedidas()) {
                MedidaPedido medida = new MedidaPedido(null, pedido, m.getNombreMedida(), m.getValor(), m.getUnidad());
                pedido.addMedida(medida);
            }
        }

        Pedido actualizado = pedidoRepository.save(pedido);
        return mapToDTO(actualizado);
    }

    @Transactional
    public List<PedidoDTO.MedidaDTO> actualizarMedidas(Long id, List<MedidaRequest> nuevasMedidas) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        pedido.getMedidas().clear();
        if (nuevasMedidas != null) {
            for (MedidaRequest m : nuevasMedidas) {
                MedidaPedido mp = new MedidaPedido(null, pedido, m.getNombreMedida(), m.getValor(), m.getUnidad());
                pedido.addMedida(mp);
            }
        }
        Pedido guardado = pedidoRepository.save(pedido);
        return guardado.getMedidas().stream()
                .map(m -> new PedidoDTO.MedidaDTO(m.getId(), m.getNombreMedida(), m.getValor(), m.getUnidad()))
                .collect(Collectors.toList());
    }

    @Transactional
    public PedidoDTO cambiarEstado(Long id, CambiarEstadoRequest request) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        EstadoPedido estadoAnterior = pedido.getEstado();
        EstadoPedido nuevoEstado = request.getNuevoEstado();

        if (estadoAnterior == nuevoEstado) {
            return mapToDTO(pedido);
        }

        pedido.setEstado(nuevoEstado);
        if (nuevoEstado == EstadoPedido.ENTREGADO && pedido.getFechaEntregaReal() == null) {
            pedido.setFechaEntregaReal(LocalDate.now());
        }

        Usuario usuario = null;
        if (request.getUsuarioEmail() != null) {
            usuario = usuarioRepository.findByEmail(request.getUsuarioEmail()).orElse(null);
        }

        HistorialEstado historial = new HistorialEstado(
                null,
                pedido,
                estadoAnterior,
                nuevoEstado,
                request.getMotivoONota() != null ? request.getMotivoONota() : "Cambio de estado",
                usuario);
        historialEstadoRepository.save(historial);

        Pedido guardado = pedidoRepository.save(pedido);

        // Notificación automática por correo electrónico al cliente
        if (guardado.getCliente() != null && guardado.getCliente().getEmail() != null) {
            String fechaEst = guardado.getFechaEstimadaEntrega() != null ? guardado.getFechaEstimadaEntrega().toString()
                    : "Por definir";
            emailService.enviarActualizacionPedidoAsync(
                    guardado.getCliente().getEmail(),
                    guardado.getCliente().getNombre(),
                    guardado.getCodigo(),
                    estadoAnterior.getDescripcion(),
                    nuevoEstado.getDescripcion(),
                    guardado.getDescripcion(),
                    fechaEst,
                    request.getMotivoONota());
        }

        return mapToDTO(guardado);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado");
        }
        pedidoRepository.deleteById(id);
    }

    private void validarFechas(LocalDate inicio, LocalDate fin) {
        if (inicio != null && fin != null && fin.isBefore(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha de entrega estimada no puede ser anterior a la fecha de inicio");
        }
    }

    private String generarCodigo() {
        Long maxId = pedidoRepository.findMaxId().orElse(0L);
        return String.format("PED-%04d", maxId + 1);
    }

    private PedidoDTO mapToDTO(Pedido p) {
        PedidoDTO dto = new PedidoDTO();
        dto.setId(p.getId());
        dto.setCodigo(p.getCodigo());

        if (p.getCliente() != null) {
            dto.setClienteId(p.getCliente().getId());
            dto.setClienteNombre(p.getCliente().getNombre());
            dto.setClienteTelefono(p.getCliente().getTelefono());
            dto.setClienteEmail(p.getCliente().getEmail());
        }

        if (p.getCategoria() != null) {
            dto.setCategoriaId(p.getCategoria().getId());
            dto.setCategoriaNombre(p.getCategoria().getNombre());
        }

        if (p.getTipoProducto() != null) {
            dto.setTipoProductoId(p.getTipoProducto().getId());
            dto.setTipoProductoNombre(p.getTipoProducto().getNombre());
        }

        dto.setFechaInicio(p.getFechaInicio());
        dto.setFechaEstimadaEntrega(p.getFechaEstimadaEntrega());
        dto.setFechaEntregaReal(p.getFechaEntregaReal());
        dto.setPrecio(p.getPrecio() != null ? p.getPrecio() : BigDecimal.ZERO);
        dto.setDescripcion(p.getDescripcion());
        dto.setEstado(p.getEstado());
        dto.setNotas(p.getNotas());
        dto.setFechaCreacion(p.getFechaCreacion());
        dto.setFechaActualizacion(p.getFechaActualizacion());

        if (p.getMedidas() != null) {
            dto.setMedidas(p.getMedidas().stream()
                    .map(m -> new PedidoDTO.MedidaDTO(m.getId(), m.getNombreMedida(), m.getValor(), m.getUnidad()))
                    .collect(Collectors.toList()));
        }

        if (p.getHistorialEstados() != null) {
            dto.setHistorialEstados(p.getHistorialEstados().stream()
                    .map(h -> new PedidoDTO.HistorialDTO(
                            h.getId(),
                            h.getEstadoAnterior(),
                            h.getEstadoNuevo(),
                            h.getMotivoONota(),
                            h.getCambiadoPorUsuario() != null ? h.getCambiadoPorUsuario().getNombre() : "Sistema",
                            h.getFechaCambio()))
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    @Transactional(readOnly = true)
    public ConsultaClienteDTO consultarPedidosPorContacto(String contacto) {
        if (contacto == null || contacto.trim().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Debe ingresar un número de celular, correo electrónico o código de pedido.");
        }

        String termino = contacto.trim();
        Cliente cliente = null;

        // 1. Probar si es código de pedido (ej: PED-0001)
        Optional<Pedido> pedidoOpt = pedidoRepository.findByCodigo(termino.toUpperCase());
        if (pedidoOpt.isEmpty() && termino.contains("-")) {
            pedidoOpt = pedidoRepository.findByCodigo(termino);
        }
        if (pedidoOpt.isPresent()) {
            cliente = pedidoOpt.get().getCliente();
        }

        // 2. Si no es código, buscar por email o teléfono
        if (cliente == null) {
            List<Cliente> clientes = clienteRepository.findByEmailOrTelefono(termino);
            if (!clientes.isEmpty()) {
                cliente = clientes.get(0);
            }
        }

        // 3. Búsqueda insensible a mayúsculas por email
        if (cliente == null && termino.contains("@")) {
            cliente = clienteRepository.findByEmail(termino.toLowerCase()).orElse(null);
        }

        // 4. Búsqueda por teléfono
        if (cliente == null) {
            cliente = clienteRepository.findByTelefono(termino).orElse(null);
        }

        // 5. Búsqueda parcial si incluye solo dígitos
        if (cliente == null) {
            String soloDigitos = termino.replaceAll("[^0-9]", "");
            if (!soloDigitos.isBlank()) {
                cliente = clienteRepository.findByTelefono(soloDigitos).orElse(null);
            }
        }

        if (cliente == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No encontramos ningún cliente registrado con el contacto o código: " + termino);
        }

        List<Pedido> pedidos = pedidoRepository.findByClienteId(cliente.getId());
        LocalDate hoy = LocalDate.now();
        List<PedidoSeguimientoDTO> pedidosSeguimiento = new ArrayList<>();
        int pendientes = 0;
        int proximos = 0;
        int listos = 0;
        int entregados = 0;

        for (Pedido p : pedidos) {
            PedidoSeguimientoDTO dto = mapToSeguimientoDTO(p, hoy);
            pedidosSeguimiento.add(dto);

            if (p.getEstado() == EstadoPedido.EN_PROCESO) {
                pendientes++;
                if (dto.isProximoATerminar()) {
                    proximos++;
                }
            } else if (p.getEstado() == EstadoPedido.LISTO_PARA_ENTREGAR) {
                listos++;
            } else if (p.getEstado() == EstadoPedido.ENTREGADO) {
                entregados++;
            }
        }

        // Ordenar pedidos: pendientes y próximos primero, luego listos para entregar,
        // luego entregados
        pedidosSeguimiento.sort((a, b) -> {
            int orderA = getEstadoOrder(a.getEstado());
            int orderB = getEstadoOrder(b.getEstado());
            if (orderA != orderB) {
                return Integer.compare(orderA, orderB);
            }
            if (a.getFechaEstimadaEntrega() != null && b.getFechaEstimadaEntrega() != null) {
                return a.getFechaEstimadaEntrega().compareTo(b.getFechaEstimadaEntrega());
            }
            return Long.compare(b.getId() != null ? b.getId() : 0, a.getId() != null ? a.getId() : 0);
        });

        ClienteDTO clienteDTO = new ClienteDTO(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getTelefono(),
                cliente.getEmail(),
                cliente.getDireccion(),
                cliente.getObservaciones(),
                cliente.getFechaCreacion(),
                pedidos.size());

        return new ConsultaClienteDTO(clienteDTO, pedidosSeguimiento, pendientes, proximos, listos, entregados);
    }

    private int getEstadoOrder(EstadoPedido estado) {
        if (estado == null)
            return 4;
        return switch (estado) {
            case EN_PROCESO -> 1;
            case LISTO_PARA_ENTREGAR -> 2;
            case ENTREGADO -> 3;
        };
    }

    private PedidoSeguimientoDTO mapToSeguimientoDTO(Pedido p, LocalDate hoy) {
        PedidoSeguimientoDTO dto = new PedidoSeguimientoDTO();
        dto.setId(p.getId());
        dto.setCodigo(p.getCodigo());

        if (p.getCategoria() != null) {
            dto.setCategoriaNombre(p.getCategoria().getNombre());
        }
        if (p.getTipoProducto() != null) {
            dto.setTipoProductoNombre(p.getTipoProducto().getNombre());
        }

        dto.setFechaInicio(p.getFechaInicio());
        dto.setFechaEstimadaEntrega(p.getFechaEstimadaEntrega());
        dto.setFechaEntregaReal(p.getFechaEntregaReal());
        dto.setPrecio(p.getPrecio() != null ? p.getPrecio() : BigDecimal.ZERO);
        dto.setDescripcion(p.getDescripcion());
        dto.setEstado(p.getEstado());
        dto.setNotas(p.getNotas());
        dto.setFechaCreacion(p.getFechaCreacion());
        dto.setFechaActualizacion(p.getFechaActualizacion());

        if (p.getFechaEstimadaEntrega() != null) {
            long dias = ChronoUnit.DAYS.between(hoy, p.getFechaEstimadaEntrega());
            dto.setDiasRestantes(dias);
            dto.setProximoATerminar(p.getEstado() == EstadoPedido.EN_PROCESO && dias <= 5);
            dto.setVencido(p.getEstado() == EstadoPedido.EN_PROCESO && dias < 0);
        } else {
            dto.setDiasRestantes(null);
            dto.setProximoATerminar(false);
            dto.setVencido(false);
        }

        if (p.getMedidas() != null) {
            dto.setMedidas(p.getMedidas().stream()
                    .map(m -> new PedidoDTO.MedidaDTO(m.getId(), m.getNombreMedida(), m.getValor(), m.getUnidad()))
                    .collect(Collectors.toList()));
        }

        if (p.getHistorialEstados() != null) {
            dto.setHistorialEstados(p.getHistorialEstados().stream()
                    .map(h -> new PedidoDTO.HistorialDTO(
                            h.getId(),
                            h.getEstadoAnterior(),
                            h.getEstadoNuevo(),
                            h.getMotivoONota(),
                            h.getCambiadoPorUsuario() != null ? h.getCambiadoPorUsuario().getNombre() : "Atelier",
                            h.getFechaCambio()))
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}
