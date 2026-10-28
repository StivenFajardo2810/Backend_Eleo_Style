package com.eleostyle.api.modules.catalogo.service;

import com.eleostyle.api.common.exception.BusinessRuleException;
import com.eleostyle.api.common.exception.ResourceNotFoundException;
import com.eleostyle.api.modules.catalogo.dto.CategoriaDTO;
import com.eleostyle.api.modules.catalogo.dto.CreateCategoriaRequest;
import com.eleostyle.api.modules.catalogo.dto.CreateTipoProductoRequest;
import com.eleostyle.api.modules.catalogo.dto.TipoProductoDTO;
import com.eleostyle.api.modules.catalogo.dto.UpdateCategoriaRequest;
import com.eleostyle.api.modules.catalogo.dto.UpdateTipoProductoRequest;
import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final TipoProductoRepository tipoProductoRepository;

    public CatalogoService(CategoriaRepository categoriaRepository,
                           TipoProductoRepository tipoProductoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.tipoProductoRepository = tipoProductoRepository;
    }

    // ─────────────────── CATEGORÍAS ───────────────────

    @Transactional(readOnly = true)
    public List<CategoriaDTO> listarCategorias(boolean soloActivas) {
        List<Categoria> categorias = soloActivas
                ? categoriaRepository.findByActivoTrue()
                : categoriaRepository.findAll();
        return categorias.stream()
                .map(c -> CategoriaDTO.fromEntity(c, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaDTO obtenerCategoriaPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", id));
        return CategoriaDTO.fromEntity(categoria, true);
    }

    @Transactional
    public CategoriaDTO crearCategoria(CreateCategoriaRequest request) {
        if (categoriaRepository.existsByNombreIgnoreCase(request.getNombre())) {
            throw new BusinessRuleException("Ya existe una categoría con el nombre: " + request.getNombre());
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(request.getNombre().trim());
        categoria.setDescripcion(request.getDescripcion());
        categoria.setActivo(true);
        return CategoriaDTO.fromEntity(categoriaRepository.save(categoria), false);
    }

    @Transactional
    public CategoriaDTO actualizarCategoria(Long id, UpdateCategoriaRequest request) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", id));

        if (!categoria.getNombre().equalsIgnoreCase(request.getNombre()) &&
                categoriaRepository.existsByNombreIgnoreCase(request.getNombre())) {
            throw new BusinessRuleException("Ya existe otra categoría con el nombre: " + request.getNombre());
        }

        categoria.setNombre(request.getNombre().trim());
        categoria.setDescripcion(request.getDescripcion());
        return CategoriaDTO.fromEntity(categoriaRepository.save(categoria), false);
    }

    /**
     * Borrado lógico: marca la categoría como inactiva en lugar de eliminarla físicamente.
     * Esto preserva la integridad de los pedidos históricos que la referenciaban.
     */
    @Transactional
    public void desactivarCategoria(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", id));
        categoria.setActivo(false);
        // También desactiva todos sus tipos de producto
        tipoProductoRepository.findByCategoriaId(id).forEach(tp -> tp.setActivo(false));
        categoriaRepository.save(categoria);
    }

    // ─────────────────── TIPOS DE PRODUCTO ───────────────────

    /**
     * Lista tipos de producto. Si se proporciona categoriaId, filtra por esa categoría.
     */
    @Transactional(readOnly = true)
    public List<TipoProductoDTO> listarTiposProducto(Long categoriaId, boolean soloActivos) {
        List<TipoProducto> tipos;
        if (categoriaId != null) {
            tipos = soloActivos
                    ? tipoProductoRepository.findByCategoriaIdAndActivoTrue(categoriaId)
                    : tipoProductoRepository.findByCategoriaId(categoriaId);
        } else {
            tipos = soloActivos
                    ? tipoProductoRepository.findByActivoTrue()
                    : tipoProductoRepository.findAll();
        }
        return tipos.stream().map(TipoProductoDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public TipoProductoDTO obtenerTipoProductoPorId(Long id) {
        TipoProducto tipo = tipoProductoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TipoProducto", "id", id));
        return TipoProductoDTO.fromEntity(tipo);
    }

    @Transactional
    public TipoProductoDTO crearTipoProducto(CreateTipoProductoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", request.getCategoriaId()));

        if (!Boolean.TRUE.equals(categoria.getActivo())) {
            throw new BusinessRuleException("No se puede agregar un tipo de producto a una categoría inactiva.");
        }

        if (tipoProductoRepository.existsByCategoriaIdAndNombreIgnoreCase(
                request.getCategoriaId(), request.getNombre())) {
            throw new BusinessRuleException("Ya existe un tipo de producto con el nombre '"
                    + request.getNombre() + "' en esa categoría.");
        }

        TipoProducto tipo = new TipoProducto();
        tipo.setCategoria(categoria);
        tipo.setNombre(request.getNombre().trim());
        tipo.setDescripcion(request.getDescripcion());
        tipo.setActivo(true);
        return TipoProductoDTO.fromEntity(tipoProductoRepository.save(tipo));
    }

    @Transactional
    public TipoProductoDTO actualizarTipoProducto(Long id, UpdateTipoProductoRequest request) {
        TipoProducto tipo = tipoProductoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TipoProducto", "id", id));

        if (!tipo.getNombre().equalsIgnoreCase(request.getNombre()) &&
                tipoProductoRepository.existsByCategoriaIdAndNombreIgnoreCase(
                        tipo.getCategoria().getId(), request.getNombre())) {
            throw new BusinessRuleException("Ya existe otro tipo de producto con el nombre '"
                    + request.getNombre() + "' en esa categoría.");
        }

        tipo.setNombre(request.getNombre().trim());
        tipo.setDescripcion(request.getDescripcion());
        return TipoProductoDTO.fromEntity(tipoProductoRepository.save(tipo));
    }

    /**
     * Borrado lógico: marca el tipo de producto como inactivo.
     */
    @Transactional
    public void desactivarTipoProducto(Long id) {
        TipoProducto tipo = tipoProductoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TipoProducto", "id", id));
        tipo.setActivo(false);
        tipoProductoRepository.save(tipo);
    }
}
