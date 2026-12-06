package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.FormularioUsuarioDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UsuarioAdminDTO;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.admin.AdminUsuariosService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminUsuariosServiceImpl implements AdminUsuariosService {

    private final TrabajadorRepository trabajadorRepository;
    private final FaenaRepository faenaRepository;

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
        Trabajador t = trabajadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));
        return mapToDTO(t);
    }

    @Override
    @Transactional
    public UsuarioAdminDTO crearUsuario(FormularioUsuarioDTO formulario) {
        Faena faena = null;
        if (formulario.getFaena() != null && !formulario.getFaena().isBlank()) {
            faena = faenaRepository.findByNombre(formulario.getFaena())
                    .orElseGet(() -> faenaRepository.findAll().stream().findFirst().orElse(null));
        }

        Trabajador nuevo = Trabajador.builder()
                .rut(formulario.getRut())
                .nombreCompleto(formulario.getNombre())
                .correo(formulario.getCorreo())
                .cargo(formulario.getCargo())
                .rol(formulario.getRol() != null ? formulario.getRol() : RolUsuario.TRABAJADOR)
                .faena(faena)
                .activo(true)
                .sueldoBruto(BigDecimal.valueOf(850_000))
                .sueldoLiquido(BigDecimal.valueOf(700_000))
                .horasSemanales(45)
                .tipoContrato("INDEFINIDO")
                .build();

        Trabajador guardado = trabajadorRepository.save(nuevo);
        return mapToDTO(guardado);
    }

    @Override
    @Transactional
    public UsuarioAdminDTO actualizarUsuario(Long id, FormularioUsuarioDTO formulario) {
        Trabajador t = trabajadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));

        t.setNombreCompleto(formulario.getNombre());
        t.setRut(formulario.getRut());
        t.setCorreo(formulario.getCorreo());
        t.setCargo(formulario.getCargo());
        if (formulario.getRol() != null) {
            t.setRol(formulario.getRol());
        }

        if (formulario.getFaena() != null && !formulario.getFaena().isBlank()) {
            Faena faena = faenaRepository.findByNombre(formulario.getFaena())
                    .orElseGet(() -> faenaRepository.findAll().stream().findFirst().orElse(null));
            t.setFaena(faena);
        }

        Trabajador actualizado = trabajadorRepository.save(t);
        return mapToDTO(actualizado);
    }

    @Override
    @Transactional
    public UsuarioAdminDTO cambiarEstadoUsuario(Long id, Boolean activo) {
        Trabajador t = trabajadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));

        t.setActivo(activo);
        Trabajador actualizado = trabajadorRepository.save(t);
        return mapToDTO(actualizado);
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