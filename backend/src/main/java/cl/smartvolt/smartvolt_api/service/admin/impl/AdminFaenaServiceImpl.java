package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.FaenaAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioFaenaDTO;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.admin.AdminFaenaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AdminFaenaServiceImpl implements AdminFaenaService {

    private final FaenaRepository faenaRepository;
    private final TrabajadorRepository trabajadorRepository;

    @Override
    @Transactional(readOnly = true)
    public List<FaenaAdminDTO> obtenerFaenas() {
        return faenaRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public FaenaAdminDTO crearFaena(FormularioFaenaDTO formulario) {
        validarNombreDisponible(null, formulario.getNombre());
        Faena faena = new Faena();
        aplicarFormulario(faena, formulario);
        return toDTO(faenaRepository.save(faena));
    }

    @Override
    @Transactional
    public FaenaAdminDTO actualizarFaena(Long faenaId, FormularioFaenaDTO formulario) {
        Faena faena = faenaRepository.findById(faenaId)
                .orElseThrow(() -> new IllegalArgumentException("Faena no encontrada con ID: " + faenaId));
        validarNombreDisponible(faenaId, formulario.getNombre());
        aplicarFormulario(faena, formulario);
        return toDTO(faenaRepository.save(faena));
    }

    private void validarNombreDisponible(Long faenaId, String nombre) {
        faenaRepository.findByNombre(nombre)
                .filter(existente -> !Objects.equals(existente.getId(), faenaId))
                .ifPresent(existente -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una faena con ese nombre");
                });
    }

    private void aplicarFormulario(Faena faena, FormularioFaenaDTO formulario) {
        faena.setNombre(formulario.getNombre());
        faena.setDireccion(formulario.getDireccion());
        faena.setLatCentro(formulario.getLatCentro());
        faena.setLonCentro(formulario.getLonCentro());
        faena.setRadioMetros(formulario.getRadioMetros());
        faena.setActiva(formulario.getActiva());
    }

    private FaenaAdminDTO toDTO(Faena faena) {
        List<Trabajador> trabajadores = trabajadorRepository.findByFaenaId(faena.getId());
        String supervisor = trabajadores.stream()
                .filter(trabajador -> trabajador.getRol() == RolUsuario.SUPERVISOR)
                .map(Trabajador::getNombreCompleto)
                .findFirst()
                .orElse(null);

        return FaenaAdminDTO.builder()
                .id("F-" + faena.getId())
                .nombre(faena.getNombre())
                .direccion(faena.getDireccion())
                .latCentro(faena.getLatCentro())
                .lonCentro(faena.getLonCentro())
                .radioMetros(faena.getRadioMetros())
                .supervisor(supervisor)
                .trabajadoresAsignados(trabajadores.size())
                .activa(faena.getActiva())
                .build();
    }
}
