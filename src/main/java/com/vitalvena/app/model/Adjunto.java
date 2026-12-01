package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "adjunto")
public class Adjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cita_id", nullable = false)
    private Cita cita;

    @Column(name = "nombre_original", nullable = false)
    private String nombreOriginal;

    @Column(name = "nombre_guardado", nullable = false)
    private String nombreGuardado;

    @Column(name = "content_type", nullable = false, length = 120)
    private String contentType;

    @Column(nullable = false)
    private long tamano;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    public Adjunto() {}

    public Adjunto(Cita cita, String nombreOriginal, String nombreGuardado, String contentType,
                   long tamano, Usuario autor, Instant creadoEn) {
        this.cita = cita;
        this.nombreOriginal = nombreOriginal;
        this.nombreGuardado = nombreGuardado;
        this.contentType = contentType;
        this.tamano = tamano;
        this.autor = autor;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public Cita getCita() { return cita; }
    public String getNombreOriginal() { return nombreOriginal; }
    public String getNombreGuardado() { return nombreGuardado; }
    public String getContentType() { return contentType; }
    public long getTamano() { return tamano; }
    public Usuario getAutor() { return autor; }
    public Instant getCreadoEn() { return creadoEn; }
}
