package com.security.db.enums;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EstadoTest {

    @Test
    void getDescripcionPorIndice_debeRetornarLaDescripcionEnEsaPosicion() {
        assertEquals("Pendiente", Estado.PENDIENTE.getDescripcionPorIndice(0));
        assertEquals("Rechazado", Estado.PENDIENTE.getDescripcionPorIndice(1));
        assertEquals("En curso", Estado.EN_CURSO.getDescripcionPorIndice(0));
    }

    @Test
    void getDescripcionPorIndice_debeLanzarExcepcion_siElIndiceEstaFueraDeRango() {
        assertThrows(IndexOutOfBoundsException.class, () -> Estado.PENDIENTE.getDescripcionPorIndice(5));
        assertThrows(IndexOutOfBoundsException.class, () -> Estado.PENDIENTE.getDescripcionPorIndice(-1));
    }

    @Test
    void getDescripcionPorNombre_debeEncontrarCoincidenciaExacta_sinImportarMayusculas() {
        assertEquals("Rechazado", Estado.PENDIENTE.getDescripcionPorNombre("rechazado"));
    }

    @Test
    void getDescripcionPorNombre_debeLanzarExcepcion_siNoHayCoincidencia() {
        assertThrows(IllegalArgumentException.class, () -> Estado.PENDIENTE.getDescripcionPorNombre("Aprobado"));
    }

    @Test
    void buscarDescripcionPorCriterio_debeEncontrarCoincidenciaParcial() {
        assertEquals("Corrigiendo", Estado.EN_CURSO.buscarDescripcionPorCriterio("corrig"));
    }

    @Test
    void buscarDescripcionPorCriterio_debeLanzarExcepcion_siNoHayCoincidenciaParcial() {
        assertThrows(IllegalArgumentException.class,
                () -> Estado.FINALIZADO.buscarDescripcionPorCriterio("inexistente"));
    }
}
