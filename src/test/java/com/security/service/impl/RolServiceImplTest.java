package com.security.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.security.db.Rol;
import com.security.exception.CustomException;
import com.security.repo.IRolRepository;

@ExtendWith(MockitoExtension.class)
class RolServiceImplTest {

    @Mock
    private IRolRepository rolRepository;

    @InjectMocks
    private RolServiceImpl rolService;

    private Rol rol;

    @BeforeEach
    void setUp() {
        rol = new Rol();
        rol.setId(1);
        rol.setNombre("proponente");
    }

    @Test
    void findById_debeRetornarElRol_siExiste() {
        when(rolRepository.findById(1)).thenReturn(Optional.of(rol));

        Rol result = rolService.findById(1);

        assertEquals("proponente", result.getNombre());
    }

    @Test
    void findById_debeLanzarCustomException404_siNoExiste() {
        when(rolRepository.findById(99)).thenReturn(Optional.empty());

        CustomException ex = assertThrows(CustomException.class, () -> rolService.findById(99));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void buscarPorNombre_debeDelegarEnElRepositorio() {
        when(rolRepository.findByNombre("director")).thenReturn(Optional.of(rol));

        Optional<Rol> result = rolService.buscarPorNombre("director");

        assertTrue(result.isPresent());
        verify(rolRepository).findByNombre("director");
    }

    @Test
    void findByNombreIn_debeDelegarEnElRepositorio() {
        List<String> nombres = List.of("proponente", "director");
        when(rolRepository.findByNombreIn(nombres)).thenReturn(List.of(rol));

        List<Rol> result = rolService.findByNombreIn(nombres);

        assertEquals(1, result.size());
        verify(rolRepository).findByNombreIn(nombres);
    }

    @Test
    void insert_debeGuardarYRetornarElRol() {
        when(rolRepository.save(rol)).thenReturn(rol);

        Rol result = rolService.insert(rol);

        assertEquals(rol, result);
        verify(rolRepository).save(rol);
    }

    @Test
    void update_debeLanzarExcepcion_siElRolNoExiste() {
        rol.setId(50);
        when(rolRepository.findById(50)).thenReturn(Optional.empty());

        assertThrows(jakarta.persistence.EntityNotFoundException.class, () -> rolService.update(rol));
        verify(rolRepository, never()).save(any());
    }
}
