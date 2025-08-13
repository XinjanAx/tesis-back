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

        pasos.add(this.crearPaso("generacion_documentacion", 1, "Aquí se sube la documentación",
                Estado.EN_CURSO, EstadoHelper.getDescripcionPorIndice(Estado.EN_CURSO, 0), LocalDateTime.now(), "proponente"));

        pasos.add(this.crearPaso("revision_secretaria", 2, "Secretaría revisa la documentación",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

        pasos.add(this.crearPaso("correccion_sec", 3, "Corrección de observaciones de Secretaría",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

        pasos.add(this.crearPaso("revision_direccion_p", 4, "Dirección de posgrado revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "director"));

        pasos.add(this.crearPaso("correccion_direccion_p", 5, "Corrección de observaciones de Dirección de posgrado",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

        pasos.add(this.crearPaso("revision_consejo_p", 6, "Consejo de posgrado revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

        pasos.add(this.crearPaso("correccion_consejo_p", 7, "Corrección de observaciones del Consejo de Posgrado",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

        pasos.add(this.crearPaso("revision_consejo_fac", 8, "Consejo Directivo de Facultad revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

        pasos.add(this.crearPaso("correccion_fac", 9, "Corrección de observaciones del Consejo de Facultad",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

        pasos.add(this.crearPaso("revision_direccion_gen", 10, "Dirección General de Posgrado revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

        pasos.add(this.crearPaso("correccion_direccion_gen", 11, "Corrección de observaciones de Dirección General",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

        pasos.add(this.crearPaso("revision_vicerrectorado", 12, "Vicerrectorado Académico revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

        pasos.add(this.crearPaso("correccion_vicerrectorado", 13, "Corrección de observaciones del Vicerrectorado Académico",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

        pasos.add(this.crearPaso("revision_consejo_vice", 14, "Consejo de Vicerrectorado revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

        pasos.add(this.crearPaso("correccion_cons_vice", 15, "Corrección de observaciones del Consejo de Vicerrectorado",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "proponente"));

        pasos.add(this.crearPaso("revision_HCU", 16, "HCU revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

        pasos.add(this.crearPaso("revision_CES", 17, "CES revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));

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
