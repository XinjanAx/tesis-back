package com.security.service.dto.utils;

import com.security.db.ProcesoDisenio;
import com.security.service.dto.ProcesoDisenioDTO;


public class ConvertidorProcesoDisenio {
    
    public ProcesoDisenioDTO convertirProcesoTitulacion(ProcesoDisenio procesoDisenio) {
        ProcesoDisenioDTO disenioDTO = new ProcesoDisenioDTO();

        disenioDTO.setDis_code(procesoDisenio.getCodigo_id());


        return disenioDTO;
    }
}
