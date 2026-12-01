package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "triaje")
public class Triaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cita_id", nullable = false)
    private Cita cita;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal peso;

    @Column(nullable = false)
    private int sistolica;

    @Column(nullable = false)
    private int diastolica;

    @Column(length = 500)
    private String motivo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    public Triaje() {}

    public Triaje(Cita cita, BigDecimal peso, int sistolica, int diastolica,
                  String motivo, Usuario autor, Instant creadoEn) {
        this.cita = cita;
        this.peso = peso;
        this.sistolica = sistolica;
        this.diastolica = diastolica;
        this.motivo = motivo;
        this.autor = autor;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public Cita getCita() { return cita; }
    public BigDecimal getPeso() { return peso; }
    public int getSistolica() { return sistolica; }
    public int getDiastolica() { return diastolica; }
    public String getMotivo() { return motivo; }
    public Usuario getAutor() { return autor; }
    public Instant getCreadoEn() { return creadoEn; }
}
