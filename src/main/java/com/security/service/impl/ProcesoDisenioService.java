package com.security.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.security.db.Persona;
import com.security.db.ProcesoDisenio;
import com.security.repo.IProcesoDisenioRepository;
/* 
import com.security.repo.IPersonaRepository;
import com.security.repo.IProcesoDisenioRepository;
*/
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
 /*
        @Autowired
        private IPersonaRepository personaRepository;
*/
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
                // Insertar el proceso
                ProcesoCompletoDisenio proceso = (ProcesoCompletoDisenio) gestorProcesoService
                                .insert(procesoDisenioDTO);

                // Retornar el proceso creado, si es necesario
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

    // Id del proponente (requiriente) para asignar en los pasos que le corresponden
    final Integer proponenteId = Optional.ofNullable(proceso.getRequiriente())
            .map(PersonaLigeroDTO::getId)
            .orElseThrow(() -> new IllegalStateException("El proceso no tiene 'requiriente' definido."));

    // Obtener secretaria y director activos
    final Persona secretaria = getPersonaActivaPorRol(ROL_SECRETARIA, "secretaria");
    final Persona director   = getPersonaActivaPorRol(ROL_DIRECTOR,  "director");

    // Mapa orden -> ROL (según tu lista final)
    final Map<Integer, String> plan = new LinkedHashMap<>();
    plan.put(1,  "PROPONENTE");  // presentacion_perfil_cronograma
    plan.put(2,  "SECRETARIA");  // eval_consejo_perfil_cronograma
    plan.put(3,  "PROPONENTE");  // correccion_perfil_consejo
    plan.put(4,  "DIRECTOR");    // asesoria_unidad_posgrado (según tu definición)
    plan.put(5,  "PROPONENTE");  // desarrollo_programa_anexos
    plan.put(6,  "SECRETARIA");  // revision_secretaria
    plan.put(7,  "PROPONENTE");  // correccion_sec
    plan.put(8,  "DIRECTOR");    // revision_direccion_p
    plan.put(9,  "PROPONENTE");  // correccion_direccion_p
    plan.put(10, "SECRETARIA");  // revision_consejo_p
    plan.put(11, "PROPONENTE");  // correccion_consejo_p
    plan.put(12, "SECRETARIA");  // revision_consejo_fac
    plan.put(13, "PROPONENTE");  // correccion_fac
    plan.put(14, "SECRETARIA");  // revision_direccion_gen
    plan.put(15, "PROPONENTE");  // correccion_direccion_gen
    plan.put(16, "SECRETARIA");  // revision_vicerrectorado
    plan.put(17, "PROPONENTE");  // correccion_vicerrectorado
    plan.put(18, "SECRETARIA");  // revision_consejo_vice
    plan.put(19, "PROPONENTE");  // correccion_cons_vice
    plan.put(20, "SECRETARIA");  // revision_HCU
    plan.put(21, "PROPONENTE");  // correccion_HCU
    plan.put(22, "SECRETARIA");  // revision_CES
    plan.put(23, "PROPONENTE");  // correccion_CES

    // Asignar responsables según plan
    for (Map.Entry<Integer, String> entry : plan.entrySet()) {
        final int orden = entry.getKey();
        final String rol = entry.getValue();

        // Buscar el paso por orden
        final PasoDTO paso = proceso.getPasos().stream()
                .filter(p -> p.getOrden() == orden)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No se encontró el paso con orden " + orden + "."));

        // Determinar el responsable según el rol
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
            throw e; // Propaga para rollback
        }
    }

    System.out.println("\n....................................................................................");
}


        // Helper privado para obtener la primera persona activa por rol o lanzar error claro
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
