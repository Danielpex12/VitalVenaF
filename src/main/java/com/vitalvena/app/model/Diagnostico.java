package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "diagnostico")
public class Diagnostico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cita_id", nullable = false)
    private Cita cita;

    @Enumerated(EnumType.STRING)
    @Column(name = "ceap_c", nullable = false, length = 10)
    private CeapC ceapC;

    @Enumerated(EnumType.STRING)
    @Column(name = "ceap_e", nullable = false, length = 10)
    private CeapE ceapE;

    @Enumerated(EnumType.STRING)
    @Column(name = "ceap_a", nullable = false, length = 10)
    private CeapA ceapA;

    @Enumerated(EnumType.STRING)
    @Column(name = "ceap_p", nullable = false, length = 10)
    private CeapP ceapP;

    @Column(length = 1000)
    private String observaciones;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    public Diagnostico() {}

    public Diagnostico(Cita cita, CeapC ceapC, CeapE ceapE, CeapA ceapA, CeapP ceapP,
                       Usuario autor, Instant creadoEn) {
        this(cita, ceapC, ceapE, ceapA, ceapP, null, autor, creadoEn);
    }

    public Diagnostico(Cita cita, CeapC ceapC, CeapE ceapE, CeapA ceapA, CeapP ceapP,
                       String observaciones, Usuario autor, Instant creadoEn) {
        this.cita = cita;
        this.ceapC = ceapC;
        this.ceapE = ceapE;
        this.ceapA = ceapA;
        this.ceapP = ceapP;
        this.observaciones = observaciones;
        this.autor = autor;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public Cita getCita() { return cita; }
    public CeapC getCeapC() { return ceapC; }
    public CeapE getCeapE() { return ceapE; }
    public CeapA getCeapA() { return ceapA; }
    public CeapP getCeapP() { return ceapP; }
    public String getObservaciones() { return observaciones; }
    public Usuario getAutor() { return autor; }
    public Instant getCreadoEn() { return creadoEn; }

    public String getResumen() {
        return ceapC.getEtiqueta() + ", " + ceapE.getEtiqueta() + ", "
                + ceapA.getEtiqueta() + ", " + ceapP.getEtiqueta();
    }
}
