package com.security.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import com.security.db.Persona;
import com.security.repo.IPersonaRepository;
import com.security.service.dto.PersonaDTO;

import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PersonaServiceImplTest {

    @Mock
    private IPersonaRepository personaRepository;

    @InjectMocks
    private PersonaServiceImpl personaService;

    private Persona persona;

    @BeforeEach
    void setUp() {
        persona = new Persona();
        persona.setId(1);
        persona.setCorreo("test@mail.com");
    }

    @Test
    void findById_debeRetornarPersona_siExiste() {
        when(personaRepository.findById(1)).thenReturn(Optional.of(persona));

        Persona result = personaService.findById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(personaRepository).findById(1);
    }

    @Test
    void findById_debeLanzarExcepcion_siNoExiste() {
        when(personaRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> {
            personaService.findById(1);
        });
    }

    @Test
    void existsById_debeRetornarTrue_siExiste() {
        when(personaRepository.existsById(1)).thenReturn(true);

        Boolean result = personaService.existsById(1);

        assertTrue(result);
    }

    @Test
    void existsById_debeLanzarExcepcion_siNoExiste() {
        when(personaRepository.existsById(1)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> {
            personaService.existsById(1);
        });
    }

    @Test
    void tieneErrores_debeRetornarTrue_siFaltanCampos() {
        PersonaDTO dto = new PersonaDTO();
        dto.setNombre(null);

        Boolean result = personaService.tieneErrores(dto);

        assertTrue(result);
    }

    @Test
    void tieneErrores_debeRetornarFalse_siTodosLosCamposRequeridosEstanCompletos() {
        PersonaDTO dto = new PersonaDTO();
        dto.setNombre("Nombre");
        dto.setApellido("Apellido");
        dto.setCedula("1234567890");
        dto.setCorreo("correo@ejemplo.com");
        dto.setRoles(List.of("proponente"));

        Boolean result = personaService.tieneErrores(dto);

        assertFalse(result);
    }

    @Test
    void tieneErrores_debeRetornarTrue_siLaListaDeRolesEstaVacia() {
        PersonaDTO dto = new PersonaDTO();
        dto.setNombre("Nombre");
        dto.setApellido("Apellido");
        dto.setCedula("1234567890");
        dto.setCorreo("correo@ejemplo.com");
        dto.setRoles(List.of());

        Boolean result = personaService.tieneErrores(dto);

        assertTrue(result);
    }

    @Test
    void tieneErrores_debeRetornarTrue_siFaltaLaCedula() {
        PersonaDTO dto = new PersonaDTO();
        dto.setNombre("Nombre");
        dto.setApellido("Apellido");
        dto.setCedula(null);
        dto.setCorreo("correo@ejemplo.com");
        dto.setRoles(List.of("proponente"));

        Boolean result = personaService.tieneErrores(dto);

        assertTrue(result);
    }
}
