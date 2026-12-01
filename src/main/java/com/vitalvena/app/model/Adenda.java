package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "adenda")
public class Adenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cita_id", nullable = false)
    private Cita cita;

    @Column(name = "entidad_tipo", nullable = false, length = 30)
    private String entidadTipo;

    @Column(name = "entidad_id", nullable = false)
    private Long entidadId;

    @Column(nullable = false, length = 500)
    private String motivo;

    @Column(nullable = false, length = 2000)
    private String texto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    public Adenda() {}

    public Adenda(Cita cita, String entidadTipo, Long entidadId, String motivo, String texto,
                  Usuario autor, Instant creadoEn) {
        this.cita = cita;
        this.entidadTipo = entidadTipo;
        this.entidadId = entidadId;
        this.motivo = motivo;
        this.texto = texto;
        this.autor = autor;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public Cita getCita() { return cita; }
    public String getEntidadTipo() { return entidadTipo; }
    public Long getEntidadId() { return entidadId; }
    public String getMotivo() { return motivo; }
    public String getTexto() { return texto; }
    public Usuario getAutor() { return autor; }
    public Instant getCreadoEn() { return creadoEn; }
}
