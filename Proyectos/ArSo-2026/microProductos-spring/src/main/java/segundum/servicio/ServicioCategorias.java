package segundum.servicio;

import java.io.File;
import java.util.List;
import java.util.Optional;

import repositorio.EntidadNoEncontrada;
import segundum.modelo.Categoria;
import segundum.repositorio.RepositorioCategorias;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional
public class ServicioCategorias implements IServicioCategorias {

	private RepositorioCategorias repositorio;

	@Autowired
	public ServicioCategorias(RepositorioCategorias repositorio) {
		this.repositorio = repositorio;
	}
	
	@Override
	public String crearJerarquia(String fichero) {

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
						
		Optional<Categoria> categoriaEnRepositorio = repositorio.findById(String.valueOf(categoria.getId()));
		if(categoriaEnRepositorio.isPresent() == true)
			return categoriaEnRepositorio.get().getId();	
		else
			return repositorio.save(categoria).getId();
	}


	@Override
	public String modificarCategoria(String id, String descripcion) throws EntidadNoEncontrada {

		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id: no debe ser nulo ni vacio");
		}
		
		Optional<Categoria> categoria = repositorio.findById(id);
		if (categoria.isPresent() == false)
			throw new EntidadNoEncontrada("No se ha podido recuperar la categoría del repositorio");
		
		Categoria categoriaRepo = categoria.get();
		
		categoriaRepo.setDescripcion(descripcion);	
		return repositorio.save(categoriaRepo).getId();
	}

	@Override
	public List<Categoria> getCategoriasRaiz() {
		
		return repositorio.getCategoriasRaiz();
	}

	@Override
	public List<Categoria> getSubcategorias(String id) throws EntidadNoEncontrada {
		
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id: no debe ser nulo ni vacio");
		}
		
		Optional<Categoria> categoria = repositorio.findById(id);		
		if (categoria.isPresent() == false)
			throw new EntidadNoEncontrada("No se ha podido recuperar la categoría del repositorio");
		
		return categoria.get().getSubcategorias();
	}
	
	@Override
	public Categoria obtenerCategoria(String categoriaId) throws EntidadNoEncontrada {
		Optional<Categoria> categoria = repositorio.findById(categoriaId);
		if (categoria.isPresent() == false)
			throw new EntidadNoEncontrada("El identificador de la categoría no existe en el repositorio");
		
		return categoria.get();
	}
}
