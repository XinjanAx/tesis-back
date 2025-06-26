package com.security.service.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)

public class ProcesoDisenioDTO extends ProcesoDTO {
    private String dis_code;
}
