package com.security.factory.concret;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.security.service.dto.PasoDTO;

class DisenioPasoFactoryTest {

    private final DisenioPasoFactory factory = new DisenioPasoFactory();

    @Test
    void generatePasos_debeGenerar19Pasos() {
        // 10 pasos del flujo + 8 correcciones (los pasos 1 y 3 no tienen corrección
        // propia) + 1 paso "fantasma" inicial (orden 99) = 19
        List<PasoDTO> pasos = factory.generatePasos();

        assertEquals(19, pasos.size());
    }

    @Test
    void generatePasos_debeIncluirElPasoFantasmaConOrden99YRolDirector() {
        List<PasoDTO> pasos = factory.generatePasos();

        PasoDTO fantasma = pasos.get(0);

        assertEquals(99, fantasma.getOrden());
        assertEquals("director", fantasma.getRol());
        assertEquals("PENDIENTE", fantasma.getEstado());
    }

    @Test
    void generatePasos_debeTenerOrdenesUnicosDel1Al18MasElFantasma() {
        List<PasoDTO> pasos = factory.generatePasos();

        Set<Integer> ordenes = pasos.stream().map(PasoDTO::getOrden).collect(Collectors.toSet());

        assertEquals(19, ordenes.size(), "no debe haber órdenes duplicados");
        assertTrue(ordenes.contains(99));
        for (int i = 1; i <= 18; i++) {
            assertTrue(ordenes.contains(i), "falta el paso de orden " + i);
        }
    }

    @Test
    void generatePasos_elPrimerPasoRealDebeSerElPerfilYCronograma_enCurso() {
        List<PasoDTO> pasos = factory.generatePasos();

        PasoDTO primerPasoReal = pasos.stream().filter(p -> p.getOrden() == 1).findFirst().orElseThrow();

        assertEquals("Presentar perfil y cronograma", primerPasoReal.getNombre());
        assertEquals("proponente", primerPasoReal.getRol());
        assertEquals("EN_CURSO", primerPasoReal.getEstado());
    }

    @Test
    void generatePasos_soloDebeUsarRolesConocidos() {
        List<PasoDTO> pasos = factory.generatePasos();

        Set<String> rolesEsperados = Set.of("director", "proponente", "secretaria");

        for (PasoDTO paso : pasos) {
            assertTrue(rolesEsperados.contains(paso.getRol()),
                    "rol inesperado en el paso '" + paso.getNombre() + "': " + paso.getRol());
        }
    }
}
