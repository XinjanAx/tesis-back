package com.security.service;

import java.util.Optional;

import com.security.db.ProcesoDisenio;
import com.security.service.dto.ProcesoCompletoDisenio;
import com.security.service.dto.ProcesoDisenioDTO;

public interface IProcesoDisenioService {

        public Object insertarProcesoDisenio(ProcesoDisenioDTO procesoDisenioDTO);
 
        public void asignarResponsablesAlproceso(ProcesoCompletoDisenio proceso);

        public Optional<ProcesoDisenio> obtenerDisenioPorProcesoId(Integer procesoId);

/*
        public ProcesoDisenioDTO actualizarProcesoDisenio(Integer id,
        ProcesoDisenioDTO procesoDisenioDTO);

        public ProcesoDisenioDTO obtenerProcesoDisenio(Integer id);

*/

}

