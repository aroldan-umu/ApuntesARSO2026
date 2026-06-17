package segundum.repositorio;

import java.util.List;

import repositorio.RepositorioException;
import repositorio.RepositorioString;
import segundum.modelo.Producto;

public interface RepositorioProductosAdHoc extends RepositorioString<Producto> {

	 List<Producto> getByMonth(int mes, int anio) throws RepositorioException;
	 
	 List<Producto> getByFilters(String categoriaId, String descripcion, String estado, String precio) throws RepositorioException;
}
