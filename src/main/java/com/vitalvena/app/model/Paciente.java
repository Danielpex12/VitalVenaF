package com.vitalvena.app.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "pacientes", uniqueConstraints = @UniqueConstraint(
        name = "uk_paciente_documento", columnNames = {"tipo_documento", "documento"}))
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "tipo_documento")
    private String tipoDocumento;

    @Column(nullable = false)
    private String documento;

    private String nombres;

    private String apellidos;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(nullable = false)
    private String telefono;

    private String email;

    public Paciente() {}

    public Paciente(String nombre, String documento, String telefono, String email) {
        this("CC", documento, nombre, "", null, telefono, email);
    }

    public Paciente(String tipoDocumento, String documento, String nombres, String apellidos,
                    LocalDate fechaNacimiento, String telefono, String email) {
        this.tipoDocumento = tipoDocumento;
        this.documento = documento;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.nombre = (nombres == null ? "" : nombres)
                + (apellidos == null || apellidos.isBlank() ? "" : " " + apellidos);
        this.fechaNacimiento = fechaNacimiento;
        this.telefono = telefono;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
