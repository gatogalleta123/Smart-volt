package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.FaenaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioFaenaDTO;
import cl.smartvolt.smartvolt_api.exception.FaenaConTrabajadoresException;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AuditoriaService;
import cl.smartvolt.smartvolt_api.service.admin.AdminFaenasService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminFaenasServiceImpl implements AdminFaenasService {

    private final FaenaRepository faenaRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final AuditoriaService auditoria;

    @Override
    @Transactional(readOnly = true)
    public List<FaenaAdminDTO> obtenerFaenas() {
        return faenaRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public FaenaAdminDTO obtenerFaenaPorId(Long id) {
        Faena f = faenaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Faena no encontrada con ID: " + id));
        return mapToDTO(f);
    }

    @Override
    @Transactional
    public FaenaAdminDTO crearFaena(FormularioFaenaDTO formulario) {
        validarNombreDisponible(null, formulario.getNombre());

        Faena nueva = Faena.builder()
                .nombre(formulario.getNombre())
                .direccion(formulario.getDireccion())
                .latCentro(formulario.getLatCentro())
                .lonCentro(formulario.getLonCentro())
                .radioMetros(formulario.getRadioMetros())
                .activa(formulario.getActiva())
                .build();

        Faena guardada = faenaRepository.save(nueva);

        auditoria.registrar(TipoEventoAuditoria.FAENA_CREADA, ResultadoAuditoria.OK,
                "faena:" + guardada.getId(),
                "radio=" + guardada.getRadioMetros() + " activa=" + guardada.getActiva());
        return mapToDTO(guardada);
    }

    @Override
    @Transactional
    public FaenaAdminDTO actualizarFaena(Long id, FormularioFaenaDTO formulario) {
        Faena f = faenaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Faena no encontrada con ID: " + id));
        validarNombreDisponible(id, formulario.getNombre());

        Double radioAnterior = f.getRadioMetros();
        Boolean activaAnterior = f.getActiva();

        f.setNombre(formulario.getNombre());
        f.setDireccion(formulario.getDireccion());
        f.setLatCentro(formulario.getLatCentro());
        f.setLonCentro(formulario.getLonCentro());
        f.setRadioMetros(formulario.getRadioMetros());
        f.setActiva(formulario.getActiva());

        Faena actualizada = faenaRepository.save(f);

        // El perímetro define qué marcas se validan: un cambio de radio o de estado debe quedar registrado
        auditoria.registrar(TipoEventoAuditoria.FAENA_ACTUALIZADA, ResultadoAuditoria.OK,
                "faena:" + id,
                "radio: " + radioAnterior + " -> " + actualizada.getRadioMetros()
                        + " activa: " + activaAnterior + " -> " + actualizada.getActiva());
        return mapToDTO(actualizada);
    }

    private void validarNombreDisponible(Long id, String nombre) {
        faenaRepository.findByNombre(nombre)
                .filter(existente -> !Objects.equals(existente.getId(), id))
                .ifPresent(existente -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una faena con ese nombre");
                });
    }

    @Override
    @Transactional
    public FaenaAdminDTO cambiarEstadoFaena(Long id, Boolean activa) {
        Faena f = faenaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Faena no encontrada con ID: " + id));

        // Regla de negocio: Si se desactiva (activa = false), se valida que no posea
        // trabajadores activos
        if (Boolean.FALSE.equals(activa)) {
            List<Trabajador> trabajadoresAsignados = trabajadorRepository.findByFaenaIdAndActivoTrue(id);
            if (!trabajadoresAsignados.isEmpty()) {
                throw new FaenaConTrabajadoresException(
                        "No es posible desactivar la faena '" + f.getNombre() + "' porque posee "
                                + trabajadoresAsignados.size() + " trabajador(es) activo(s) asignado(s).");
            }
        }

        Boolean anterior = f.getActiva();
        f.setActiva(activa);
        Faena actualizada = faenaRepository.save(f);

        auditoria.registrar(TipoEventoAuditoria.FAENA_ESTADO, ResultadoAuditoria.OK,
                "faena:" + id, "activa: " + anterior + " -> " + activa);
        return mapToDTO(actualizada);
    }

    private FaenaAdminDTO mapToDTO(Faena f) {
        List<Trabajador> equipo = trabajadorRepository.findByFaenaIdAndActivoTrue(f.getId());

        return FaenaAdminDTO.builder()
                .id("F-" + f.getId())
                .nombre(f.getNombre())
                .direccion(f.getDireccion())
                .latCentro(f.getLatCentro())
                .lonCentro(f.getLonCentro())
                .radioMetros(f.getRadioMetros())
                .supervisor("Andrés Morales")
                .trabajadoresAsignados(equipo.size())
                .activa(f.getActiva())
                .build();
    }
}