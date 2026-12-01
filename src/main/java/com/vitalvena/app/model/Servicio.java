package com.vitalvena.app.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "servicios", uniqueConstraints = @UniqueConstraint(
        name = "uk_servicio_nombre", columnNames = "nombre"))
@Check(name = "ck_servicio_precio", constraints = "precio_actual > 0")
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "precio_actual", nullable = false)
    private BigDecimal precioActual;

    private boolean activo = true;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    public Servicio() {}

    public Servicio(String nombre, BigDecimal precioActual) {
        this.nombre = nombre;
        this.precioActual = precioActual;
        this.creadoEn = Instant.now();
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public BigDecimal getPrecioActual() { return precioActual; }
    public BigDecimal getPrecio() { return precioActual; }
    public boolean isActivo() { return activo; }
    public Instant getCreadoEn() { return creadoEn; }

    public void setActivo(boolean activo) { this.activo = activo; }
    public void setPrecioActual(BigDecimal precioActual) { this.precioActual = precioActual; }
    public void setPrecio(BigDecimal precio) { this.precioActual = precio; }
}
