package segundum.repositorio;

import java.util.List;

import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.PagingAndSortingRepository;

import segundum.modelo.Producto;

@NoRepositoryBean
public interface RepositorioProductos extends PagingAndSortingRepository<Producto, String> {

	List<Producto> findByMesAndAnyo(int mes, int anyo);
	List<Producto> findByFilters(String categoriaId, String descripcion, String estado, String precio);
}
