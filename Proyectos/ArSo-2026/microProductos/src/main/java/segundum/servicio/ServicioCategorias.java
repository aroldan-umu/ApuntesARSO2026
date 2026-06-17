package segundum.servicio;

import java.io.File;
import java.util.List;

import repositorio.EntidadNoEncontrada;
import repositorio.FactoriaRepositorios;
import repositorio.RepositorioException;
import segundum.modelo.Categoria;
import segundum.repositorio.RepositorioCategoriasAdHoc;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;


public class ServicioCategorias implements IServicioCategorias {

	private RepositorioCategoriasAdHoc repositorio = FactoriaRepositorios.getRepositorio(Categoria.class);

	@Override
	public String crearJerarquia(String fichero) throws RepositorioException {

		if (fichero == null || fichero.isBlank()) {
            throw new IllegalArgumentException("Ruta de fichero XML no válida");
        }
		
		File file = new File(fichero);	
		if (!file.isFile()) {
            throw new IllegalArgumentException("No existe el fichero: " + file.getAbsolutePath());
        }
		
		Categoria categoria;
		try {
			JAXBContext contexto = JAXBContext.newInstance(Categoria.class);
			Unmarshaller unmarshaller = contexto.createUnmarshaller();
			categoria = (Categoria) unmarshaller.unmarshal(file);	
		} catch (JAXBException e) {
			throw new IllegalArgumentException("Error al leer el fichero XML");
		}	
						
		try {
			Categoria categoriaEnRepositorio = repositorio.getById(String.valueOf(categoria.getId()));
			return String.valueOf(categoriaEnRepositorio.getId());
		} catch (EntidadNoEncontrada e) {
			// Quizás podríamos hacer esto con un Optional en lugar de con una excepción
			return repositorio.add(categoria);	// puede enviar también un RepositorioException
		} catch (RepositorioException e) {
			throw new RepositorioException("La categoría no ha podido incluirse en la base de datos");
		}
	}


	@Override
	public String modificarCategoria(String id, String descripcion) throws RepositorioException, EntidadNoEncontrada {

		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id: no debe ser nulo ni vacio");
		}
		
		Categoria categoria = repositorio.getById(id);
		categoria.setDescripcion(descripcion);
		
		repositorio.update(categoria);	//hace merge entre la instancia modificada y la recuperada de la base de datos
		
		return categoria.getId();
	}

	@Override
	public List<Categoria> getCategoriasRaiz() throws RepositorioException {
		
		try {
			return repositorio.getCategoriasRaiz();
		} catch (RepositorioException e) {
			throw new RepositorioException("No se han podido recuperar las categorías raiz del repositorio");
		}
	}

	@Override
	public List<Categoria> getSubcategorias(String id) throws RepositorioException, EntidadNoEncontrada {
		
		Categoria categoria;	
		try {
			categoria = repositorio.getById(id);			
		} catch (RepositorioException | EntidadNoEncontrada e) {
			throw new RepositorioException("No se ha podido recuperar la categoría del repositorio");
		}
		
		return categoria.getSubcategorias();
	}
}
