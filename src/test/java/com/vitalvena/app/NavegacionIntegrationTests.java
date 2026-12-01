package com.vitalvena.app;

import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.Paciente;
import com.vitalvena.app.model.Rol;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.CitaRepository;
import com.vitalvena.app.repository.PacienteRepository;
import com.vitalvena.app.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NavegacionIntegrationTests {

    private static final String ADMIN = "admin.nav@test.com";
    private static final String MEDICO = "medico.nav@test.com";
    private static final String OTRO_MEDICO = "otro.medico.nav@test.com";
    private static final String RECEPCION = "recepcion.nav@test.com";
    private static final String ENFERMERIA = "enfermeria.nav@test.com";
    private static final String PACIENTE = "paciente.nav@test.com";

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PacienteRepository pacientes;
    @Autowired CitaRepository citas;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void preparar() {
        jdbc.execute("SET FOREIGN_KEY_CHECKS = 0");
        for (String tabla : List.of("password_reset_token", "sesion_tratamiento",
                "diagnostico", "triaje", "cita_historial", "evento_auditoria",
                "citas", "pacientes", "usuarios")) {
            jdbc.update("DELETE FROM " + tabla);
        }
        jdbc.execute("SET FOREIGN_KEY_CHECKS = 1");

        usuario("Admin NAV", ADMIN, Rol.ADMINISTRADOR);
        usuario("Medico NAV", MEDICO, Rol.MEDICO);
        usuario("Otro Medico NAV", OTRO_MEDICO, Rol.MEDICO);
        usuario("Recepcion NAV", RECEPCION, Rol.RECEPCIONISTA);
        usuario("Enfermeria NAV", ENFERMERIA, Rol.AUXILIAR_ENFERMERIA);
        usuario("Paciente NAV", PACIENTE, Rol.PACIENTE);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void NAV_admin_panelEnlazaUsuariosServiciosReportesYAuditoria() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/admin/usuarios\"")))
                .andExpect(content().string(containsString("href=\"/admin/servicios\"")))
                .andExpect(content().string(containsString("href=\"/admin/reportes\"")))
                .andExpect(content().string(containsString("href=\"/admin/auditoria\"")));
    }

    @Test
    @WithMockUser(username = MEDICO, roles = "MEDICO")
    void NAV_medico_panelEnlazaAgendaYPacientes() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/medico/agenda\"")))
                .andExpect(content().string(containsString("href=\"/medico/pacientes\"")));
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void NAV_recepcion_panelEnlazaPacientesYCitas() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/recepcion/pacientes\"")))
                .andExpect(content().string(containsString("href=\"/recepcion/citas\"")));
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void NAV_enfermeria_panelEnlazaTriajeEInventario() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/enfermeria/citas\"")))
                .andExpect(content().string(containsString("href=\"/enfermeria/inventario\"")));
    }

    @Test
    @WithMockUser(username = PACIENTE, roles = "PACIENTE")
    void NAV_paciente_panelEnlazaCitasEHistorial() throws Exception {
        Usuario pacienteUsuario = usuarios.findByEmail(PACIENTE).orElseThrow();
        pacienteUsuario.setPaciente(paciente("Paciente Portal NAV", "1000000203"));
        usuarios.save(pacienteUsuario);

        mvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/paciente/citas\"")))
                .andExpect(content().string(containsString("href=\"/paciente/documentos\"")));
    }

    @Test
    @WithMockUser(username = MEDICO, roles = "MEDICO")
    void NAV_medico_barraEnlazaListaDePacientes() throws Exception {
        mvc.perform(get("/medico/agenda"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/medico/pacientes\"")));
    }

    @Test
    @WithMockUser(username = MEDICO, roles = "MEDICO")
    void NAV_medico_listaSoloPacientesConCitaPropiaYAbreHistoria() throws Exception {
        Usuario medico = usuarios.findByEmail(MEDICO).orElseThrow();
        Usuario otro = usuarios.findByEmail(OTRO_MEDICO).orElseThrow();
        Paciente propio = paciente("Paciente Propio NAV", "1000000201");
        Paciente ajeno = paciente("Paciente Ajeno NAV", "1000000202");
        cita(propio, medico);
        cita(ajeno, otro);

        mvc.perform(get("/medico/pacientes"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Paciente Propio NAV")))
                .andExpect(content().string(containsString(
                        "href=\"/medico/pacientes/" + propio.getId() + "/historia\"")))
                .andExpect(content().string(not(containsString("Paciente Ajeno NAV"))));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void NAV_admin_noAccedeListaMedicaDePacientes() throws Exception {
        mvc.perform(get("/medico/pacientes")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void NAV_recepcion_noAccedeListaMedicaDePacientes() throws Exception {
        mvc.perform(get("/medico/pacientes")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void NAV_enfermeria_noAccedeListaMedicaDePacientes() throws Exception {
        mvc.perform(get("/medico/pacientes")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = PACIENTE, roles = "PACIENTE")
    void NAV_paciente_noAccedeListaMedicaDePacientes() throws Exception {
        mvc.perform(get("/medico/pacientes")).andExpect(status().isForbidden());
    }

    private Usuario usuario(String nombre, String email, Rol rol) {
        return usuarios.save(new Usuario(nombre, email,
                encoder.encode(UUID.randomUUID().toString()), rol));
    }

    private Paciente paciente(String nombre, String documento) {
        return pacientes.save(new Paciente(nombre, documento, "3000000000",
                nombre.replace(' ', '.') + "@demo.com"));
    }

    private void cita(Paciente paciente, Usuario medico) {
        Cita c = new Cita(paciente, medico, LocalDate.now().plusDays(2),
                LocalTime.of(9, 0), "Consulta");
        c.setEstado(EstadoCita.AGENDADA);
        citas.save(c);
    }
}
