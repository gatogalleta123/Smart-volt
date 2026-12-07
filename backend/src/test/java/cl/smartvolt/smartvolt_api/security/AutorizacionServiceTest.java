package cl.smartvolt.smartvolt_api.security;

import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Incidencia;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.repository.IncidenciaRepository;
import cl.smartvolt.smartvolt_api.repository.MarcaAsistenciaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AutorizacionServiceTest {

    private static final long FAENA_A = 1L;
    private static final long FAENA_B = 2L;

    private TrabajadorRepository trabajadorRepository;
    private MarcaAsistenciaRepository marcaRepository;
    private IncidenciaRepository incidenciaRepository;
    private AutorizacionService servicio;

    @BeforeEach
    void preparar() {
        trabajadorRepository = mock(TrabajadorRepository.class);
        marcaRepository = mock(MarcaAsistenciaRepository.class);
        incidenciaRepository = mock(IncidenciaRepository.class);
        servicio = new AutorizacionService(trabajadorRepository, marcaRepository, incidenciaRepository);
    }

    private static Authentication auth(RolUsuario rol, long trabajadorId, long faenaId) {
        TokenClaims claims = new TokenClaims(trabajadorId, rol, faenaId, "jti", Instant.now().plusSeconds(900));
        return UsernamePasswordAuthenticationToken.authenticated(
                claims, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol.name())));
    }

    private static Trabajador trabajador(long id, long faenaId) {
        return Trabajador.builder().id(id).faena(Faena.builder().id(faenaId).build()).build();
    }

    // ---------- Sin identidad ----------

    @Test
    void sinAutenticacionOConPrincipalAjenoSiempreDeniega() {
        Authentication ajeno = UsernamePasswordAuthenticationToken.authenticated("texto", null, List.of());

        assertFalse(servicio.puedeAccederFaena(null, FAENA_A));
        assertFalse(servicio.puedeAccederFaena(ajeno, FAENA_A));
        assertFalse(servicio.puedeVerTrabajador(ajeno, 1L));
        assertFalse(servicio.puedeVerMarca(ajeno, "m1"));
        assertFalse(servicio.puedeResolverIncidencia(ajeno, 1L));
    }

    // ---------- Faena ----------

    @Test
    void faena_administradorAccedeATodasLasFaenas() {
        assertTrue(servicio.puedeAccederFaena(auth(RolUsuario.ADMINISTRADOR, 1, FAENA_A), FAENA_B));
    }

    @Test
    void faena_supervisorYTrabajadorSoloAccedenALaSuya() {
        for (RolUsuario rol : List.of(RolUsuario.SUPERVISOR, RolUsuario.TRABAJADOR)) {
            assertTrue(servicio.puedeAccederFaena(auth(rol, 5, FAENA_A), FAENA_A));
            assertFalse(servicio.puedeAccederFaena(auth(rol, 5, FAENA_A), FAENA_B));
        }
    }

    // ---------- Ver trabajador ----------

    @Test
    void trabajador_unoMismoPuedeVerseSinConsultarLaBase() {
        assertTrue(servicio.puedeVerTrabajador(auth(RolUsuario.TRABAJADOR, 10, FAENA_A), 10L));
        verifyNoInteractions(trabajadorRepository);
    }

    @Test
    void trabajador_noPuedeVerAOtroTrabajadorAunqueSeaDeSuFaena() {
        assertFalse(servicio.puedeVerTrabajador(auth(RolUsuario.TRABAJADOR, 10, FAENA_A), 11L));
        verifyNoInteractions(trabajadorRepository);
    }

    @Test
    void trabajador_administradorPuedeVerACualquiera() {
        assertTrue(servicio.puedeVerTrabajador(auth(RolUsuario.ADMINISTRADOR, 1, FAENA_A), 99L));
    }

    @Test
    void trabajador_supervisorVeSoloAQuienesSonDeSuFaena() {
        when(trabajadorRepository.findById(20L)).thenReturn(Optional.of(trabajador(20, FAENA_A)));
        when(trabajadorRepository.findById(30L)).thenReturn(Optional.of(trabajador(30, FAENA_B)));
        Authentication supervisor = auth(RolUsuario.SUPERVISOR, 5, FAENA_A);

        assertTrue(servicio.puedeVerTrabajador(supervisor, 20L));
        assertFalse(servicio.puedeVerTrabajador(supervisor, 30L));
    }

    @Test
    void trabajador_inexistenteDevuelveFalseParaNoRevelarQueIdsExisten() {
        when(trabajadorRepository.findById(404L)).thenReturn(Optional.empty());

        assertFalse(servicio.puedeVerTrabajador(auth(RolUsuario.SUPERVISOR, 5, FAENA_A), 404L));
    }

    // ---------- Ver marca ----------

    @Test
    void marca_duenoSupervisorDeSuFaenaYAdminPuedenVerla() {
        MarcaAsistencia marca = MarcaAsistencia.builder().id("m1").trabajador(trabajador(20, FAENA_A)).build();
        when(marcaRepository.findById("m1")).thenReturn(Optional.of(marca));

        assertTrue(servicio.puedeVerMarca(auth(RolUsuario.TRABAJADOR, 20, FAENA_A), "m1"));
        assertTrue(servicio.puedeVerMarca(auth(RolUsuario.SUPERVISOR, 5, FAENA_A), "m1"));
        assertTrue(servicio.puedeVerMarca(auth(RolUsuario.ADMINISTRADOR, 1, FAENA_B), "m1"));
    }

    @Test
    void marca_otroTrabajadorOSupervisorDeOtraFaenaNoPuedenVerla() {
        MarcaAsistencia marca = MarcaAsistencia.builder().id("m1").trabajador(trabajador(20, FAENA_A)).build();
        when(marcaRepository.findById("m1")).thenReturn(Optional.of(marca));

        assertFalse(servicio.puedeVerMarca(auth(RolUsuario.TRABAJADOR, 21, FAENA_A), "m1"));
        assertFalse(servicio.puedeVerMarca(auth(RolUsuario.SUPERVISOR, 6, FAENA_B), "m1"));
    }

    @Test
    void marca_inexistenteDeniega() {
        when(marcaRepository.findById("nope")).thenReturn(Optional.empty());

        assertFalse(servicio.puedeVerMarca(auth(RolUsuario.ADMINISTRADOR, 1, FAENA_A), "nope"));
    }

    // ---------- Resolver incidencia ----------

    @Test
    void incidencia_trabajadorNuncaPuedeResolver() {
        assertFalse(servicio.puedeResolverIncidencia(auth(RolUsuario.TRABAJADOR, 20, FAENA_A), 1L));
        verifyNoInteractions(incidenciaRepository);
    }

    @Test
    void incidencia_supervisorSoloResuelveLasDeSuFaena() {
        Incidencia propia = Incidencia.builder().id(1L).trabajador(trabajador(20, FAENA_A)).build();
        Incidencia ajena = Incidencia.builder().id(2L).trabajador(trabajador(30, FAENA_B)).build();
        when(incidenciaRepository.findById(1L)).thenReturn(Optional.of(propia));
        when(incidenciaRepository.findById(2L)).thenReturn(Optional.of(ajena));
        Authentication supervisor = auth(RolUsuario.SUPERVISOR, 5, FAENA_A);

        assertTrue(servicio.puedeResolverIncidencia(supervisor, 1L));
        assertFalse(servicio.puedeResolverIncidencia(supervisor, 2L));
    }

    @Test
    void incidencia_administradorResuelveCualquieraPeroLaInexistenteDeniega() {
        Incidencia ajena = Incidencia.builder().id(2L).trabajador(trabajador(30, FAENA_B)).build();
        when(incidenciaRepository.findById(2L)).thenReturn(Optional.of(ajena));
        when(incidenciaRepository.findById(404L)).thenReturn(Optional.empty());
        Authentication admin = auth(RolUsuario.ADMINISTRADOR, 1, FAENA_A);

        assertTrue(servicio.puedeResolverIncidencia(admin, 2L));
        assertFalse(servicio.puedeResolverIncidencia(admin, 404L));
    }
}