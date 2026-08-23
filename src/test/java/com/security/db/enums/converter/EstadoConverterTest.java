package com.security.db.enums.converter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.security.db.enums.Estado;

class EstadoConverterTest {

    private final EstadoConverter converter = new EstadoConverter();

    @Test
    void convertToDatabaseColumn_debeRetornarNull_siEstadoEsNull() {
        assertNull(converter.convertToDatabaseColumn(null));
    }

    @Test
    void convertToDatabaseColumn_debeRetornarNombreDelEnum() {
        assertEquals("EN_CURSO", converter.convertToDatabaseColumn(Estado.EN_CURSO));
    }

    @Test
    void convertToEntityAttribute_debeRetornarNull_siDbDataEsNull() {
        assertNull(converter.convertToEntityAttribute(null));
    }

    @Test
    void convertToEntityAttribute_debeMapearValorValido() {
        assertEquals(Estado.FINALIZADO, converter.convertToEntityAttribute("FINALIZADO"));
    }

    @Test
    void convertToEntityAttribute_debeLanzarExcepcion_siElValorNoExisteEnElEnum() {
        // Documenta el comportamiento actual: un valor legacy o desconocido en BD
        // (p. ej. "GENERICO", eliminado del enum TipoProceso en su momento) revienta
        // la carga de la fila en lugar de degradar con gracia.
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToEntityAttribute("VALOR_INEXISTENTE"));
    }
}
