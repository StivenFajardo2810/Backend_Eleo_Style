package com.eleostyle.api.modules.pedido.repository;

import com.eleostyle.api.modules.pedido.entity.EstadoPedido;
import com.eleostyle.api.modules.pedido.entity.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Pedido> findByClienteId(Long clienteId);

    Page<Pedido> findByClienteId(Long clienteId, Pageable pageable);

    List<Pedido> findByEstado(EstadoPedido estado);

    Page<Pedido> findByEstado(EstadoPedido estado, Pageable pageable);

    List<Pedido> findByFechaEstimadaEntregaBeforeAndEstadoNot(LocalDate fecha, EstadoPedido estado);

    List<Pedido> findByFechaEstimadaEntregaBetweenAndEstadoNot(LocalDate fechaInicio, LocalDate fechaFin, EstadoPedido estado);

    long countByEstado(EstadoPedido estado);

    @Query("SELECT MAX(p.id) FROM Pedido p")
    Optional<Long> findMaxId();

    @Query("SELECT p FROM Pedido p WHERE " +
           "(:estado IS NULL OR p.estado = :estado) AND " +
           "(:clienteId IS NULL OR p.cliente.id = :clienteId) AND " +
           "(:categoriaId IS NULL OR p.categoria.id = :categoriaId) AND " +
           "(:termino IS NULL OR LOWER(p.codigo) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           " OR LOWER(p.cliente.nombre) LIKE LOWER(CONCAT('%', :termino, '%')))")
    Page<Pedido> buscarPorFiltros(@Param("estado") EstadoPedido estado,
                                  @Param("clienteId") Long clienteId,
                                  @Param("categoriaId") Long categoriaId,
                                  @Param("termino") String termino,
                                  Pageable pageable);
}
