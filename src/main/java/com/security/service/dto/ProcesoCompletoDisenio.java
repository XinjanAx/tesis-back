package com.security.service.dto;

import com.security.db.ProcesoDisenio;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)

public class ProcesoCompletoDisenio extends ProcesoCompletoDTO{

    private String dis_code;

    public ProcesoCompletoDisenio(ProcesoDisenio disenio) {
        this.dis_code = disenio.getCodigo_id();
    }

    

}
