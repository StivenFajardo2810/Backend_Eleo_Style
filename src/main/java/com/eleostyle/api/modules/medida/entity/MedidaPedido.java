package com.eleostyle.api.modules.medida.entity;

import com.eleostyle.api.modules.pedido.entity.Pedido;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Entidad JPA que representa una medida específica tomada al cliente para un pedido.
 * Almacena medidas de manera flexible (ej: Busto, Cintura, Largo de falda, Tiro, Espalda).
 */
@Entity
@Table(name = "medidas_pedido")
public class MedidaPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(name = "nombre_medida", nullable = false, length = 100)
    private String nombreMedida;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal valor;

    @Column(length = 20)
    private String unidad = "cm";

    public MedidaPedido() {
    }

    public MedidaPedido(Long id, Pedido pedido, String nombreMedida, BigDecimal valor, String unidad) {
        this.id = id;
        this.pedido = pedido;
        this.nombreMedida = nombreMedida;
        this.valor = valor;
        this.unidad = unidad != null ? unidad : "cm";
    }

    @PrePersist
    protected void onCreate() {
        if (this.unidad == null || this.unidad.isBlank()) {
            this.unidad = "cm";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public String getNombreMedida() {
        return nombreMedida;
    }

    public void setNombreMedida(String nombreMedida) {
        this.nombreMedida = nombreMedida;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }
}
