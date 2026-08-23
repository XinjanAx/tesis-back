package com.security.db.enums.converter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.security.db.enums.TipoProceso;

class TipoProcesoConverterTest {

    private final TipoProcesoConverter converter = new TipoProcesoConverter();

    @Test
    void convertToDatabaseColumn_debeRetornarNull_siTipoProcesoEsNull() {
        // Proceso.tipoProceso es nullable=true: un proceso sin tipo se considera "genérico"
        assertNull(converter.convertToDatabaseColumn(null));
    }

    @Test
    void convertToDatabaseColumn_debeRetornarNombreDelEnum() {
        assertEquals("DISENIO_MAESTRIA", converter.convertToDatabaseColumn(TipoProceso.DISENIO_MAESTRIA));
    }

    @Test
    void convertToEntityAttribute_debeRetornarNull_siDbDataEsNull() {
        assertNull(converter.convertToEntityAttribute(null));
    }

    @Test
    void convertToEntityAttribute_debeMapearValorValido() {
        assertEquals(TipoProceso.DISENIO_MAESTRIA, converter.convertToEntityAttribute("DISENIO_MAESTRIA"));
    }

    @Test
    void convertToEntityAttribute_debeLanzarExcepcion_siElValorNoExisteEnElEnum() {
        // Valores legacy como "TITULACION" o "PAGO_DOCENTE" (retirados del enum) o
        // "GENERICO" (comentado desde el inicio) romperían la carga de esa fila.
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToEntityAttribute("TITULACION"));
    }
}
