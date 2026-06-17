package segundum.mapper;

import segundum.modelo.Usuario;
import segundum.rest.dto.UsuarioDTO;

public class UsuarioMapper {

	private UsuarioMapper() {}	// Evitamos que se pueda instanciar
	
	public static UsuarioDTO toDTO(Usuario usuario) {
		return new UsuarioDTO(usuario.getId()
							, usuario.getEmail()
							, usuario.getNombre()
							, usuario.getApellidos()
							, usuario.getFechaNacimiento().toString()
							, usuario.getTelefono());
	}
}
