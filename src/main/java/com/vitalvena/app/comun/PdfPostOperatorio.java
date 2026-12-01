package com.vitalvena.app.comun;

import com.vitalvena.app.model.SesionTratamiento;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Component
public class PdfPostOperatorio {

    public byte[] generar(SesionTratamiento sesion) {
        String contenido = contenido(sesion);
        String[] objetos = {
                "<< /Type /Catalog /Pages 2 0 R >>",
                "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
                "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
                        + "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>",
                "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
                "<< /Length " + contenido.getBytes(StandardCharsets.ISO_8859_1).length
                        + " >>\nstream\n" + contenido + "\nendstream"
        };

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        escribir(salida, "%PDF-1.4\n");
        long[] desplazamientos = new long[objetos.length + 1];
        for (int i = 0; i < objetos.length; i++) {
            desplazamientos[i + 1] = salida.size();
            escribir(salida, (i + 1) + " 0 obj\n" + objetos[i] + "\nendobj\n");
        }

        long inicioXref = salida.size();
        StringBuilder tabla = new StringBuilder();
        tabla.append("xref\n0 ").append(objetos.length + 1).append("\n")
                .append("0000000000 65535 f \n");
        for (int i = 1; i <= objetos.length; i++) {
            tabla.append(String.format(Locale.ROOT, "%010d 00000 n \n", desplazamientos[i]));
        }
        tabla.append("trailer\n<< /Size ").append(objetos.length + 1)
                .append(" /Root 1 0 R >>\nstartxref\n").append(inicioXref)
                .append("\n%%EOF\n");
        escribir(salida, tabla.toString());
        return salida.toByteArray();
    }

    private String contenido(SesionTratamiento sesion) {
        List<String> lineas = List.of(
                "VitalVena",
                "Documento post-operatorio",
                "Servicio: " + valor(sesion.getServicio() == null ? null : sesion.getServicio().getNombre()),
                "Zona: " + valor(sesion.getZona()),
                "Numero de sesion: " + sesion.getNumeroSesion(),
                "Fecha: " + valor(Fechas.bogota(sesion.getCreadoEn())),
                "Medico: " + valor(sesion.getAutor() == null ? null : sesion.getAutor().getNombre()),
                "Recomendaciones: seguir indicaciones del medico tratante."
        );

        StringBuilder flujo = new StringBuilder("BT /F1 12 Tf 50 780 Td\n");
        for (int i = 0; i < lineas.size(); i++) {
            if (i > 0) {
                flujo.append("0 -20 Td\n");
            }
            flujo.append('(').append(escapar(lineas.get(i))).append(") Tj\n");
        }
        return flujo.append("ET").toString();
    }

    private String valor(String texto) {
        return texto == null ? "" : texto;
    }

    private String escapar(String texto) {
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '\\' || c == '(' || c == ')') {
                resultado.append('\\').append(c);
            } else if (c == '\n' || c == '\r' || c == '\t') {
                resultado.append(' ');
            } else if (c > 255) {
                resultado.append('?');
            } else {
                resultado.append(c);
            }
        }
        return resultado.toString();
    }

    private void escribir(ByteArrayOutputStream salida, String texto) {
        byte[] bytes = texto.getBytes(StandardCharsets.ISO_8859_1);
        salida.write(bytes, 0, bytes.length);
    }
}
