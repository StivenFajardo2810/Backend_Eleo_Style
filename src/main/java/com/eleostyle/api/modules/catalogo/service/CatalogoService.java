package com.eleostyle.api.modules.catalogo.service;

import com.eleostyle.api.modules.catalogo.dto.CategoriaDTO;
import com.eleostyle.api.modules.catalogo.dto.TipoProductoDTO;
import com.eleostyle.api.modules.catalogo.entity.Categoria;
import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import com.eleostyle.api.modules.catalogo.repository.CategoriaRepository;
import com.eleostyle.api.modules.catalogo.repository.TipoProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final TipoProductoRepository tipoProductoRepository;

    public CatalogoService(CategoriaRepository categoriaRepository, TipoProductoRepository tipoProductoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.tipoProductoRepository = tipoProductoRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDTO> listarCategoriasActivas() {
        return categoriaRepository.findByActivoTrue().stream()
                .map(this::mapCategoriaToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TipoProductoDTO> listarTiposProducto(Long categoriaId) {
        List<TipoProducto> tipos = (categoriaId != null)
                ? tipoProductoRepository.findByCategoriaIdAndActivoTrue(categoriaId)
                : tipoProductoRepository.findByActivoTrue();

        return tipos.stream()
                .map(this::mapTipoProductoToDTO)
                .collect(Collectors.toList());
    }

    private CategoriaDTO mapCategoriaToDTO(Categoria c) {
        CategoriaDTO dto = new CategoriaDTO(c.getId(), c.getNombre(), c.getDescripcion(), c.getActivo());
        if (c.getTiposProducto() != null) {
            dto.setTiposProducto(
                    c.getTiposProducto().stream()
                            .filter(t -> Boolean.TRUE.equals(t.getActivo()))
                            .map(this::mapTipoProductoToDTO)
                            .collect(Collectors.toList())
            );
        }
        return dto;
    }

    private TipoProductoDTO mapTipoProductoToDTO(TipoProducto t) {
        Long catId = t.getCategoria() != null ? t.getCategoria().getId() : null;
        String catNombre = t.getCategoria() != null ? t.getCategoria().getNombre() : null;
        return new TipoProductoDTO(t.getId(), catId, catNombre, t.getNombre(), t.getDescripcion(), t.getActivo());
    }
}

