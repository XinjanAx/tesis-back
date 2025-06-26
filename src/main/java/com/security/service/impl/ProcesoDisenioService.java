package com.security.service.impl;


import java.util.List;

import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.security.db.Persona;
/* 
import com.security.repo.IPersonaRepository;
import com.security.repo.IProcesoDisenioRepository;
*/
import com.security.service.IGestorPasoService;
import com.security.service.IGestorPersonaService;
import com.security.service.IGestorProcesoService;
import com.security.service.IProcesoDisenioService;
import com.security.service.dto.PasoDTO;
import com.security.service.dto.ProcesoCompletoDisenio;
import com.security.service.dto.ProcesoDisenioDTO;

import jakarta.transaction.Transactional;



@Service
@Transactional
public class ProcesoDisenioService implements IProcesoDisenioService{
    
    /* 
        @Autowired
        private IProcesoDisenioRepository procesoDisenioRepository;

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
        private final static String ROL_ADMINISTRADOR = "administrador";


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

            // Paso con orden 3
            PasoDTO paso3 = proceso.getPasos().stream()
                            .filter(p -> p.getOrden() == 3)
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException("No se encontró el paso con orden 3."));
            // Obtener director activa
            System.out.println(gestorPersonaService.findPersonasByRol(ROL_ADMINISTRADOR));
            Persona director = gestorPersonaService.findPersonasByRol(ROL_ADMINISTRADOR).stream()
                            .filter(Persona::getActivo)
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException("No hay director activa."));

                System.out.println("paso");
            // Actualizar responsable
            try {
                this.gestorPasoService.updatePasoResponsable(paso3.getId(), director.getId());
                System.out.println("Paso actualizado con responsable: " + director.getNombre() + " al paso " + paso3.getId());
            } catch (Exception e) {
                System.err.println("⚠️ Error al asignar responsable al paso 3: " + e.getMessage());
                e.printStackTrace();
                throw e; // Lanza nuevamente para que siga siendo capturado como 500
            }

            System.out.println("\n....................................................................................");

        }

        

                    
/* 
        @Override
        public ProcesoDisenioDTO obtenerProcesoDisenio(Integer id) {
                ConvertidorProcesoTitulacion convertidor = new ConvertidorProcesoTitulacion();
                return convertidor.convertirProcesoTitulacion(this.procesoDisenioRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Proceso de titulación no encontrado")));
        }

        @Override
        public ProcesoDisenioDTO actualizarProcesoDisenio(Integer idProcesoTitulacion,
                                                            ProcesoDisenioDTO procesoTitulacionDTO) {
                ProcesoTitulacion procesoExistente = procesoDisenioRepository.findById(idProcesoTitulacion)
                                .orElseThrow(() -> new EntityNotFoundException("Proceso de titulación no encontrado"));

                Optional.ofNullable(procesoTitulacionDTO.getCalificacionFinal())
                                .ifPresent(procesoExistente::setCalificacionFinal);
                Optional.ofNullable(procesoTitulacionDTO.getFechaDefensa())
                                .ifPresent(procesoExistente::setFechaDefensa);
                // Optional.ofNullable(procesoTitulacionDTO.getNotaPropuestaProyecto())
                // .ifPresent(procesoExistente::setNotaPropuestaProyecto);
                Optional.ofNullable(procesoTitulacionDTO.getNotaLector1()).ifPresent(procesoExistente::setNotaLector1);
                Optional.ofNullable(procesoTitulacionDTO.getNotaLector2()).ifPresent(procesoExistente::setNotaLector2);
                Optional.ofNullable(procesoTitulacionDTO.getTutorId()).ifPresent(procesoExistente::setTutorId);
                Optional.ofNullable(procesoTitulacionDTO.getGrupo()).ifPresent(procesoExistente::setGrupo);

                Optional.ofNullable(procesoTitulacionDTO.getNotaTribunal1())
                                .ifPresent(procesoExistente::setNotaTribunal1);
                Optional.ofNullable(procesoTitulacionDTO.getPersonaTribunal1())
                                .ifPresent(procesoExistente::setPersonaTribunal1);
                Optional.ofNullable(procesoTitulacionDTO.getNotaTribunal2())
                                .ifPresent(procesoExistente::setNotaTribunal2);
                Optional.ofNullable(procesoTitulacionDTO.getPersonaTribunal2())
                                .ifPresent(procesoExistente::setPersonaTribunal2);

                // Guardar cambios
                procesoDisenioRepository.save(procesoExistente);

                ConvertidorProcesoTitulacion convertidor = new ConvertidorProcesoTitulacion();
                ProcesoTitulacionLigeroDTO procesoDTO = convertidor.convertirProcesoTitulacion(procesoExistente);
                return procesoDTO;
        }
                */
}
