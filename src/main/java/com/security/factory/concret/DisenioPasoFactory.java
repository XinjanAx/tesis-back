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

                pasos.add(this.crearPaso("Presentar perfil y cronograma", 1,
                        "Presentar perfil y cronograma",
                        Estado.EN_CURSO, EstadoHelper.getDescripcionPorIndice(Estado.EN_CURSO, 0), LocalDateTime.now(), "proponente"));

                pasos.add(this.crearPaso("Evaluación del perfil y cronograma", 2,
                        "Evaluación del perfil y cronograma (Consejo de Posgrado)",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección del perfil/cronograma", 3,
                        "Corrección del perfil/cronograma",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Asesoría de la Unidad de Posgrado", 4,
                        "Asesoría de la Unidad de Posgrado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "director"));

                pasos.add(this.crearPaso("Desarrollar programa y anexos", 5,
                        "Desarrollar programa y anexos",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión de documentación", 6,
                        "Revisión de documentación",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por Secretaría", 7,
                        "Corrección solicitada por Secretaría",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión de Dirección de Posgrado", 8,
                        "Revisión de Dirección de Posgrado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "director"));

                pasos.add(this.crearPaso("Corrección solicitada por Dirección de Posgrado", 9,
                        "Corrección solicitada por Dirección de Posgrado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión del Consejo de Posgrado", 10,
                        "Revisión del Consejo de Posgrado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por el Consejo de Posgrado", 11,
                        "Corrección solicitada por el Consejo de Posgrado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión del Consejo de Facultad", 12,
                        "Revisión del Consejo de Facultad",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por el Consejo de Facultad", 13,
                        "Corrección solicitada por el Consejo de Facultad",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión de la Dirección General de Posgrado", 14,
                        "Revisión de la Dirección General de Posgrado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por la Dirección General", 15,
                        "Corrección solicitada por la Dirección General",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión del Vicerrectorado Académico", 16,
                        "Revisión del Vicerrectorado Académico",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por el Vicerrectorado", 17,
                        "Corrección solicitada por el Vicerrectorado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión del Consejo de Vicerrectorado", 18,
                        "Revisión del Consejo de Vicerrectorado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección solicitada por el Consejo de Vicerrectorado", 19,
                        "Corrección solicitada por el Consejo de Vicerrectorado",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión HCU", 20,
                        "Revisión HCU",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección HCU", 21,
                        "Corrección HCU",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

                pasos.add(this.crearPaso("Revisión CES", 22,
                        "Revisión CES",
                        Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

                pasos.add(this.crearPaso("Corrección CES", 23,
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
