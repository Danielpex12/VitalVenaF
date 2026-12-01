package com.vitalvena.app.repository;

import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.SesionTratamiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SesionTratamientoRepository extends JpaRepository<SesionTratamiento, Long> {
    List<SesionTratamiento> findByCitaOrderByCreadoEnAsc(Cita cita);
    List<SesionTratamiento> findByCitaOrderByNumeroSesionAsc(Cita cita);
    List<SesionTratamiento> findByCitaPacienteIdOrderByCreadoEnAsc(Long pacienteId);
    Optional<SesionTratamiento> findByIdAndPacienteId(Long id, Long pacienteId);
    long countByPacienteIdAndServicioId(Long pacienteId, Long servicioId);
    Optional<SesionTratamiento> findTopByPacienteIdAndServicioIdOrderByNumeroSesionDesc(Long pacienteId, Long servicioId);
    List<SesionTratamiento> findByCitaFechaBetweenAndCitaEstadoOrderByCitaFechaAsc(
            LocalDate desde, LocalDate hasta, EstadoCita estado);
}
