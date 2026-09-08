package com.eleostyle.api.modules.catalogo.repository;

import com.eleostyle.api.modules.catalogo.entity.TipoProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TipoProductoRepository extends JpaRepository<TipoProducto, Long> {

    List<TipoProducto> findByCategoriaId(Long categoriaId);

    List<TipoProducto> findByCategoriaIdAndActivoTrue(Long categoriaId);

    List<TipoProducto> findByActivoTrue();

    boolean existsByCategoriaIdAndNombreIgnoreCase(Long categoriaId, String nombre);
}
