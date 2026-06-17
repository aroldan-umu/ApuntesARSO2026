package segundum.repositorio;

import java.util.List;

import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.PagingAndSortingRepository;

import segundum.modelo.Categoria;

@NoRepositoryBean
public interface RepositorioCategorias extends PagingAndSortingRepository<Categoria, String> {
	
	List<Categoria> getCategoriasRaiz();
}
