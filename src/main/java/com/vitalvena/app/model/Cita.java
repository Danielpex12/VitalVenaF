package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "citas",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_cita_bloque_activo",
                columnNames = {"medico_id", "fecha", "hora", "bloque_activo"}))
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "medico_id", nullable = false)
    private Usuario medico;

    @ManyToOne
    @JoinColumn(name = "servicio_id")
    private Servicio servicio;

    @Column(name = "precio_servicio", precision = 12, scale = 2)
    private BigDecimal precioServicio;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCita estado = EstadoCita.AGENDADA;

    @Column(name = "hora_inicio")
    private Instant horaInicio;

    @Column(name = "hora_fin")
    private Instant horaFin;

    @Column(name = "bloque_activo", columnDefinition = "TINYINT")
    private Boolean bloqueActivo;

    public Cita() {}

    public Cita(Paciente paciente, Usuario medico, LocalDate fecha, LocalTime hora, String motivo) {
        this.paciente = paciente;
        this.medico = medico;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.bloqueActivo = true;
    }

    public Cita(Paciente paciente, Usuario medico, LocalDate fecha, LocalTime hora,
                String motivo, Servicio servicio, BigDecimal precioServicio) {
        this(paciente, medico, fecha, hora, motivo);
        this.servicio = servicio;
        this.precioServicio = precioServicio;
    }

    public Long getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }
    public Usuario getMedico() { return medico; }
    public void setMedico(Usuario medico) { this.medico = medico; }
    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }
    public BigDecimal getPrecioServicio() { return precioServicio; }
    public void setPrecioServicio(BigDecimal precioServicio) { this.precioServicio = precioServicio; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public EstadoCita getEstado() { return estado; }
    public void setEstado(EstadoCita estado) { this.estado = estado; }
    public Instant getHoraInicio() { return horaInicio; }
    public void setHoraInicio(Instant horaInicio) { this.horaInicio = horaInicio; }
    public Instant getHoraFin() { return horaFin; }
    public void setHoraFin(Instant horaFin) { this.horaFin = horaFin; }
    public Boolean getBloqueActivo() { return bloqueActivo; }
    public void setBloqueActivo(Boolean bloqueActivo) { this.bloqueActivo = bloqueActivo; }

    public boolean esDelDia(java.time.LocalDate dia) {
        return fecha.equals(dia);
    }

    public boolean puedeCancelarse() {
        return estado == EstadoCita.AGENDADA;
    }
}
