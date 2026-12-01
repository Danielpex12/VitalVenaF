package com.vitalvena.app.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "sesion_tratamiento", uniqueConstraints = @UniqueConstraint(
        name = "uk_sesion_numero", columnNames = {"paciente_id", "servicio_id", "numero_sesion"}))
@Check(name = "ck_sesion_numero", constraints = "numero_sesion > 0")
public class SesionTratamiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cita_id", nullable = false)
    private Cita cita;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @Column(name = "precio_registrado", nullable = false)
    private BigDecimal precioRegistrado;

    @Column(nullable = false)
    private String zona;

    @Column(length = 1000)
    private String observaciones;

    @Column(name = "numero_sesion", nullable = false)
    private int numeroSesion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    public SesionTratamiento() {}

    public SesionTratamiento(Cita cita, Paciente paciente, Servicio servicio,
                             BigDecimal precioRegistrado, String zona, String observaciones,
                             int numeroSesion, Usuario autor, Instant creadoEn) {
        this.cita = cita;
        this.paciente = paciente;
        this.servicio = servicio;
        this.precioRegistrado = precioRegistrado;
        this.zona = zona;
        this.observaciones = observaciones;
        this.numeroSesion = numeroSesion;
        this.autor = autor;
        this.creadoEn = creadoEn;
    }

    // Compatibilidad con pruebas legacy de vitalvenaF; modelo robusto exige zona.
    public SesionTratamiento(Cita cita, Servicio servicio, int numeroSesion,
                             BigDecimal precioRegistrado, Usuario autor, Instant creadoEn) {
        this(cita, cita.getPaciente(), servicio, precioRegistrado, "Sin especificar", null,
                numeroSesion, autor, creadoEn);
    }

    public Long getId() { return id; }
    public Cita getCita() { return cita; }
    public Paciente getPaciente() { return paciente; }
    public Servicio getServicio() { return servicio; }
    public BigDecimal getPrecioRegistrado() { return precioRegistrado; }
    public String getZona() { return zona; }
    public String getObservaciones() { return observaciones; }
    public int getNumeroSesion() { return numeroSesion; }
    public Usuario getAutor() { return autor; }
    public Instant getCreadoEn() { return creadoEn; }
}
