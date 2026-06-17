package segundum.repositorio;

import java.util.List;

import repositorio.RepositorioException;
import repositorio.RepositorioString;

import segundum.modelo.Categoria;


/*
 * Esta interfaz extiende la definición genérica con operaciones *ad hoc* de consulta.
 * 
 * Es una interfaz concreta para una entidad (Categoria).
 */
public interface RepositorioCategoriasAdHoc extends RepositorioString<Categoria> {

	// public List<Categoria> getByIds(List<String> identifiers) throws RepositorioException;
	public List<Categoria> getCategoriasRaiz() throws RepositorioException;
	
}
