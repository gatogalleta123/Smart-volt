package cl.smartvolt.smartvolt_api.service.admin;

import cl.smartvolt.smartvolt_api.dto.admin.FormularioUsuarioDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UsuarioAdminDTO;
import cl.smartvolt.smartvolt_api.dto.admin.UsuarioCreadoAdminDTO;

import java.util.List;

public interface AdminUsuariosService {
    List<UsuarioAdminDTO> obtenerUsuarios();

    UsuarioAdminDTO obtenerUsuarioPorId(Long id);

    /** Crea la cuenta con una contraseña temporal aleatoria, que se devuelve una sola vez. */
    UsuarioCreadoAdminDTO crearUsuario(FormularioUsuarioDTO formulario);

    /** RUT y correo no se pueden modificar. actorId (del JWT) impide que alguien cambie su propio rol. */
    UsuarioAdminDTO actualizarUsuario(Long id, FormularioUsuarioDTO formulario, Long actorId);

    /** actorId (del JWT) impide que un administrador se desactive a sí mismo. */
    UsuarioAdminDTO cambiarEstadoUsuario(Long id, Boolean activo, Long actorId);
}