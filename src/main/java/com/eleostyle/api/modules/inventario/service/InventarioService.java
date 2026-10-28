package com.eleostyle.api.modules.inventario.service;

import com.eleostyle.api.common.exception.BusinessRuleException;
import com.eleostyle.api.common.exception.ResourceNotFoundException;
import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import com.eleostyle.api.modules.inventario.dto.*;
import com.eleostyle.api.modules.inventario.entity.EstadoInventario;
import com.eleostyle.api.modules.inventario.entity.PrendaInventario;
import com.eleostyle.api.modules.inventario.repository.PrendaInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventarioService {
    private final PrendaInventarioRepository repository;
    private final CategoriaRepository categoriaRepository;
    private final TipoProductoRepository tipoProductoRepository;

    public InventarioService(PrendaInventarioRepository repository,
                             CategoriaRepository categoriaRepository,
                             TipoProductoRepository tipoProductoRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
        this.tipoProductoRepository = tipoProductoRepository;
    }

    @Transactional(readOnly = true)
    public List<PrendaInventarioDTO> listar(EstadoInventario estado, String termino) {
        List<PrendaInventario> prendas;
        if (termino != null && !termino.isBlank()) {
            prendas = repository.findByNombreContainingIgnoreCaseOrReferenciaContainingIgnoreCase(
                    termino.trim(), termino.trim());
        } else if (estado != null) {
            prendas = repository.findByEstado(estado);
        } else {
            prendas = repository.findAll();
        }
        if (estado != null && termino != null && !termino.isBlank()) {
            prendas = prendas.stream().filter(p -> p.getEstado() == estado).toList();
        }
        return prendas.stream().map(PrendaInventarioDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public PrendaInventarioDTO obtener(Long id) {
        return PrendaInventarioDTO.fromEntity(buscar(id));
    }

    @Transactional(readOnly = true)
    public PrendaInventarioDTO obtenerPorReferencia(String referencia) {
        PrendaInventario prenda = repository.findByReferenciaIgnoreCase(referencia)
                .orElseThrow(() -> new ResourceNotFoundException("Prenda de inventario", "referencia", referencia));
        return PrendaInventarioDTO.fromEntity(prenda);
    }

    @Transactional
    public PrendaInventarioDTO crear(CreatePrendaInventarioRequest request) {
        validarReferencia(request.getReferencia(), null);
        PrendaInventario prenda = new PrendaInventario();
        asignarDatos(prenda, request);
        prenda.setEstado(EstadoInventario.DISPONIBLE);
        return PrendaInventarioDTO.fromEntity(repository.save(prenda));
    }

    @Transactional
    public PrendaInventarioDTO actualizar(Long id, UpdatePrendaInventarioRequest request) {
        PrendaInventario prenda = buscar(id);
        validarReferencia(request.getReferencia(), id);
        asignarDatos(prenda, request);
        return PrendaInventarioDTO.fromEntity(repository.save(prenda));
    }

    @Transactional
    public PrendaInventarioDTO actualizarStock(Long id, ActualizarStockRequest request) {
        PrendaInventario prenda = buscar(id);
        if (prenda.getEstado() == EstadoInventario.VENDIDA) {
            throw new BusinessRuleException("No se puede modificar el stock de una prenda vendida.");
        }
        prenda.setCantidad(request.getCantidad());
        if (prenda.getEstado() == EstadoInventario.INACTIVA && request.getCantidad() > 0) {
            prenda.setEstado(EstadoInventario.DISPONIBLE);
        }
        return PrendaInventarioDTO.fromEntity(repository.save(prenda));
    }

    @Transactional
    public void desactivar(Long id) {
        PrendaInventario prenda = buscar(id);
        prenda.setEstado(EstadoInventario.INACTIVA);
        repository.save(prenda);
    }

    private PrendaInventario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prenda de inventario", "id", id));
    }

    private void validarReferencia(String referencia, Long id) {
        boolean existe = repository.findByReferenciaIgnoreCase(referencia)
                .filter(p -> id == null || !p.getId().equals(id)).isPresent();
        if (existe) throw new BusinessRuleException("Ya existe una prenda con la referencia '" + referencia + "'.");
    }

    private void asignarDatos(PrendaInventario prenda, CreatePrendaInventarioRequest request) {
        Categoria categoria = null;
        if (request.getCategoriaId() != null) {
            categoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", request.getCategoriaId()));
            if (!Boolean.TRUE.equals(categoria.getActivo())) {
                throw new BusinessRuleException("No se puede asociar una prenda a una categoría inactiva.");
            }
        }
        TipoProducto tipo = null;
        if (request.getTipoProductoId() != null) {
            tipo = tipoProductoRepository.findById(request.getTipoProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException("TipoProducto", "id", request.getTipoProductoId()));
            if (!Boolean.TRUE.equals(tipo.getActivo())) {
                throw new BusinessRuleException("No se puede asociar una prenda a un tipo de producto inactivo.");
            }
            if (categoria != null && !tipo.getCategoria().getId().equals(categoria.getId())) {
                throw new BusinessRuleException("El tipo de producto no pertenece a la categoría seleccionada.");
            }
        }
        prenda.setReferencia(request.getReferencia().trim());
        prenda.setNombre(request.getNombre().trim());
        prenda.setCategoria(categoria);
        prenda.setTipoProducto(tipo);
        prenda.setTalla(limpiar(request.getTalla()));
        prenda.setColor(limpiar(request.getColor()));
        prenda.setCantidad(request.getCantidad());
        prenda.setPrecioVenta(request.getPrecioVenta());
        prenda.setDescripcion(limpiar(request.getDescripcion()));
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
