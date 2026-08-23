package com.security.service.dto.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.security.db.Paso;
import com.security.db.Persona;
import com.security.db.Proceso;
import com.security.db.Rol;
import com.security.db.enums.Estado;
import com.security.service.dto.PasoDTO;

class ConvertidorPasoTest {

    private final ConvertidorPaso convertidor = new ConvertidorPaso();

    private Paso paso;

    @BeforeEach
    void setUp() {
        Proceso proceso = new Proceso();
        proceso.setId(10);

        Rol rol = new Rol();
        rol.setId(5);
        rol.setNombre("proponente");

        paso = new Paso();
        paso.setId(1);
        paso.setNombre("Presentar perfil y cronograma");
        paso.setOrden(1);
        paso.setDescripcionPaso("Presentar perfil y cronograma");
        paso.setDescripcionEstado("En curso");
        paso.setEstado(Estado.EN_CURSO);
        paso.setProceso(proceso);
        paso.setRol(rol);
    }

    @Test
    void convertirAPasoDTO_debeMapearTodosLosCamposBasicos() {
        PasoDTO dto = convertidor.convertirAPasoDTO(paso);

        assertEquals(1, dto.getId());
        assertEquals("Presentar perfil y cronograma", dto.getNombre());
        assertEquals(1, dto.getOrden());
        assertEquals("EN_CURSO", dto.getEstado());
        assertEquals(10, dto.getIdProceso());
        assertEquals("proponente", dto.getRol());
    }

    @Test
    void convertirAPasoDTO_debeMapearIdResponsableNull_siNoHayResponsableAsignado() {
        paso.setResponsable(null);

        PasoDTO dto = convertidor.convertirAPasoDTO(paso);

        assertNull(dto.getIdResponsable());
    }

    @Test
    void convertirAPasoDTO_debeMapearIdResponsable_siHayResponsableAsignado() {
        Persona responsable = new Persona();
        responsable.setId(7);
        paso.setResponsable(responsable);

        PasoDTO dto = convertidor.convertirAPasoDTO(paso);

        assertEquals(7, dto.getIdResponsable());
    }

    @Test
    void convertirAEntidad_debeMapearElEstadoDesdeElTextoDelDTO() {
        PasoDTO dto = new PasoDTO();
        dto.setId(2);
        dto.setNombre("Evaluación del perfil y cronograma");
        dto.setOrden(2);
        dto.setDescripcionPaso("Evaluación del perfil y cronograma");
        dto.setDescripcionEstado("Pendiente");
        dto.setEstado("PENDIENTE");

        Paso nuevoPaso = convertidor.convertirAEntidad(new Paso(), dto);

        assertEquals(Estado.PENDIENTE, nuevoPaso.getEstado());
        assertEquals("Evaluación del perfil y cronograma", nuevoPaso.getNombre());
    }

    @Test
    void convertirAEntidad_debeLanzarExcepcion_siEstadoDelDTOEsNull() {
        // Documenta un hallazgo de la auditoría: Estado.valueOf(null) no está protegido
        // en ConvertidorPaso.convertirAEntidad, así que un PasoDTO sin "estado" revienta.
        PasoDTO dto = new PasoDTO();
        dto.setEstado(null);

        assertThrows(NullPointerException.class, () -> convertidor.convertirAEntidad(new Paso(), dto));
    }
}
