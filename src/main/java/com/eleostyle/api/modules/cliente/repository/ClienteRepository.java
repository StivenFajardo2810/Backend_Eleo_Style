package com.eleostyle.api.modules.cliente.repository;

import com.eleostyle.api.modules.cliente.entity.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

       List<Cliente> findByNombreContainingIgnoreCase(String nombre);

       Optional<Cliente> findByEmail(String email);

       Optional<Cliente> findByTelefono(String telefono);

       boolean existsByEmail(String email);

       boolean existsByTelefono(String telefono);

       @Query("SELECT c FROM Cliente c WHERE " +
                     "LOWER(TRIM(c.email)) = LOWER(TRIM(:contacto)) " +
                     "OR REPLACE(REPLACE(TRIM(c.telefono), ' ', ''), '-', '') = REPLACE(REPLACE(TRIM(:contacto), ' ', ''), '-', '')")
       List<Cliente> findByEmailOrTelefono(@Param("contacto") String contacto);

       @Query("SELECT c FROM Cliente c WHERE " +
                     "(:termino IS NULL OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) " +
                     "OR LOWER(c.telefono) LIKE LOWER(CONCAT('%', :termino, '%')) " +
                     "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :termino, '%')))")
       Page<Cliente> buscarPorFiltro(@Param("termino") String termino, Pageable pageable);
}
