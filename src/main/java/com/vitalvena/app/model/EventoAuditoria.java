package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "evento_auditoria")
public class EventoAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String usuario;

    @Column(length = 50)
    private String rol;

    @Column(nullable = false, length = 100)
    private String accion;

    @Column(length = 100)
    private String entidad;

    @Column(name = "entidad_id")
    private Long entidadId;

    @Column(name = "paciente_id")
    private Long pacienteId;

    @Column(nullable = false, length = 30)
    private String resultado;

    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora;

    public EventoAuditoria() {}

    public EventoAuditoria(String usuario, String rol, String accion, String entidad,
                           Long entidadId, Long pacienteId, String resultado, Instant fechaHora) {
        this.usuario = usuario;
        this.rol = rol;
        this.accion = accion;
        this.entidad = entidad;
        this.entidadId = entidadId;
        this.pacienteId = pacienteId;
        this.resultado = resultado;
        this.fechaHora = fechaHora;
    }

    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public String getRol() { return rol; }
    public String getAccion() { return accion; }
    public String getEntidad() { return entidad; }
    public Long getEntidadId() { return entidadId; }
    public Long getPacienteId() { return pacienteId; }
    public String getResultado() { return resultado; }
    public Instant getFechaHora() { return fechaHora; }
}
