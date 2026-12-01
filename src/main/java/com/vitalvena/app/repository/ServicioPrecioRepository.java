package com.vitalvena.app.repository;

import com.vitalvena.app.model.ServicioPrecio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicioPrecioRepository extends JpaRepository<ServicioPrecio, Long> {
    List<ServicioPrecio> findByServicioIdOrderByVigenteDesdeDesc(Long servicioId);
}
