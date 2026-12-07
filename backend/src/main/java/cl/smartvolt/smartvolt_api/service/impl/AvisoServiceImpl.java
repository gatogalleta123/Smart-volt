package cl.smartvolt.smartvolt_api.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.smartvolt.smartvolt_api.dto.AvisoResponse;
import cl.smartvolt.smartvolt_api.dto.CrearAvisoRequest;
import cl.smartvolt.smartvolt_api.model.AvisoFaena;
import cl.smartvolt.smartvolt_api.model.AvisoLectura;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.repository.AvisoFaenaRepository;
import cl.smartvolt.smartvolt_api.repository.AvisoLecturaRepository;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.AvisoService;

import java.util.List;
import java.util.Set;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AvisoServiceImpl implements AvisoService {

    private final AvisoFaenaRepository avisoRepository;
    private final AvisoLecturaRepository lecturaRepository;
    private final FaenaRepository faenaRepository;
    private final TrabajadorRepository trabajadorRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AvisoResponse> obtenerAvisosPorFaena(Long faenaId, Long trabajadorId) {
        List<AvisoFaena> avisos = avisoRepository.findByFaenaIdOrderByCreadoEnDesc(faenaId);
        if (avisos.isEmpty()) {
            return List.of();
        }
        Set<Long> leidos = lecturaRepository.findByAvisoIdInAndTrabajadorId(
                avisos.stream().map(AvisoFaena::getId).toList(), trabajadorId).stream()
                .map(l -> l.getAviso().getId()).collect(Collectors.toSet());
        return avisos
                .stream()
                .map(a -> mapToResponse(a, leidos.contains(a.getId())))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AvisoResponse crearAviso(CrearAvisoRequest request, Long autorId) {
        Faena faena = faenaRepository.findById(request.getFaenaId())
                .orElseThrow(() -> new IllegalArgumentException("Faena no encontrada con ID: " + request.getFaenaId()));
        Trabajador autor = trabajadorRepository.findById(autorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + autorId));

        AvisoFaena aviso = AvisoFaena.builder()
                .faena(faena)
                .titulo(request.getTitulo())
                .mensaje(request.getMensaje())
                .categoria(request.getCategoria())
                .autorNombre(autor.getNombreCompleto())
                .leido(false)
                .build();

        return mapToResponse(avisoRepository.save(aviso), false);
    }

    @Override @Transactional
    public void marcarLeido(Long avisoId, Long trabajadorId) {
        AvisoFaena aviso = avisoRepository.findById(avisoId)
                .orElseThrow(() -> new IllegalArgumentException("Aviso no encontrado con ID: " + avisoId));
        Trabajador trabajador = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + trabajadorId));
        if (!aviso.getFaena().getId().equals(trabajador.getFaena().getId())) {
            throw new org.springframework.security.access.AccessDeniedException("No tienes permisos para realizar esta acción.");
        }
        if (!lecturaRepository.existsByAvisoIdAndTrabajadorId(avisoId, trabajadorId)) {
            lecturaRepository.save(AvisoLectura.builder().aviso(aviso).trabajador(trabajador)
                    .leidoEn(LocalDateTime.now()).build());
        }
    }

    @Override @Transactional
    public int marcarTodosLeidos(Long faenaId, Long trabajadorId) {
        List<AvisoFaena> avisos = avisoRepository.findByFaenaIdOrderByCreadoEnDesc(faenaId);
        for (AvisoFaena aviso : avisos) marcarLeido(aviso.getId(), trabajadorId);
        return avisos.size();
    }

    private AvisoResponse mapToResponse(AvisoFaena a, boolean leido) {
        return AvisoResponse.builder()
                .id(a.getId())
                .faenaId(a.getFaena().getId())
                .titulo(a.getTitulo())
                .mensaje(a.getMensaje())
                .categoria(a.getCategoria())
                .autorNombre(a.getAutorNombre())
                .leido(leido)
                .creadoEn(a.getCreadoEn())
                .build();
    }
}
