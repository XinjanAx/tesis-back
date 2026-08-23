package com.security.db.enums.converter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.security.db.enums.Evento;

class EventoConverterTest {

    private final EventoConverter converter = new EventoConverter();

    @Test
    void convertToDatabaseColumn_debeRetornarNull_siEventoEsNull() {
        assertNull(converter.convertToDatabaseColumn(null));
    }

    @Test
    void convertToDatabaseColumn_debeRetornarNombreDelEnum() {
        assertEquals("CREACION", converter.convertToDatabaseColumn(Evento.CREACION));
    }

    @Test
    void convertToEntityAttribute_debeRetornarNull_siDbDataEsNull() {
        assertNull(converter.convertToEntityAttribute(null));
    }

    @Test
    void convertToEntityAttribute_debeMapearTodosLosValoresValidos() {
        assertEquals(Evento.CREACION, converter.convertToEntityAttribute("CREACION"));
        assertEquals(Evento.ESTADO, converter.convertToEntityAttribute("ESTADO"));
        assertEquals(Evento.RESPONSABLE, converter.convertToEntityAttribute("RESPONSABLE"));
    }

    @Test
    void convertToEntityAttribute_debeLanzarExcepcion_siElValorNoExisteEnElEnum() {
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToEntityAttribute("EVENTO_DESCONOCIDO"));
    }
}
