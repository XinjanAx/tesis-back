package com.security.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.security.service.impl.GestorPersonaServiceImpl;
import com.security.db.ProcesoDisenio;
import com.security.service.IGestorProcesoService;
import com.security.service.IProcesoDisenioService;
import com.security.service.dto.PersonaLigeroDTO;
import com.security.service.dto.ProcesoCompletoDisenio;

import com.security.service.dto.ProcesoDisenioDTO;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;

@RestController
@CrossOrigin
@RequestMapping("/disenio")
public class ProcesoDisenioController {
        


    @Autowired
    private GestorPersonaServiceImpl gestorPersonaServiceImpl;

    @Autowired
    private IGestorProcesoService gestorProcesoService;
    
    @Autowired
    private IProcesoDisenioService procesoDisenioService;

    // obtiene los datos de la persona "logeada" a partir del email del token de
    // Keycloak
    @GetMapping(path = "/datos-personales", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PersonaLigeroDTO> obtenerDatosPersonales(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();

        String email = jwt.getClaim("email");
        return ResponseEntity.ok(this.gestorPersonaServiceImpl.getDatosPersonaByEmail(email));
    }

    // inserta un proceso e inicializa todos los valores en las tablas
    // asociadas
    @PostMapping("/inscripcion")
    public ResponseEntity<String> inscribirProceso(@RequestBody ProcesoDisenioDTO procesoDisenioDTO) {
        System.out.println("inscipcion.........+.. " + procesoDisenioDTO.getTipoProceso());
         
        try {
            // Reutiliza la lógica del servicio para insertar un proceso
            ProcesoCompletoDisenio proceso = (ProcesoCompletoDisenio) this.gestorProcesoService
                    .insert(procesoDisenioDTO);

            System.out.println(".......................proceso al service:"+proceso);
            this.procesoDisenioService.asignarResponsablesAlproceso(proceso);
            return ResponseEntity.ok("Diseño de Maestría creado con éxito.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al crear el proceso: " + e.getMessage());
        }
    }

    @GetMapping("/procesoID/{procesoId}")
    public ResponseEntity<ProcesoDisenio> obtenerDisenioPorProcesoId(@PathVariable Integer procesoId) {
        Optional<ProcesoDisenio> proceso = procesoDisenioService.obtenerDisenioPorProcesoId(procesoId);
        return proceso
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


}
