package com.vitalvena.app;

import com.vitalvena.app.model.*;
import com.vitalvena.app.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Sprint2IntegrationTests {

    private static final String MEDICO_A = "medico.a@test.com";
    private static final String MEDICO_B = "medico.b@test.com";
    private static final String RECEPCION = "recepcion@test.com";
    private static final String ENFERMERIA = "enfermeria@test.com";

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PacienteRepository pacientes;
    @Autowired CitaRepository citas;
    @Autowired TriajeRepository triajes;
    @Autowired NotaPreparacionRepository notas;
    @Autowired DiagnosticoRepository diagnosticos;
    @Autowired AdjuntoRepository adjuntos;
    @Autowired AdendaRepository adendas;
    @Autowired EventoAuditoriaRepository eventos;
    @Autowired PasswordEncoder encoder;

    private Usuario medicoA;
    private Usuario medicoB;
    private Paciente pacienteA;
    private Paciente pacienteB;

    @BeforeEach
    void preparar() {
        jdbc.execute("SET FOREIGN_KEY_CHECKS = 0");
        for (String tabla : List.of("password_reset_token", "movimiento_inventario",
                "sesion_tratamiento", "servicio_precio", "insumos", "servicios", "adenda",
                "adjunto", "diagnostico", "triaje", "nota_preparacion", "cita_historial",
                "evento_auditoria", "citas", "pacientes", "usuarios")) {
            jdbc.update("DELETE FROM " + tabla);
        }
        jdbc.execute("SET FOREIGN_KEY_CHECKS = 1");

        medicoA = usuario("Dra. Ana Torres", MEDICO_A, Rol.MEDICO);
        medicoB = usuario("Dr. Bruno Díaz", MEDICO_B, Rol.MEDICO);
        usuario("Recepción", RECEPCION, Rol.RECEPCIONISTA);
        usuario("Enfermería", ENFERMERIA, Rol.AUXILIAR_ENFERMERIA);
        pacienteA = paciente("Paciente Alfa", "9001");
        pacienteB = paciente("Paciente Beta", "9002");
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU07_RN13_medicoVeSoloSuAgenda() throws Exception {
        cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.AGENDADA);
        cita(pacienteB, medicoB, LocalDate.now(), LocalTime.of(10, 0), EstadoCita.AGENDADA);

        mvc.perform(get("/medico/agenda"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Paciente Alfa")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Paciente Beta"))));
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU07_CA07_3_sinCitasMuestraMensaje() throws Exception {
        mvc.perform(get("/medico/agenda"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("No tienes citas para hoy")));
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void HU08_CA08_1_triajePasaAEnTriaje() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/enfermeria/citas/{id}/triaje", c.getId()).with(csrf())
                        .param("peso", "72")
                        .param("sistolica", "120")
                        .param("diastolica", "80"))
                .andExpect(status().is3xxRedirection());

        Cita actualizada = citas.findById(c.getId()).orElseThrow();
        assertThat(actualizada.getEstado()).isEqualTo(EstadoCita.EN_TRIAJE);
        assertThat(triajes.findByCitaOrderByCreadoEnAsc(actualizada)).hasSize(1);
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void HU08_RN09_rechazaFueraDeRango() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/enfermeria/citas/{id}/triaje", c.getId()).with(csrf())
                        .param("peso", "72")
                        .param("sistolica", "400")
                        .param("diastolica", "80"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("sistólica")));

        assertThat(citas.findById(c.getId()).orElseThrow().getEstado()).isEqualTo(EstadoCita.AGENDADA);
        assertThat(triajes.findByCitaOrderByCreadoEnAsc(c)).isEmpty();
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void HU08_RN09_rechazaCitaDeOtroDia() throws Exception {
        Cita c = cita(pacienteA, medicoA, diaHabil(1), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/enfermeria/citas/{id}/triaje", c.getId()).with(csrf())
                        .param("peso", "72")
                        .param("sistolica", "120")
                        .param("diastolica", "80"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("citas del día")));

        assertThat(triajes.findByCitaOrderByCreadoEnAsc(c)).isEmpty();
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void HU08_RF08_4_correccionCreaNuevoRegistro() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_TRIAJE);
        triajes.save(new Triaje(c, new BigDecimal("72"), 120, 80, null, medicoA, Instant.now()));

        mvc.perform(post("/enfermeria/citas/{id}/triaje", c.getId()).with(csrf())
                        .param("peso", "73")
                        .param("sistolica", "118")
                        .param("diastolica", "79")
                        .param("motivo", "Corrección de peso"))
                .andExpect(status().is3xxRedirection());

        assertThat(triajes.findByCitaOrderByCreadoEnAsc(c)).hasSize(2);
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU09_RN10_soloIniciaDesdeEnTriaje() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/medico/citas/{id}/iniciar", c.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(citas.findById(c.getId()).orElseThrow().getEstado()).isEqualTo(EstadoCita.AGENDADA);
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU09_CA09_1_iniciaYFinalizaConsulta() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_TRIAJE);

        mvc.perform(post("/medico/citas/{id}/iniciar", c.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        Cita enConsulta = citas.findById(c.getId()).orElseThrow();
        assertThat(enConsulta.getEstado()).isEqualTo(EstadoCita.EN_CONSULTA);
        assertThat(enConsulta.getHoraInicio()).isNotNull();

        mvc.perform(post("/medico/citas/{id}/finalizar", c.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        Cita atendida = citas.findById(c.getId()).orElseThrow();
        assertThat(atendida.getEstado()).isEqualTo(EstadoCita.ATENDIDA);
        assertThat(atendida.getHoraFin()).isNotNull();
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU09_CA09_3_noPuedeIniciarCitaDeOtroMedico() throws Exception {
        Cita c = cita(pacienteA, medicoB, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_TRIAJE);

        mvc.perform(post("/medico/citas/{id}/iniciar", c.getId()).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU10_RN11_exigeLasCuatroDimensiones() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_CONSULTA);

        mvc.perform(post("/medico/citas/{id}/diagnosticos", c.getId()).with(csrf())
                        .param("ceapC", "C3")
                        .param("ceapE", "EP")
                        .param("ceapP", "PR"))
                .andExpect(status().is3xxRedirection());

        assertThat(diagnosticos.findByCitaOrderByCreadoEnAsc(c)).isEmpty();
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU10_CA10_1_guardaDiagnosticoCeap() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_CONSULTA);

        mvc.perform(post("/medico/citas/{id}/diagnosticos", c.getId()).with(csrf())
                        .param("ceapC", "C3")
                        .param("ceapE", "EP")
                        .param("ceapA", "AS")
                        .param("ceapP", "PR"))
                .andExpect(status().is3xxRedirection());

        List<Diagnostico> lista = diagnosticos.findByCitaOrderByCreadoEnAsc(c);
        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).getResumen()).isEqualTo("C3, Ep, As, Pr");
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU10_RN10_rechazaDiagnosticoFueraDeConsulta() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/medico/citas/{id}/diagnosticos", c.getId()).with(csrf())
                        .param("ceapC", "C3")
                        .param("ceapE", "EP")
                        .param("ceapA", "AS")
                        .param("ceapP", "PR"))
                .andExpect(status().is3xxRedirection());

        assertThat(diagnosticos.findByCitaOrderByCreadoEnAsc(c)).isEmpty();
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU10_CA10_3_corrigeConAdenda() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_CONSULTA);
        Diagnostico d = diagnosticos.save(new Diagnostico(c, CeapC.C3, CeapE.EP,
                CeapA.AS, CeapP.PR, medicoA, Instant.now()));

        mvc.perform(post("/medico/citas/{id}/adendas", c.getId()).with(csrf())
                        .param("entidadTipo", "DIAGNOSTICO")
                        .param("entidadId", d.getId().toString())
                        .param("motivo", "Aclaración")
                        .param("texto", "Se confirma C3"))
                .andExpect(status().is3xxRedirection());

        assertThat(adendas.findByCitaOrderByCreadoEnAsc(c)).hasSize(1);
        assertThat(diagnosticos.findById(d.getId())).isPresent();
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU11_RN10_adjuntaSoloEnConsulta() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_CONSULTA);
        MockMultipartFile archivo = new MockMultipartFile("archivo", "eco.pdf",
                "application/pdf", "contenido".getBytes());

        mvc.perform(multipart("/medico/citas/{id}/adjuntos", c.getId())
                        .file(archivo).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(adjuntos.findByCitaOrderByCreadoEnAsc(c)).hasSize(1);
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU11_RN10_rechazaAdjuntoFueraDeConsulta() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.AGENDADA);
        MockMultipartFile archivo = new MockMultipartFile("archivo", "eco.pdf",
                "application/pdf", "contenido".getBytes());

        mvc.perform(multipart("/medico/citas/{id}/adjuntos", c.getId())
                        .file(archivo).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(adjuntos.findByCitaOrderByCreadoEnAsc(c)).isEmpty();
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void HU12_CA12_1_cancelaConMotivo() throws Exception {
        Cita c = cita(pacienteA, medicoA, diaHabil(2), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/recepcion/citas/{id}/cancelar", c.getId()).with(csrf())
                        .param("motivo", "El paciente no puede asistir"))
                .andExpect(status().is3xxRedirection());

        assertThat(citas.findById(c.getId()).orElseThrow().getEstado()).isEqualTo(EstadoCita.CANCELADA);
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void HU12_CA12_1_bloqueCanceladoSePuedeReutilizar() throws Exception {
        LocalDate fecha = diaHabil(2);
        Cita c = cita(pacienteA, medicoA, fecha, LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/recepcion/citas/{id}/cancelar", c.getId()).with(csrf())
                        .param("motivo", "El paciente no puede asistir"))
                .andExpect(status().is3xxRedirection());

        Cita nueva = citas.saveAndFlush(new Cita(pacienteB, medicoA, fecha,
                LocalTime.of(9, 0), "Nueva cita"));
        assertThat(nueva.getId()).isNotNull();
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void HU12_RN08_rechazaCancelacionSinMotivo() throws Exception {
        Cita c = cita(pacienteA, medicoA, diaHabil(2), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/recepcion/citas/{id}/cancelar", c.getId()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("motivo")));

        assertThat(citas.findById(c.getId()).orElseThrow().getEstado()).isEqualTo(EstadoCita.AGENDADA);
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void HU12_CA12_5_reprogramaYConservaHistorial() throws Exception {
        Cita c = cita(pacienteA, medicoA, diaHabil(2), LocalTime.of(9, 0), EstadoCita.AGENDADA);
        LocalDate nuevaFecha = diaHabil(3);

        mvc.perform(post("/recepcion/citas/{id}/reprogramar", c.getId()).with(csrf())
                        .param("medicoId", medicoA.getId().toString())
                        .param("fecha", nuevaFecha.toString())
                        .param("hora", "10:00")
                        .param("motivo", "Cambio de disponibilidad"))
                .andExpect(status().is3xxRedirection());

        Cita actualizada = citas.findById(c.getId()).orElseThrow();
        assertThat(actualizada.getFecha()).isEqualTo(nuevaFecha);
        assertThat(actualizada.getHora()).isEqualTo(LocalTime.of(10, 0));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM cita_historial WHERE cita_id = ?",
                Integer.class, c.getId())).isEqualTo(1);
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void HU12_RN07_rechazaReprogramacionABloqueOcupado() throws Exception {
        Cita c = cita(pacienteA, medicoA, diaHabil(2), LocalTime.of(9, 0), EstadoCita.AGENDADA);
        LocalDate nuevaFecha = diaHabil(3);
        cita(pacienteB, medicoA, nuevaFecha, LocalTime.of(10, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/recepcion/citas/{id}/reprogramar", c.getId()).with(csrf())
                        .param("medicoId", medicoA.getId().toString())
                        .param("fecha", nuevaFecha.toString())
                        .param("hora", "10:00")
                        .param("motivo", "Cambio"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("ocupado")));

        assertThat(citas.findById(c.getId()).orElseThrow().getFecha()).isEqualTo(diaHabil(2));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM cita_historial WHERE cita_id = ?",
                Integer.class, c.getId())).isEqualTo(0);
    }

    @Test
    void RN07_baseDeDatosRechazaBloqueDuplicado() {
        LocalDate fecha = diaHabil(2);
        cita(pacienteA, medicoA, fecha, LocalTime.of(9, 0), EstadoCita.AGENDADA);
        Cita duplicada = new Cita(pacienteB, medicoA, fecha, LocalTime.of(9, 0), "Duplicada");

        assertThatThrownBy(() -> citas.saveAndFlush(duplicada))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU18_CA18_3_accesoAHistoriaQuedaAuditado() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.ATENDIDA);
        triajes.save(new Triaje(c, new BigDecimal("70"), 120, 80, null, medicoA, Instant.now()));

        mvc.perform(get("/medico/pacientes/{id}/historia", pacienteA.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Triaje")));

        assertThat(eventos.findAllByOrderByFechaHoraDesc().stream()
                .anyMatch(e -> "ACCESO_HISTORIA".equals(e.getAccion()))).isTrue();
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU18_CA18_4_sinRegistrosMuestraMensaje() throws Exception {
        cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.AGENDADA);
        mvc.perform(get("/medico/pacientes/{id}/historia", pacienteA.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Sin registros clínicos")));
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void HU07_CA07_2_agendaMuestraEstadoActualizado() throws Exception {
        cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_TRIAJE);

        mvc.perform(get("/medico/agenda"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("En triaje")));
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void HU08_CA08_5_preparacionSeGuardaSinEdicion() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(post("/enfermeria/citas/{id}/preparacion", c.getId()).with(csrf())
                        .param("texto", "Zona desinfectada y paciente en camilla"))
                .andExpect(status().is3xxRedirection());

        assertThat(notas.findByCitaOrderByCreadoEnAsc(c)).hasSize(1);
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void HU12_CA12_3_rechazaCancelarCitaAtendida() throws Exception {
        Cita c = cita(pacienteA, medicoA, diaHabil(2), LocalTime.of(9, 0), EstadoCita.ATENDIDA);

        mvc.perform(post("/recepcion/citas/{id}/cancelar", c.getId()).with(csrf())
                        .param("motivo", "Intento"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Agendadas")));

        assertThat(citas.findById(c.getId()).orElseThrow().getEstado()).isEqualTo(EstadoCita.ATENDIDA);
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void paginasMedicoRenderizan() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_CONSULTA);
        triajes.save(new Triaje(c, new BigDecimal("70"), 120, 80, null, medicoA, Instant.now()));
        diagnosticos.save(new Diagnostico(c, CeapC.C3, CeapE.EP, CeapA.AS, CeapP.PR,
                medicoA, Instant.now()));

        mvc.perform(get("/medico/citas/{id}", c.getId())).andExpect(status().isOk());
        mvc.perform(get("/dashboard")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void paginasRecepcionRenderizan() throws Exception {
        Cita c = cita(pacienteA, medicoA, diaHabil(2), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(get("/recepcion/citas")).andExpect(status().isOk());
        mvc.perform(get("/recepcion/citas/{id}/reprogramar", c.getId()))
                .andExpect(status().isOk());
        mvc.perform(get("/recepcion/citas/{id}/cancelar", c.getId()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void paginasEnfermeriaRenderizan() throws Exception {
        Cita c = cita(pacienteA, medicoA, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.AGENDADA);

        mvc.perform(get("/enfermeria/citas")).andExpect(status().isOk());
        mvc.perform(get("/enfermeria/citas/{id}/triaje", c.getId())).andExpect(status().isOk());
        mvc.perform(get("/enfermeria/citas/{id}/preparacion", c.getId())).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void RN03_recepcionistaNoAccedeAgendaMedica() throws Exception {
        mvc.perform(get("/medico/agenda")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = MEDICO_A, roles = "MEDICO")
    void RN03_medicoNoAccedeTriajeDeEnfermeria() throws Exception {
        mvc.perform(get("/enfermeria/citas")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void HU18_RN13_recepcionistaNoVeHistoria() throws Exception {
        mvc.perform(get("/medico/pacientes/{id}/historia", pacienteA.getId()))
                .andExpect(status().isForbidden());
    }

    private Usuario usuario(String nombre, String email, Rol rol) {
        return usuarios.save(new Usuario(nombre, email, encoder.encode("Clave123"), rol));
    }

    private Paciente paciente(String nombre, String documento) {
        return pacientes.save(new Paciente(nombre, documento, "3000000000", nombre + "@demo.com"));
    }

    private Cita cita(Paciente paciente, Usuario medico, LocalDate fecha,
                      LocalTime hora, EstadoCita estado) {
        Cita c = new Cita(paciente, medico, fecha, hora, "Consulta");
        c.setEstado(estado);
        return citas.save(c);
    }

    private LocalDate diaHabil(int dias) {
        LocalDate fecha = LocalDate.now().plusDays(dias);
        while (fecha.getDayOfWeek() == DayOfWeek.SATURDAY
                || fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            fecha = fecha.plusDays(1);
        }
        return fecha;
    }
}
