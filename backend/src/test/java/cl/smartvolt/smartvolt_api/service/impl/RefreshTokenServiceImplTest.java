package cl.smartvolt.smartvolt_api.service.impl;

import cl.smartvolt.smartvolt_api.config.SesionProperties;
import cl.smartvolt.smartvolt_api.exception.TokenInvalidoException;
import cl.smartvolt.smartvolt_api.model.RefreshToken;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.repository.RefreshTokenRepository;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import cl.smartvolt.smartvolt_api.service.RefreshTokenService.ResultadoRotacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RefreshTokenServiceImplTest {

    private final Clock reloj = Clock.fixed(Instant.parse("2026-12-06T15:00:00Z"), ZoneId.of("America/Santiago"));
    private final LocalDateTime ahora = LocalDateTime.now(reloj);

    private RefreshTokenRepository repositorio;
    private AuditoriaService auditoria;
    private RefreshTokenServiceImpl servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(RefreshTokenRepository.class);
        auditoria = mock(AuditoriaService.class);
        servicio = new RefreshTokenServiceImpl(
                repositorio,
                new SesionProperties(Duration.ofDays(7), 5, 30, Duration.ofMinutes(15), Duration.ofMinutes(15)),
                reloj,
                auditoria);
    }

    private static Trabajador trabajador(boolean activo) {
        return Trabajador.builder().id(2L).rol(RolUsuario.TRABAJADOR).activo(activo).build();
    }

    private RefreshToken registro(String token, Trabajador dueno) {
        return RefreshToken.builder()
                .id(1L)
                .trabajador(dueno)
                .tokenHash(RefreshTokenServiceImpl.hash(token))
                .familiaId("fam-1")
                .creadoEn(ahora.minusHours(1))
                .expiraEn(ahora.plusDays(1))
                .build();
    }

    // ---------- emitir ----------

    @Test
    void emitirGuardaSoloElHashConVigenciaDeSieteDias() {
        String token = servicio.emitir(trabajador(true));

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repositorio).save(captor.capture());
        RefreshToken guardado = captor.getValue();

        assertEquals(43, token.length()); // 32 bytes en Base64 URL sin relleno
        assertEquals(RefreshTokenServiceImpl.hash(token), guardado.getTokenHash());
        assertNotEquals(token, guardado.getTokenHash());
        assertEquals(ahora.plusDays(7), guardado.getExpiraEn());
        assertEquals(ahora, guardado.getCreadoEn());
    }

    @Test
    void cadaSesionNuevaRecibeUnaFamiliaYUnTokenDistintos() {
        String a = servicio.emitir(trabajador(true));
        String b = servicio.emitir(trabajador(true));

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repositorio, org.mockito.Mockito.times(2)).save(captor.capture());

        assertNotEquals(a, b);
        assertNotEquals(captor.getAllValues().get(0).getFamiliaId(), captor.getAllValues().get(1).getFamiliaId());
    }

    // ---------- rotar ----------

    @Test
    void rotarRevocaElTokenUsadoYEmiteOtroEnLaMismaFamilia() {
        Trabajador dueno = trabajador(true);
        RefreshToken actual = registro("viejo", dueno);
        when(repositorio.buscarParaRotar(RefreshTokenServiceImpl.hash("viejo"))).thenReturn(Optional.of(actual));

        ResultadoRotacion resultado = servicio.rotar("viejo");

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repositorio).save(captor.capture());
        assertEquals(ahora, actual.getRevocadoEn());
        assertSame(dueno, resultado.trabajador());
        assertNotEquals("viejo", resultado.refreshToken());
        assertEquals("fam-1", captor.getValue().getFamiliaId());
        assertEquals(RefreshTokenServiceImpl.hash(resultado.refreshToken()), captor.getValue().getTokenHash());
    }

    @Test
    void rotarUnTokenInexistenteFallaSinGuardarNada() {
        when(repositorio.buscarParaRotar(anyString())).thenReturn(Optional.empty());

        assertThrows(TokenInvalidoException.class, () -> servicio.rotar("falso"));

        verify(repositorio, never()).save(any());
        verify(repositorio, never()).revocarFamilia(anyString(), any());
    }

    @Test
    void reutilizarUnTokenYaRevocadoCierraTodaLaSesionYAudita() {
        RefreshToken usado = registro("usado", trabajador(true));
        usado.setRevocadoEn(ahora.minusMinutes(5));
        when(repositorio.buscarParaRotar(RefreshTokenServiceImpl.hash("usado"))).thenReturn(Optional.of(usado));

        assertThrows(TokenInvalidoException.class, () -> servicio.rotar("usado"));

        verify(repositorio).revocarFamilia("fam-1", ahora);
        verify(repositorio, never()).save(any());
        verify(auditoria).registrarComo(
                eq(TipoEventoAuditoria.REFRESH_REUTILIZADO), eq(ResultadoAuditoria.FALLO),
                eq(2L), eq(RolUsuario.TRABAJADOR), eq("familia:fam-1"), anyString());
    }

    @Test
    void rotarUnTokenExpiradoRevocaLaFamiliaYFalla() {
        RefreshToken vencido = registro("vencido", trabajador(true));
        vencido.setExpiraEn(ahora.minusSeconds(1));
        when(repositorio.buscarParaRotar(RefreshTokenServiceImpl.hash("vencido"))).thenReturn(Optional.of(vencido));

        assertThrows(TokenInvalidoException.class, () -> servicio.rotar("vencido"));

        verify(repositorio).revocarFamilia("fam-1", ahora);
        verify(repositorio, never()).save(any());
    }

    @Test
    void rotarConCuentaDesactivadaRevocaLaFamiliaYFalla() {
        RefreshToken token = registro("t", trabajador(false));
        when(repositorio.buscarParaRotar(RefreshTokenServiceImpl.hash("t"))).thenReturn(Optional.of(token));

        assertThrows(TokenInvalidoException.class, () -> servicio.rotar("t"));

        verify(repositorio).revocarFamilia("fam-1", ahora);
        verify(repositorio, never()).save(any());
    }

    @Test
    void todosLosFallosDeRotacionUsanElMismoMensaje() {
        when(repositorio.buscarParaRotar(anyString())).thenReturn(Optional.empty());
        String inexistente = assertThrows(TokenInvalidoException.class, () -> servicio.rotar("x")).getMessage();

        RefreshToken usado = registro("u", trabajador(true));
        usado.setRevocadoEn(ahora);
        when(repositorio.buscarParaRotar(RefreshTokenServiceImpl.hash("u"))).thenReturn(Optional.of(usado));
        String reutilizado = assertThrows(TokenInvalidoException.class, () -> servicio.rotar("u")).getMessage();

        assertEquals(inexistente, reutilizado);
    }

    // ---------- revocar / purgar ----------

    @Test
    void revocarCierraLaFamiliaDelToken() {
        when(repositorio.findByTokenHash(RefreshTokenServiceImpl.hash("t")))
                .thenReturn(Optional.of(registro("t", trabajador(true))));

        servicio.revocar("t");

        verify(repositorio).revocarFamilia("fam-1", ahora);
    }

    @Test
    void revocarUnTokenInexistenteNoFalla() {
        when(repositorio.findByTokenHash(anyString())).thenReturn(Optional.empty());

        servicio.revocar("nada");

        verify(repositorio, never()).revocarFamilia(anyString(), any());
    }

    @Test
    void revocarTodosDelUsuarioDelegaYDevuelveLaCantidad() {
        when(repositorio.revocarTodosDelUsuario(2L, ahora)).thenReturn(3);

        assertEquals(3, servicio.revocarTodosDelUsuario(2L));
    }

    @Test
    void purgarEliminaLosVencidosConUnDiaDeMargen() {
        when(repositorio.eliminarExpirados(ahora.minusDays(1))).thenReturn(4);

        assertEquals(4, servicio.purgarExpirados());
    }
}