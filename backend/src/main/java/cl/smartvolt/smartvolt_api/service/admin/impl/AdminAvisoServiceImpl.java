package cl.smartvolt.smartvolt_api.service.admin.impl;

import cl.smartvolt.smartvolt_api.dto.admin.AvisoAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.FormularioAvisoDTO;
import cl.smartvolt.smartvolt_api.model.AvisoFaena;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.Trabajador;
import cl.smartvolt.smartvolt_api.model.enums.CategoriaAviso;
import cl.smartvolt.smartvolt_api.repository.AvisoFaenaRepository;
import cl.smartvolt.smartvolt_api.repository.FaenaRepository;
import cl.smartvolt.smartvolt_api.repository.TrabajadorRepository;
import cl.smartvolt.smartvolt_api.service.admin.AdminAvisoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminAvisoServiceImpl implements AdminAvisoService {

    private final AvisoFaenaRepository avisoRepository;
    private final FaenaRepository faenaRepository;
    private final TrabajadorRepository trabajadorRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AvisoAdminDTO> obtenerAvisos(Long faenaId) {
        return avisoRepository.findByFaenaIdOrderByCreadoEnDesc(faenaId).stream()
                .map(a -> AvisoAdminDTO.builder()
                        .id("A-" + a.getId())
                        .titulo(a.getTitulo())
                        .mensaje(a.getMensaje())
                        .autor(a.getAutorNombre())
                        .cuando("Hoy, " + a.getCreadoEn().toLocalTime().toString().substring(0, 5))
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AvisoAdminDTO enviarAviso(FormularioAvisoDTO formulario, Long autorId) {
        Trabajador autor = trabajadorRepository.findById(autorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + autorId));

        Faena faena = faenaRepository.findByNombre(formulario.getDestinatario())
                .orElseGet(() -> faenaRepository.findAll().stream().findFirst().orElseThrow());

        AvisoFaena aviso = AvisoFaena.builder()
                .faena(faena)
                .titulo(formulario.getTitulo())
                .mensaje(formulario.getMensaje())
                .categoria(CategoriaAviso.GENERAL)
                .autorNombre(autor.getNombreCompleto())   // identidad real, no la enviada por el cliente
                .leido(false)
                .build();

        AvisoFaena guardado = avisoRepository.save(aviso);

        return AvisoAdminDTO.builder()
                .id("A-" + guardado.getId())
                .titulo(guardado.getTitulo())
                .mensaje(guardado.getMensaje())
                .autor(guardado.getAutorNombre())
                .cuando("Hoy, " + guardado.getCreadoEn().toLocalTime().toString().substring(0, 5))
                .build();
    }
}