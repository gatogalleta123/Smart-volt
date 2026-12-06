package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.FaenaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioFaenaDTO;
import cl.smartvolt.smartvolt_api.exception.FaenaConTrabajadoresException;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminFaenasServiceImplTest {

    private FaenaRepository faenaRepository;
    private TrabajadorRepository trabajadorRepository;
    private AuditoriaService auditoria;
    private AdminFaenasServiceImpl servicio;

    @BeforeEach
    void preparar() {
        faenaRepository = mock(FaenaRepository.class);
        trabajadorRepository = mock(TrabajadorRepository.class);
        auditoria = mock(AuditoriaService.class);
        servicio = new AdminFaenasServiceImpl(faenaRepository, trabajadorRepository, auditoria);
    }

    @Test
    void crearFaenaGuardaCoordenadasRadioYEstadoActivoDelFormulario() {
        when(faenaRepository.save(any(Faena.class))).thenAnswer(invocacion -> {
            Faena faena = invocacion.getArgument(0);
            faena.setId(7L);
            return faena;
        });
        when(trabajadorRepository.findByFaenaIdAndActivoTrue(7L)).thenReturn(List.of());

        FaenaAdminDTO respuesta = servicio.crearFaena(formulario(false));

        assertEquals(-33.4475, respuesta.getLatCentro());
        assertEquals(-70.6578, respuesta.getLonCentro());
        assertEquals(150.5, respuesta.getRadioMetros());
        assertEquals(false, respuesta.getActiva());
        verify(faenaRepository).save(any(Faena.class));
    }

    @Test
    void actualizarFaenaPersisteCoordenadasYEstadoActivo() {
        Faena faena = Faena.builder()
                .id(7L)
                .nombre("Faena anterior")
                .direccion("Dirección anterior")
                .latCentro(-33.0)
                .lonCentro(-70.0)
                .radioMetros(100.0)
                .activa(true)
                .build();
        when(faenaRepository.findById(7L)).thenReturn(Optional.of(faena));
        when(faenaRepository.save(faena)).thenReturn(faena);
        when(trabajadorRepository.findByFaenaIdAndActivoTrue(7L)).thenReturn(List.of());

        FaenaAdminDTO respuesta = servicio.actualizarFaena(7L, formulario(false));

        assertEquals("Faena nueva", faena.getNombre());
        assertEquals(-33.4475, respuesta.getLatCentro());
        assertEquals(-70.6578, respuesta.getLonCentro());
        assertEquals(false, respuesta.getActiva());
        verify(faenaRepository).save(faena);
    }

    @Test
    void noDesactivaFaenaConTrabajadoresActivos() {
        Faena faena = Faena.builder()
                .id(7L)
                .nombre("Faena con equipo")
                .activa(true)
                .build();
        when(faenaRepository.findById(7L)).thenReturn(Optional.of(faena));
        when(trabajadorRepository.findByFaenaIdAndActivoTrue(7L))
                .thenReturn(List.of(Trabajador.builder().build()));

        assertThrows(FaenaConTrabajadoresException.class, () -> servicio.cambiarEstadoFaena(7L, false));

        verify(faenaRepository, never()).save(any(Faena.class));
    }

    private static FormularioFaenaDTO formulario(boolean activa) {
        return FormularioFaenaDTO.builder()
                .nombre("Faena nueva")
                .direccion("Dirección nueva")
                .latCentro(-33.4475)
                .lonCentro(-70.6578)
                .radioMetros(150.5)
                .activa(activa)
                .build();
    }
}