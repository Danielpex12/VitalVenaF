package com.vitalvena.app.repository;

import com.vitalvena.app.model.Servicio;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface ServicioRepository extends Repository<Servicio, Long> {
    Servicio save(Servicio servicio);
    List<Servicio> findAll();
    List<Servicio> findAllByOrderByNombreAsc();
    List<Servicio> findByActivoTrueOrderByNombreAsc();
    Optional<Servicio> findById(Long id);
    Optional<Servicio> findByNombre(String nombre);
    boolean existsByNombre(String nombre);
    boolean existsByNombreIgnoreCase(String nombre);
}
