package com.security.service.dto.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.security.db.Persona;
import com.security.service.dto.PersonaLigeroDTO;

class ConvertidorPersonaTest {

    private final ConvertidorPersona convertidor = new ConvertidorPersona();

    @Test
    void convertirALigeroDTO_debeMapearTodosLosCampos() {
        Persona persona = new Persona();
        persona.setId(1);
        persona.setNombre("Nombre");
        persona.setApellido("Apellido");
        persona.setCedula("1234567890");
        persona.setCorreo("correo@ejemplo.com");
        persona.setTelefono("0999999999");

        PersonaLigeroDTO dto = convertidor.convertirALigeroDTO(persona);

        assertEquals(1, dto.getId());
        assertEquals("Nombre", dto.getNombre());
        assertEquals("Apellido", dto.getApellido());
        assertEquals("1234567890", dto.getCedula());
        assertEquals("correo@ejemplo.com", dto.getCorreo());
        assertEquals("0999999999", dto.getTelefono());
    }

    @Test
    void convertirAEntidad_debeMapearTodosLosCampos() {
        PersonaLigeroDTO dto = new PersonaLigeroDTO();
        dto.setId(2);
        dto.setNombre("Otro");
        dto.setApellido("Nombre");
        dto.setCedula("0987654321");
        dto.setCorreo("otro@ejemplo.com");
        dto.setTelefono("0988888888");

        Persona persona = convertidor.convertirAEntidad(new Persona(), dto);

        assertEquals(2, persona.getId());
        assertEquals("Otro", persona.getNombre());
        assertEquals("Nombre", persona.getApellido());
        assertEquals("0987654321", persona.getCedula());
        assertEquals("otro@ejemplo.com", persona.getCorreo());
        assertEquals("0988888888", persona.getTelefono());
    }
}
