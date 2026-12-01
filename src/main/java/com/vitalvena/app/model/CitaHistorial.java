package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "cita_historial")
public class CitaHistorial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cita_id", nullable = false)
    private Cita cita;

    @Column(name = "fecha_anterior", nullable = false)
    private LocalDate fechaAnterior;

    @Column(name = "hora_anterior", nullable = false)
    private LocalTime horaAnterior;

    @Column(name = "fecha_nueva", nullable = false)
    private LocalDate fechaNueva;

    @Column(name = "hora_nueva", nullable = false)
    private LocalTime horaNueva;

    @Column(nullable = false, length = 500)
    private String motivo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    public CitaHistorial() {}

    public CitaHistorial(Cita cita, LocalDate fechaAnterior, LocalTime horaAnterior,
                         LocalDate fechaNueva, LocalTime horaNueva, String motivo,
                         Usuario autor, Instant creadoEn) {
        this.cita = cita;
        this.fechaAnterior = fechaAnterior;
        this.horaAnterior = horaAnterior;
        this.fechaNueva = fechaNueva;
        this.horaNueva = horaNueva;
        this.motivo = motivo;
        this.autor = autor;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public Cita getCita() { return cita; }
    public LocalDate getFechaAnterior() { return fechaAnterior; }
    public LocalTime getHoraAnterior() { return horaAnterior; }
    public LocalDate getFechaNueva() { return fechaNueva; }
    public LocalTime getHoraNueva() { return horaNueva; }
    public String getMotivo() { return motivo; }
    public Usuario getAutor() { return autor; }
    public Instant getCreadoEn() { return creadoEn; }
}
