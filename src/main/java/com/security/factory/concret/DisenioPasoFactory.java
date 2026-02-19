package com.security.factory.concret;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.security.db.enums.Estado;
import com.security.db.enums.EstadoHelper;
import com.security.factory.IPasoFactory;
import com.security.service.dto.PasoDTO;

import jakarta.transaction.Transactional;


@Component
public class DisenioPasoFactory implements IPasoFactory {

    @Override
    @Transactional
    public List<PasoDTO> generatePasos() {
        List<PasoDTO> pasos = new ArrayList<>();
        
                pasos.add(this.crearPaso("Revisión de Dirección fantasma", 99,
                        "Paso fantasma para q el director pueda ver el proceso",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "director"));

                pasos.add(this.crearPaso("Presentar perfil y cronograma", 1,
                        "Presentar perfil y cronograma",
                        Estado.EN_CURSO, EstadoHelper.getDescripcionPorIndice(Estado.EN_CURSO, 0), LocalDateTime.now(), "proponente"));

                pasos.add(this.crearPaso("Evaluación del perfil y cronograma", 2,
                        "Evaluación del perfil y cronograma (Consejo de Posgrado)",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección del perfil/cronograma", 3,
                        "Corrección del perfil/cronograma",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Desarrollar programa y anexos", 4,
                        "Desarrollar programa y anexos",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));
 
                pasos.add(this.crearPaso("Revisión del programa", 5,
                        "Revisión de documentación del programa de mestría por Posgrado FING",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección de documentación", 6,
                        "Corrección solicitada por Posgrado FING",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                

                pasos.add(this.crearPaso("Revisión del Consejo Directivo de Facultad", 7,
                        "Revisión del Consejo de Facultad análiza y aprueba en segunda instancia",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por el Consejo de Facultad", 8,
                        "Corrección solicitada por el Consejo de Facultad",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Participación de la Unidad de Posgrado", 9,
                        "Revisión de la Dirección General de Posgrado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por la Unidad de Posgrado", 10,
                        "Corrección solicitada por Unidad de Posgrado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión de Dirección general académica", 11,
                        "Revisión de Dirección general académica ",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por la Dirección general académica", 12,
                        "Corrección solicitada por la Facultad",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión del Vicerrectorado Académico", 13,
                        "Revisión del Vicerrectorado Académico",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por el Vicerrectorado", 14,
                        "Corrección solicitada por el Vicerrectorado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión HCU", 15,
                        "Revisión HCU",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección HCU", 16,
                        "Corrección HCU",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión CES", 17,
                        "Revisión CES",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección CES", 18,
                        "Corrección CES",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                return pasos;
    }

    private PasoDTO crearPaso(String nombre,
            Integer orden,
            String descripcionPaso,
            Estado estado,
            String descripcionEstado,
            LocalDateTime fechaInicio,
            String rol) {

        PasoDTO paso = new PasoDTO();
        paso.setNombre(nombre);
        paso.setOrden(orden);
        paso.setDescripcionPaso(descripcionPaso);
        paso.setDescripcionEstado(descripcionEstado);
        paso.setEstado(estado.toString());
        paso.setFechaInicio(fechaInicio);
        paso.setRol(rol);
        return paso;

    }

}
