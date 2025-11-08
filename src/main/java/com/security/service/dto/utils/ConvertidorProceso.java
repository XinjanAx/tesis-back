package com.security.service.dto.utils;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.security.db.Proceso;
import com.security.db.ProcesoDisenio;
import com.security.service.dto.ProcesoCompletoDTO;
import com.security.service.dto.ProcesoCompletoDisenio;
import com.security.service.dto.ProcesoDTO;


@Component
public class ConvertidorProceso {

    @Autowired
    private ConvertidorCarpetaDocumento convertidorCarpetaDocumento;
    @Autowired
    private ConvertidorPersona convertidorPersona;
    @Autowired
    private ConvertidorPaso convertidorPaso;

    public Object convertirACompletoDTO(Object procesoEspecifico) {

        ProcesoCompletoDTO procesoDTO = null;

        if (procesoEspecifico instanceof ProcesoDisenio) {
            ProcesoDisenio disenio = (ProcesoDisenio) procesoEspecifico;
            procesoDTO = new ProcesoCompletoDisenio(disenio);
        } else {
            throw new IllegalArgumentException("Tipo de proceso desconocido");
        }

        // Seteamos los campos comunes
        if (procesoDTO != null) {
            Proceso proceso;
        
            if (procesoEspecifico instanceof ProcesoDisenio) {
                proceso = ((ProcesoDisenio) procesoEspecifico).getProceso();
            }else {
                proceso = null;
            }
        
            if (proceso != null) {
                procesoDTO.setId(proceso.getId());
                procesoDTO.setDescripcion(proceso.getDescripcion());
                procesoDTO.setFechaInicio(proceso.getFechaInicio());
                procesoDTO.setFechaFin(proceso.getFechaFin());
                procesoDTO.setFinalizado(proceso.getFinalizado());
                procesoDTO.setTipoProceso(proceso.getTipoProceso().toString());
        
                procesoDTO.setCarpetasDocumento(
                    proceso.getCarpetasDocumento() != null
                        ? proceso.getCarpetasDocumento().stream()
                            .map(convertidorCarpetaDocumento::convertirALigeroDTO)
                            .collect(Collectors.toList())
                        : null
                );
        
                procesoDTO.setPasos(
                    proceso.getPasos() != null
                        ? proceso.getPasos().stream()
                            .map(convertidorPaso::convertirAPasoDTO)
                            .collect(Collectors.toList())
                        : null
                );
        
                procesoDTO.setRequiriente(convertidorPersona.convertirALigeroDTO(proceso.getRequiriente()));
            }
        }
        
        return procesoDTO;
    }

    public ProcesoDTO convertirALigeroDTO(Proceso proceso) {

        ProcesoDTO procesoDTO = new ProcesoDTO();
        procesoDTO.setId(proceso.getId());
        procesoDTO.setDescripcion(proceso.getDescripcion());
        procesoDTO.setFechaInicio(proceso.getFechaInicio());
        procesoDTO.setFechaFin(proceso.getFechaFin());
        procesoDTO.setFinalizado(proceso.getFinalizado());
        procesoDTO.setCancelado(proceso.getCancelado());
        return procesoDTO;
    }


}
