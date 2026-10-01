package com.eleostyle.api.modules.medida.repository;

import com.eleostyle.api.modules.medida.entity.MedidaPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedidaPedidoRepository extends JpaRepository<MedidaPedido, Long> {

    List<MedidaPedido> findByPedidoId(Long pedidoId);

    java.util.Optional<MedidaPedido> findByIdAndPedidoId(Long id, Long pedidoId);

    void deleteByPedidoId(Long pedidoId);
}
