package com.security.service.dto;

import lombok.Data;

@Data
// Para modificar
public class CarpetaDocumentoDTO {

    private Integer id;
    private String url;
    private String nombre;
    private boolean aprobado;
    private String observacion; 
    private Integer procesoId;
    private Integer pasoId;
}
