package com.vitalvena.app;

import com.vitalvena.app.comun.TokenRecuperacion;
import com.vitalvena.app.model.PasswordResetToken;
import com.vitalvena.app.model.Rol;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.PasswordResetTokenRepository;
import com.vitalvena.app.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PasswordRecoveryIntegrationTests {

    private static final String EMAIL = "recuperacion@test.com";
    private static final Pattern ENLACE = Pattern.compile("http://localhost:8081/recuperar/([A-Za-z0-9_-]+)");

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordResetTokenRepository tokens;
    @Autowired PasswordEncoder encoder;
    @MockBean JavaMailSender mailSender;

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
    }

    @Test
    void HU02_solicitudConCorreoExistenteEnviaEnlaceYAceptaUsoUnico() throws Exception {
        Usuario usuario = usuarioActivo();

        String token = solicitarEnlace();

        assertThat(tokens.count()).isEqualTo(1);
        assertThat(usuario.getPassword()).isEqualTo(usuarios.findByEmail(EMAIL).orElseThrow().getPassword());

        mvc.perform(get("/recuperar/{token}", token))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Nueva contraseña")));

        mvc.perform(post("/recuperar/{token}", token).with(csrf())
                        .param("password", "Nueva123")
                        .param("confirmacion", "Nueva123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?recuperado"));

        Usuario actualizado = usuarios.findByEmail(EMAIL).orElseThrow();
        assertThat(encoder.matches("Nueva123", actualizado.getPassword())).isTrue();
        assertThat(encoder.matches("Clave123", actualizado.getPassword())).isFalse();
        assertThat(tokens.findAll().get(0).getUsadoEn()).isNotNull();

        mvc.perform(get("/recuperar/{token}", token))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recuperar?invalido"));
    }

    @Test
    void HU02_correoInexistenteNoEnviaNiRevelaExistencia() throws Exception {
        mvc.perform(post("/recuperar").with(csrf())
                        .param("email", "no.existe@test.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recuperar?enviado"));

        assertThat(tokens.count()).isZero();
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void HU02_usuarioInactivoNoRecibeEnlace() throws Exception {
        Usuario usuario = usuarioActivo();
        usuario.setActivo(false);
        usuarios.save(usuario);

        mvc.perform(post("/recuperar").with(csrf()).param("email", EMAIL))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recuperar?enviado"));

        assertThat(tokens.count()).isZero();
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void HU02_tokenVencidoEsRechazado() throws Exception {
        Usuario usuario = usuarioActivo();
        String token = "token-vencido";
        Instant ahora = Instant.now();
        tokens.save(new PasswordResetToken(usuario, TokenRecuperacion.hash(token),
                ahora.minusSeconds(120), ahora.minusSeconds(1)));

        mvc.perform(get("/recuperar/{token}", token))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recuperar?invalido"));
    }

    @Test
    void HU02_contrasenaDebilNoCambiaLaClave() throws Exception {
        usuarioActivo();
        String token = solicitarEnlace();

        mvc.perform(post("/recuperar/{token}", token).with(csrf())
                        .param("password", "123")
                        .param("confirmacion", "123"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("al menos")));

        Usuario actualizado = usuarios.findByEmail(EMAIL).orElseThrow();
        assertThat(encoder.matches("Clave123", actualizado.getPassword())).isTrue();
        assertThat(tokens.findAll().get(0).getUsadoEn()).isNull();
    }

    @Test
    void HU02_formulariosSonAnonimos() throws Exception {
        mvc.perform(get("/recuperar")).andExpect(status().isOk());
    }

    private Usuario usuarioActivo() {
        return usuarios.save(new Usuario("Usuario Recuperación", EMAIL,
                encoder.encode("Clave123"), Rol.MEDICO));
    }

    private String solicitarEnlace() throws Exception {
        mvc.perform(post("/recuperar").with(csrf()).param("email", EMAIL))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recuperar?enviado"));

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        Matcher matcher = ENLACE.matcher(captor.getValue().getText());
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }
}
