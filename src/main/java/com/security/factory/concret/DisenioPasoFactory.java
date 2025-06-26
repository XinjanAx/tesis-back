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

        pasos.add(this.crearPaso("generacion_documentacion", 1, "Aqui se sube la documentación",
                Estado.EN_CURSO, EstadoHelper.getDescripcionPorIndice(Estado.EN_CURSO, 0), LocalDateTime.now(),"proponente"));
        pasos.add(this.crearPaso("revision_secretaria", 2, "Secretaria revisa la documentación",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));
        pasos.add(this.crearPaso("revision_direccion_p", 3, "Dirección revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "administrador"));
        pasos.add(this.crearPaso("revision_consejo_p", 4, "Consejo de posgrado revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));
        pasos.add(this.crearPaso("revision_consejo_f", 5, "Consejo de Directivo de Facultad revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));
        pasos.add(this.crearPaso("revision_direccion_g", 6, "Dirección General de prosgrado revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));
        pasos.add(this.crearPaso("revision_vicerrectorado_c", 7, "Vicerrectorado Académico revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));
        pasos.add(this.crearPaso("revision_consejo_v", 8, "Consejo de Vicerrectorado revisa el proceso",
                Estado.PENDIENTE, EstadoHelper.getDescripcionPorIndice(Estado.PENDIENTE, 0), null, "secretaria"));
        pasos.add(this.crearPaso("revision_HCU", 9, "HCU revisa el proceso",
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
