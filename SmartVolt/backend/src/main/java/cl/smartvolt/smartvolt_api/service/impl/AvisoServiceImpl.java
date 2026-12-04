package cl.smartvolt.smartvolt_api.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.smartvolt.smartvolt_api.dto.AvisoResponse;
import cl.smartvolt.smartvolt_api.dto.CrearAvisoRequest;
import cl.smartvolt.smartvolt_api.model.AvisoFaena;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.repository.AvisoFaenaRepository;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.service.AvisoService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AvisoServiceImpl implements AvisoService {

    private final AvisoFaenaRepository avisoRepository;
    private final FaenaRepository faenaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AvisoResponse> obtenerAvisosPorFaena(Long faenaId) {
        return avisoRepository.findByFaenaIdOrderByCreadoEnDesc(faenaId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AvisoResponse crearAviso(CrearAvisoRequest request) {
        Faena faena = faenaRepository.findById(request.getFaenaId())
                .orElseThrow(() -> new IllegalArgumentException("Faena no encontrada con ID: " + request.getFaenaId()));

        AvisoFaena aviso = AvisoFaena.builder()
                .faena(faena)
                .titulo(request.getTitulo())
                .mensaje(request.getMensaje())
                .categoria(request.getCategoria())
                .autorNombre(request.getAutorNombre())
                .leido(false)
                .build();

        AvisoFaena guardado = avisoRepository.save(aviso);
        return mapToResponse(guardado);
    }

    private AvisoResponse mapToResponse(AvisoFaena a) {
        return AvisoResponse.builder()
                .id(a.getId())
                .faenaId(a.getFaena().getId())
                .titulo(a.getTitulo())
                .mensaje(a.getMensaje())
                .categoria(a.getCategoria())
                .autorNombre(a.getAutorNombre())
                .leido(a.getLeido())
                .creadoEn(a.getCreadoEn())
                .build();
    }
}
