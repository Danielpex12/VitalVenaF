package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "servicio_precio")
public class ServicioPrecio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @Column(nullable = false)
    private BigDecimal precio;

    @Column(name = "vigente_desde", nullable = false)
    private Instant vigenteDesde;

    public ServicioPrecio() {}

    public ServicioPrecio(Servicio servicio, BigDecimal precio, Instant vigenteDesde) {
        this.servicio = servicio;
        this.precio = precio;
        this.vigenteDesde = vigenteDesde;
    }

    public Long getId() { return id; }
    public Servicio getServicio() { return servicio; }
    public BigDecimal getPrecio() { return precio; }
    public Instant getVigenteDesde() { return vigenteDesde; }
}
