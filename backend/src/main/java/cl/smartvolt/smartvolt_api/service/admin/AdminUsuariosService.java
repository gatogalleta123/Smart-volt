package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.FormularioUsuarioDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UsuarioAdminDTO;

import java.util.List;

public interface AdminUsuariosService {
    List<UsuarioAdminDTO> obtenerUsuarios();

    UsuarioAdminDTO obtenerUsuarioPorId(Long id);

    UsuarioAdminDTO crearUsuario(FormularioUsuarioDTO formulario);

    UsuarioAdminDTO actualizarUsuario(Long id, FormularioUsuarioDTO formulario);

    UsuarioAdminDTO cambiarEstadoUsuario(Long id, Boolean activo);
}
