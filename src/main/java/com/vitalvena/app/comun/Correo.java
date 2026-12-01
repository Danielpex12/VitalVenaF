package com.vitalvena.app.comun;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class Correo {

    private final JavaMailSender mailSender;
    private final String remitente;

    public Correo(JavaMailSender mailSender,
                  @Value("${vitalvena.mail-from:no-reply@vitalvena.local}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    public void enviarRecuperacion(String destino, String enlace, long minutos) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destino);
        mensaje.setSubject("Recuperación de contraseña - VitalVena");
        mensaje.setText("""
                Hola,

                Recibimos una solicitud para restablecer tu contraseña de VitalVena.
                Ingresa al siguiente enlace para crear una nueva contraseña:

                %s

                Este enlace vence en %d minutos y solo puede usarse una vez.
                Si no solicitaste este cambio, puedes ignorar este correo.
                """.formatted(enlace, minutos));
        mailSender.send(mensaje);
    }
}
