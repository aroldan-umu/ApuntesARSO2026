package segundum.repositorio;

import repositorio.RepositorioException;
import repositorio.RepositorioString;

import segundum.modelo.Usuario;


/*
 * Esta interfaz extiende la definición genérica con operaciones *ad hoc* de consulta.
 * 
 * Es una interfaz concreta para una entidad (Usuario).
 */
public interface RepositorioUsuariosAdHoc extends RepositorioString<Usuario> {

	// public List<Usuario> getByIds(List<String> identifiers) throws RepositorioException;
	public Usuario getByEmail(String email) throws RepositorioException;
	
}
