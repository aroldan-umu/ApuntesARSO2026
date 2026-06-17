package RoldanMartinezAlvaro_SpringBoot.servicio;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import RoldanMartinezAlvaro_SpringBoot.excepciones.EntidadNoEncontrada;


@Service
@Transactional
public class ServicioDirectorio implements IServicioDirectorio {

	@Value("${servicio.directorio.ruta}")	// leemos la propiedad de application.properties
	private String rutaDirectorio;
	
	
	public ResumenItem crearFichero(String nombre, String contenido) throws IOException {
		
	/* esto se hace con las validaciones de DTO 
		if (nombre == null || nombre.isEmpty())
			throw new IllegalArgumentException("nombre: no debe ser nulo ni vacio");
	
		if (contenido == null || contenido.isEmpty())
			throw new IllegalArgumentException("contenido: no debe ser nulo ni vacio");
	*/
		
		Path fichero = Files.writeString(Paths.get(rutaDirectorio + "/" + nombre), contenido);
		
		String rutaCompleta = fichero.toAbsolutePath().toString();

		BasicFileAttributes attrs = Files.readAttributes(fichero, BasicFileAttributes.class);
		boolean esFichero = attrs.isRegularFile();
		long tamano = attrs.size();
		
		return new ResumenItem(nombre, rutaCompleta, esFichero, tamano);
	}
	
	public List<ResumenItem> obtenerListado() throws IOException {
		
		List<ResumenItem> listado = new ArrayList<>();
				
		try (DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get(rutaDirectorio))) {
			for (Path elem: stream) {
				BasicFileAttributes attrs = Files.readAttributes(elem, BasicFileAttributes.class);
				// Nombre, ruta completa, ¿es fichero?, tamaño
				String nombre = elem.getFileName().toString();
				String rutaCompleta = elem.toAbsolutePath().toString();
				boolean esFichero = attrs.isRegularFile();
				long tamano = attrs.size();
				
				ResumenItem resumenItem = new ResumenItem(nombre, rutaCompleta, esFichero, tamano);
				listado.add(resumenItem);
			}		
		}
		return listado;
	}
	
	public ResumenItem recuperar(String nombre) throws EntidadNoEncontrada, IOException {
	
	/* esto se hace con las validaciones de DTO 
		if (nombre == null || nombre.isEmpty())
			throw new IllegalArgumentException("nombre: no debe ser nulo ni vacio");
	 */
		
		Path fichero = Paths.get(rutaDirectorio + "/" + nombre);
		if (!Files.exists(fichero)) {
			throw new EntidadNoEncontrada("No se ha encontrado el fichero en el directorio");
		}
		
		String rutaCompleta = fichero.toAbsolutePath().toString();
		
		BasicFileAttributes attrs = Files.readAttributes(fichero, BasicFileAttributes.class);
		boolean esFichero = attrs.isRegularFile();
		long tamano = attrs.size();
		
		return new ResumenItem(nombre, rutaCompleta, esFichero, tamano);
	}
}