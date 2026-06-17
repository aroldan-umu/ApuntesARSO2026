package segundum.repositorio;

import segundum.modelo.Categoria;
import repositorio.RepositorioJPA;

public class RepositorioCategoriasJPA extends RepositorioJPA<Categoria> {

	@Override
	public Class<Categoria> getClase() {
		return Categoria.class;
	}
}
