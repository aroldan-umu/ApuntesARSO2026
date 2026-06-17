package segundum.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import segundum.modelo.Categoria;

@Repository
public interface RepositorioCategoriasJPA extends RepositorioCategorias, JpaRepository<Categoria, String> {
	
	@Query(" SELECT c "
			+ " FROM Categoria c "
			+ " WHERE c.id NOT IN ( "
			+ "  SELECT s.id "
			+ "  FROM Categoria cc "
			+ "  INNER JOIN cc.subcategorias s "
			+ " ) ")
	public List<Categoria> getCategoriasRaiz();

}
