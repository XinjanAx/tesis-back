package com.security.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.security.db.Paso;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailPasoRechazado {

    @Autowired
    private final EmailService emailService;

    // Construye variables sin guardar estado en el bean
    private Map<String, Object> buildVars(Paso paso, List<String> observaciones) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("pasoNombre", paso.getNombre());
        vars.put("procesoId", paso.getProceso().getId());
        vars.put("responsableNombre", paso.getProceso().getRequiriente().getNombre());
        vars.put("responsableApellido", paso.getProceso().getRequiriente().getApellido());
        vars.put("responsableCorreo", paso.getProceso().getRequiriente().getCorreo());
        vars.put("observaciones", observaciones);
        return vars;
    }

    @Async
    public void sendFromBackend(Paso paso, List<String> observaciones) {
        Map<String, Object> variables = buildVars(paso, observaciones);
        try {
            String to = paso.getProceso().getRequiriente().getCorreo();
            String subject = "Proceso # " + paso.getProceso().getId() + ": Un paso ha sido rechazado";
            emailService.sendEmail("PasoRechazado", to, subject, variables);
            log.info("Correo de rechazo enviado a {}", to);
        } catch (MessagingException e) {
            log.error("Error al enviar correo de rechazo", e);
        }
    }

    @Async
    public void send(Map<String, Object> data) {
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("procesoId", data.get("procesoId").toString());
            variables.put("fecha", data.get("fecha").toString());
            variables.put("pasoNombre", data.get("pasoNombre").toString());
            variables.put("responsableNombre", data.get("responsableNombre").toString());
            variables.put("responsableApellido", data.get("responsableApellido").toString());
            variables.put("responsableCorreo", data.get("responsableCorreo").toString());
            variables.put("observaciones", data.get("observaciones").toString().split(";"));

            String to = data.get("responsableCorreo").toString();
            String subject = "Proceso #" + data.get("procesoId").toString() + ": Un paso ha sido rechazado";
            emailService.sendEmail("PasoRechazado", to, subject, variables);
        } catch (MessagingException e) {
            // registra stack
        }
    }
}
