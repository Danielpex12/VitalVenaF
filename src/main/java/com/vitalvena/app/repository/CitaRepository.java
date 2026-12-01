package com.vitalvena.app.repository;

import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.Paciente;
import com.vitalvena.app.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByMedicoAndFecha(Usuario medico, LocalDate fecha);
    List<Cita> findByMedicoAndFechaOrderByHoraAsc(Usuario medico, LocalDate fecha);
    List<Cita> findByMedicoAndFechaAndEstadoNotOrderByHoraAsc(Usuario medico, LocalDate fecha, EstadoCita estado);
    List<Cita> findByFechaAndEstadoNotOrderByHoraAsc(LocalDate fecha, EstadoCita estado);
    List<Cita> findAllByOrderByFechaAscHoraAsc();
    List<Cita> findByPacienteAndFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
            Paciente paciente, LocalDate fecha, EstadoCita estado);
    long countByFechaBetweenAndEstadoNot(LocalDate desde, LocalDate hasta, EstadoCita estado);
    long countByFechaBetweenAndEstado(LocalDate desde, LocalDate hasta, EstadoCita estado);
    boolean existsByPacienteAndEstado(Paciente paciente, EstadoCita estado);

    boolean existsByMedicoAndFechaAndHoraAndEstadoNot(Usuario medico, LocalDate fecha,
                                                      LocalTime hora, EstadoCita estado);
    boolean existsByPacienteAndFechaAndHoraAndEstadoNot(Paciente paciente, LocalDate fecha,
                                                        LocalTime hora, EstadoCita estado);
    boolean existsByMedicoAndFechaAndHoraAndEstadoNotAndIdNot(Usuario medico, LocalDate fecha,
                                                              LocalTime hora, EstadoCita estado, Long id);
    boolean existsByPacienteAndFechaAndHoraAndEstadoNotAndIdNot(Paciente paciente, LocalDate fecha,
                                                                LocalTime hora, EstadoCita estado, Long id);
    List<Cita> findByMedico(Usuario medico);
}
