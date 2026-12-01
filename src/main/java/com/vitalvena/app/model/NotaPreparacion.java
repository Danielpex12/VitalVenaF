package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "nota_preparacion")
public class NotaPreparacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cita_id", nullable = false)
    private Cita cita;

    @Column(nullable = false, length = 1000)
    private String texto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    public NotaPreparacion() {}

    public NotaPreparacion(Cita cita, String texto, Usuario autor, Instant creadoEn) {
        this.cita = cita;
        this.texto = texto;
        this.autor = autor;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public Cita getCita() { return cita; }
    public String getTexto() { return texto; }
    public Usuario getAutor() { return autor; }
    public Instant getCreadoEn() { return creadoEn; }
}
