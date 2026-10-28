package com.eleostyle.api.modules.inventario.repository;

import com.eleostyle.api.modules.inventario.entity.EstadoInventario;
import com.eleostyle.api.modules.inventario.entity.PrendaInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PrendaInventarioRepository extends JpaRepository<PrendaInventario, Long> {
    Optional<PrendaInventario> findByReferenciaIgnoreCase(String referencia);
    boolean existsByReferenciaIgnoreCase(String referencia);
    List<PrendaInventario> findByEstado(EstadoInventario estado);
    List<PrendaInventario> findByNombreContainingIgnoreCaseOrReferenciaContainingIgnoreCase(String nombre, String referencia);
}
