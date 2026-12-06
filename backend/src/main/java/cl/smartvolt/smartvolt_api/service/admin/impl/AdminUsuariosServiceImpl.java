package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.FormularioUsuarioDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UsuarioAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UsuarioCreadoAdminDTO;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.security.GeneradorPasswordTemporal;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import cl.smartvolt.smartvolt_api.service.admin.AdminUsuariosService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import cl.smartvolt.smartvolt_api.service.RefreshTokenService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminUsuariosServiceImpl implements AdminUsuariosService {

    private final TrabajadorRepository trabajadorRepository;
    private final FaenaRepository faenaRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoria;
    private final RefreshTokenService refreshTokenService;

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioAdminDTO> obtenerUsuarios() {
        return trabajadorRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioAdminDTO obtenerUsuarioPorId(Long id) {
        return mapToDTO(buscar(id));
    }

    @Override
    @Transactional
    public UsuarioCreadoAdminDTO crearUsuario(FormularioUsuarioDTO formulario) {
        String correo = formulario.getCorreo().trim().toLowerCase(Locale.ROOT);
        String rut = formulario.getRut().trim();

        // Mensajes claros antes de llegar a la restricción UNIQUE (que sigue siendo la
        // defensa final)
        if (trabajadorRepository.findByCorreo(correo).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo.");
        }
        if (trabajadorRepository.findByRut(rut).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese RUT.");
        }

        Faena faena = resolverFaena(formulario.getFaena());
        if (!Boolean.TRUE.equals(faena.getActiva())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede asignar un usuario a una faena inactiva.");
        }

        // Contraseña temporal: en claro solo en esta respuesta; en la base, solo el
        // hash BCrypt
        String passwordTemporal = GeneradorPasswordTemporal.generar();

        Trabajador nuevo = Trabajador.builder()
                .rut(rut)
                .nombreCompleto(formulario.getNombre().trim())
                .correo(correo)
                .passwordHash(passwordEncoder.encode(passwordTemporal))
                .cargo(formulario.getCargo().trim())
                .rol(formulario.getRol() != null ? formulario.getRol() : RolUsuario.TRABAJADOR)
                .faena(faena)
                .activo(true)
                .sueldoBruto(BigDecimal.valueOf(850_000))
                .sueldoLiquido(BigDecimal.valueOf(700_000))
                .horasSemanales(45)
                .tipoContrato("INDEFINIDO")
                .build();

        Trabajador guardado = trabajadorRepository.save(nuevo);

        // Ni la contraseña ni su hash se registran en la auditoría
        auditoria.registrar(TipoEventoAuditoria.USUARIO_CREADO, ResultadoAuditoria.OK,
                "trabajador:" + guardado.getId(),
                "rol=" + guardado.getRol() + " faena=" + faena.getId());

        return UsuarioCreadoAdminDTO.builder()
                .id(guardado.getId().toString())
                .nombre(guardado.getNombreCompleto())
                .rut(guardado.getRut())
                .correo(guardado.getCorreo())
                .cargo(guardado.getCargo())
                .rol(guardado.getRol())
                .faena(faena.getNombre())
                .activo(guardado.getActivo())
                .passwordTemporal(passwordTemporal)
                .build();
    }

    @Override
    @Transactional
    public UsuarioAdminDTO actualizarUsuario(Long id, FormularioUsuarioDTO formulario, Long actorId) {
        Trabajador t = buscar(id);

        // RUT y correo son la identidad de la cuenta: no se editan (la app los muestra
        // bloqueados)
        if (!normalizarRut(formulario.getRut()).equals(normalizarRut(t.getRut()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El RUT no se puede modificar.");
        }
        if (!formulario.getCorreo().trim().equalsIgnoreCase(t.getCorreo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo no se puede modificar.");
        }

        RolUsuario rolAnterior = t.getRol();
        RolUsuario rolNuevo = formulario.getRol() != null ? formulario.getRol() : rolAnterior;

        // Evita quedarse sin privilegios por error o elevar los propios
        if (Objects.equals(id, actorId) && rolNuevo != rolAnterior) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes cambiar tu propio rol.");
        }

        Faena faena = resolverFaena(formulario.getFaena());
        boolean cambiaFaena = !faena.equals(t.getFaena());
        if (cambiaFaena && !Boolean.TRUE.equals(faena.getActiva())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede asignar un usuario a una faena inactiva.");
        }

        t.setNombreCompleto(formulario.getNombre().trim());
        t.setCargo(formulario.getCargo().trim());
        t.setRol(rolNuevo);
        t.setFaena(faena);

        Trabajador actualizado = trabajadorRepository.save(t);

        // Un cambio de rol es el dato más sensible: queda explícito en el detalle
        auditoria.registrar(TipoEventoAuditoria.USUARIO_ACTUALIZADO, ResultadoAuditoria.OK,
                "trabajador:" + id,
                "rol: " + rolAnterior + " -> " + actualizado.getRol()
                        + " faena=" + faena.getId());
        return mapToDTO(actualizado);
    }

    @Override
    @Transactional
    public UsuarioAdminDTO cambiarEstadoUsuario(Long id, Boolean activo, Long actorId) {
        Trabajador t = buscar(id);

        if (Boolean.FALSE.equals(activo) && Objects.equals(id, actorId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes desactivar tu propia cuenta.");
        }

        Boolean anterior = t.getActivo();
        t.setActivo(activo);
        Trabajador actualizado = trabajadorRepository.save(t);

        // Al desactivar, se cierran de inmediato todas sus sesiones (misma transacción)
        int tokensRevocados = Boolean.FALSE.equals(activo)
                ? refreshTokenService.revocarTodosDelUsuario(id)
                : 0;

        auditoria.registrar(TipoEventoAuditoria.USUARIO_ESTADO, ResultadoAuditoria.OK,
                "trabajador:" + id,
                "activo: " + anterior + " -> " + activo
                        + (tokensRevocados > 0 ? " tokensRevocados=" + tokensRevocados : ""));
        return mapToDTO(actualizado);
    }

    // ---------- Utilidades ----------

    private Trabajador buscar(Long id) {
        return trabajadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));
    }

    /**
     * La faena es obligatoria y debe existir: nunca se asigna otra "por defecto".
     */
    private Faena resolverFaena(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una faena.");
        }
        return faenaRepository.findByNombre(nombre.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La faena seleccionada no existe."));
    }

    /** "11.111.111-1" y "11111111-1" se consideran el mismo RUT. */
    private static String normalizarRut(String rut) {
        return rut == null ? "" : rut.replaceAll("[.\\-\\s]", "").toUpperCase(Locale.ROOT);
    }

    private UsuarioAdminDTO mapToDTO(Trabajador t) {
        return UsuarioAdminDTO.builder()
                .id(t.getId().toString())
                .nombre(t.getNombreCompleto())
                .rut(t.getRut())
                .correo(t.getCorreo())
                .cargo(t.getCargo())
                .rol(t.getRol())
                .faena(t.getFaena() != null ? t.getFaena().getNombre() : "Sin Faena")
                .activo(t.getActivo())
                .build();
    }
}