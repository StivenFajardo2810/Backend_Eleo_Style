package com.eleostyle.api.modules.pedido.repository;

import com.eleostyle.api.modules.pedido.entity.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {

    List<HistorialEstado> findByPedidoIdOrderByFechaCambioDesc(Long pedidoId);
}
