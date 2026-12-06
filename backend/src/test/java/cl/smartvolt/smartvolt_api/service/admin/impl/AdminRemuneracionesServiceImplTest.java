package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.ResumenRemuneracionesDTO;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminRemuneracionesServiceImplTest {

    private FaenaRepository faenaRepository;
    private TrabajadorRepository trabajadorRepository;
    private AdminRemuneracionesServiceImpl servicio;

    @BeforeEach
    void preparar() {
        faenaRepository = mock(FaenaRepository.class);
        trabajadorRepository = mock(TrabajadorRepository.class);
        servicio = new AdminRemuneracionesServiceImpl(faenaRepository, trabajadorRepository);
    }

    @Test
    void conservaCentavosEnDetalleYTotales() {
        Faena faena = Faena.builder().id(1L).build();
        Trabajador primero = Trabajador.builder()
                .nombreCompleto("Ana Pérez")
                .cargo("Técnica")
                .sueldoBruto(new BigDecimal("1234567.89"))
                .sueldoLiquido(new BigDecimal("1000000.45"))
                .build();
        Trabajador segundo = Trabajador.builder()
                .nombreCompleto("Luis Soto")
                .cargo("Operador")
                .sueldoBruto(new BigDecimal("2.11"))
                .sueldoLiquido(new BigDecimal("3.55"))
                .build();
        when(faenaRepository.findById(1L)).thenReturn(Optional.of(faena));
        when(trabajadorRepository.findByFaenaId(1L)).thenReturn(List.of(primero, segundo));

        ResumenRemuneracionesDTO respuesta = servicio.obtenerRemuneraciones(1L, "Diciembre 2026");

        assertEquals(new BigDecimal("1234570.00"), respuesta.getTotalBruto());
        assertEquals(new BigDecimal("1000004.00"), respuesta.getTotalLiquido());
        assertEquals(new BigDecimal("1234567.89"), respuesta.getDetalle().get(0).getBruto());
        assertEquals(new BigDecimal("1000000.45"), respuesta.getDetalle().get(0).getLiquido());
    }
}
