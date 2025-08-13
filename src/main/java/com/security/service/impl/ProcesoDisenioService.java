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
            final Persona director   = getPersonaActivaPorRol(ROL_DIRECTOR,  "director"); // OJO: si el constante real es ROL_DIRECTOR, cámbialo

            final Map<Integer, String> plan = new LinkedHashMap<>();
                plan.put(1, "PROPONENTE");
                plan.put(2, "SECRETARIA");
                plan.put(3, "PROPONENTE");
                plan.put(4, "DIRECTOR");
                plan.put(5, "PROPONENTE");
                plan.put(6, "SECRETARIA");
                plan.put(7, "PROPONENTE");
                plan.put(8, "SECRETARIA");
                plan.put(9, "PROPONENTE");
                plan.put(10, "SECRETARIA");
                plan.put(11, "PROPONENTE");
                plan.put(12, "SECRETARIA");
                plan.put(13, "PROPONENTE"); 
                plan.put(14, "SECRETARIA"); 
                plan.put(15, "PROPONENTE"); 
                plan.put(16, "SECRETARIA"); 
                plan.put(17, "SECRETARIA"); 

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
                        responsableId = secretaria.getId();
                        responsableNombre = "secretaria: " + secretaria.getNombre();
                        break;
                    case "DIRECTOR":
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
                            throw e; // Propaga para que la transacción marque rollback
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
/* 

        @Transactional
        public void asignarResponsablesAlproceso(ProcesoCompletoDisenio proceso) {

                proceso.getRequiriente().getId();
            // Verificar que el proceso tiene pasos
            if (proceso.getPasos() == null || proceso.getPasos().isEmpty()) {
                    throw new IllegalStateException("El proceso no tiene pasos definidos.");
            }
            // Paso con orden 2
            PasoDTO paso2 = proceso.getPasos().stream()
                            .filter(p -> p.getOrden() == 2)
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException("No se encontró el paso con orden 2."));
            // Obtener secretaria activa
            Persona secretaria = gestorPersonaService.findPersonasByRol(ROL_SECRETARIA).stream()
                            .filter(Persona::getActivo)
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException("No hay secretaria activa."));
            // Actualizar responsable
            this.gestorPasoService.updatePasoResponsable(paso2.getId(), secretaria.getId());
            System.out.println("Paso actualizado con responsable: " + secretaria.getNombre() + " al paso "
                            + paso2.getId());

            System.out.println("\n....................................................................................");

            // Paso con orden 4
            PasoDTO paso4 = proceso.getPasos().stream()
                            .filter(p -> p.getOrden() == 4)
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException("No se encontró el paso con orden 3."));
            // Obtener director activa
            Persona director = gestorPersonaService.findPersonasByRol(ROL_DIRRECTOR).stream()
                            .filter(Persona::getActivo)
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException("No hay director activo."));
            // Actualizar responsable
            try {
                this.gestorPasoService.updatePasoResponsable(paso4.getId(), director.getId());
                System.out.println("Paso actualizado con responsable: " + director.getNombre() + " al paso " + paso4.getId());
            } catch (Exception e) {
                System.err.println("Error al asignar responsable al paso 3: " + e.getMessage());
                e.printStackTrace();
                throw e; // Lanza nuevamente para que siga siendo capturado como 500
            }

        }*/

        @Override
        public Optional<ProcesoDisenio> obtenerDisenioPorProcesoId(Integer procesoId) {
                Optional<ProcesoDisenio> proceso = this.procesoDisenioRepository.findById(procesoId);
                return proceso;
        }

}
