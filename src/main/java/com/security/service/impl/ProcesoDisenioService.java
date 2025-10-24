package com.security.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.security.db.Persona;
import com.security.db.ProcesoDisenio;
import com.security.repo.IProcesoDisenioRepository;
import com.security.service.IGestorPasoService;
import com.security.service.IGestorPersonaService;
import com.security.service.IGestorProcesoService;
import com.security.service.IProcesoDisenioService;
import com.security.service.dto.PasoDTO;
import com.security.service.dto.PersonaLigeroDTO;
import com.security.service.dto.ProcesoCompletoDisenio;
import com.security.service.dto.ProcesoDisenioDTO;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ProcesoDisenioService implements IProcesoDisenioService{

    @Autowired
    private IProcesoDisenioRepository procesoDisenioRepository;

    @Autowired
    private IGestorProcesoService gestorProcesoService;

    @Autowired
    private IGestorPasoService gestorPasoService;

    @Autowired
    private IGestorPersonaService gestorPersonaService;

    private final static String ROL_SECRETARIA = "secretaria";
    private final static String ROL_DIRECTOR = "director";

    @Override
    public Object insertarProcesoDisenio(ProcesoDisenioDTO procesoDisenioDTO) {
        ProcesoCompletoDisenio proceso = (ProcesoCompletoDisenio) gestorProcesoService.insert(procesoDisenioDTO);
        return proceso;
    }

    @Transactional
    public void asignarResponsablesAlproceso(ProcesoCompletoDisenio proceso) {
        if (proceso == null) {
            throw new IllegalArgumentException("El proceso no puede ser nulo.");
        }
        if (proceso.getPasos() == null || proceso.getPasos().isEmpty()) {
            throw new IllegalStateException("El proceso no tiene pasos definidos.");
        }

        final Integer proponenteId = Optional.ofNullable(proceso.getRequiriente())
                .map(PersonaLigeroDTO::getId)
                .orElseThrow(() -> new IllegalStateException("El proceso no tiene 'requiriente' definido."));

        final Persona secretaria = getPersonaActivaPorRol(ROL_SECRETARIA, "secretaria");
        final Persona director   = getPersonaActivaPorRol(ROL_DIRECTOR,  "director");

        final Map<Integer, String> plan = new LinkedHashMap<>();
        plan.put(1,  "PROPONENTE");
        plan.put(2,  "SECRETARIA");
        plan.put(3,  "PROPONENTE");
        plan.put(4,  "PROPONENTE");
        
        plan.put(5,  "SECRETARIA");
        plan.put(6,  "PROPONENTE");
        
        plan.put(99, "DIRECTOR");


        plan.put(7,  "SECRETARIA");
        plan.put(8,  "PROPONENTE");
        plan.put(9,  "SECRETARIA");
        plan.put(10, "PROPONENTE");
        plan.put(11, "SECRETARIA");
        plan.put(12, "PROPONENTE");
        plan.put(13, "SECRETARIA");
        plan.put(14, "PROPONENTE");
        plan.put(15, "SECRETARIA");
        plan.put(16, "PROPONENTE");
        plan.put(17, "SECRETARIA");
        plan.put(18, "PROPONENTE");

        for (Map.Entry<Integer, String> entry : plan.entrySet()) {
            final int orden = entry.getKey();
            final String rol = entry.getValue();

            final PasoDTO paso = proceso.getPasos().stream()
                    .filter(p -> p.getOrden() == orden)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No se encontró el paso con orden " + orden + "."));

            final int responsableId;
            final String responsableNombre;
            switch (rol) {
                case "PROPONENTE":
                    responsableId = proponenteId;
                    responsableNombre = "proponente (requiriente)";
                    break;
                case "SECRETARIA":
                    if (secretaria == null) {
                        throw new IllegalStateException("No se encontró persona activa para rol SECRETARIA.");
                    }
                    responsableId = secretaria.getId();
                    responsableNombre = "secretaria: " + secretaria.getNombre();
                    break;
                case "DIRECTOR":
                    if (director == null) {
                        throw new IllegalStateException("No se encontró persona activa para rol DIRECTOR.");
                    }
                    responsableId = director.getId();
                    responsableNombre = "director: " + director.getNombre();
                    break;
                default:
                    throw new IllegalStateException("Rol no mapeado: " + rol);
            }

            try {
                this.gestorPasoService.updatePasoResponsable(paso.getId(), responsableId);
                System.out.println(String.format(
                    "Paso (orden=%d, id=%d) asignado a %s (id=%d)",
                    orden, paso.getId(), responsableNombre, responsableId
                ));
            } catch (Exception e) {
                System.err.println(String.format(
                    "Error al asignar responsable al paso (orden=%d, id=%d): %s",
                    orden, paso.getId(), e.getMessage()
                ));
                throw e;
            }
        }

        System.out.println("\n....................................................................................");
    }

    private Persona getPersonaActivaPorRol(String rolConstante, String etiquetaRol) {
        return this.gestorPersonaService.findPersonasByRol(rolConstante).stream()
                .filter(Persona::getActivo)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No hay " + etiquetaRol + " activa para el rol: " + rolConstante));
    }

    @Override
    public Optional<ProcesoDisenio> obtenerDisenioPorProcesoId(Integer procesoId) {
        Optional<ProcesoDisenio> proceso = this.procesoDisenioRepository.findById(procesoId);
        return proceso;
    }
}
