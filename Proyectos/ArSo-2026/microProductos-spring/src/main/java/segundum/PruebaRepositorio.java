package segundum;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import repositorio.EntidadNoEncontrada;
import segundum.modelo.Categoria;
import segundum.modelo.EstadoProducto;
import segundum.modelo.Producto;
import segundum.modelo.Usuario;
import segundum.repositorio.RepositorioCategorias;
import segundum.repositorio.RepositorioProductos;
import segundum.repositorio.RepositorioUsuarios;

public class PruebaRepositorio {

	public static void main(String[] args) throws EntidadNoEncontrada {
		
		ConfigurableApplicationContext contexto = SpringApplication.run(MicroProductosSpringApplication.class, args);

		
		/**
		 * TEST Categorías
		 */
		RepositorioCategorias repositorioCategorias = contexto.getBean(RepositorioCategorias.class);

		File carpeta = new File("xml/");		
		File[] archivos = carpeta.listFiles();
		
		if (archivos != null) {
			Categoria categoriaXml;
			for (File f: archivos) {
				try {
					// Utilizamos JAXB para cargar las categorías en la base de datos desde los ficheros XML
					JAXBContext contextoJAXB = JAXBContext.newInstance(Categoria.class);
					Unmarshaller unmarshaller = contextoJAXB.createUnmarshaller();
					categoriaXml = (Categoria) unmarshaller.unmarshal(new File(carpeta.getName() + "/" + f.getName()));	
				} catch (JAXBException e) {
					throw new IllegalArgumentException("Error al leer el fichero XML");
				}	
								
				Optional<Categoria> categoriaEnRepositorio = repositorioCategorias.findById(String.valueOf(categoriaXml.getId()));
				if(categoriaEnRepositorio.isPresent() == false)
					repositorioCategorias.save(categoriaXml);	
			}
		}

		System.out.println("\n-- Test 1 - Categorías raíz:");
		for (Categoria categoriaRaiz : repositorioCategorias.getCategoriasRaiz()) {
			System.out.println(categoriaRaiz);
		}
		
		
		/**
		 * TEST Usuarios
		 */
		RepositorioUsuarios repositorioUsuarios = contexto.getBean(RepositorioUsuarios.class);
		
		String email = "alvaro.roldan@um.es";
		String nombre = "Álvaro";
		String apellidos = "Roldán";

		Optional<Usuario> usuario = repositorioUsuarios.findByEmail(email);
		String usuarioId = null;
		if(usuario.isPresent() == false) {
			usuarioId = repositorioUsuarios.save(new Usuario(email, nombre, apellidos)).getId();	
		}

		System.out.println("Listado de usuarios existentes en la base de datos:");
		for (Usuario u : repositorioUsuarios.findAll()) {
			System.out.println(u);
		}
		
		
		/**
		 * TEST Productos
		 */	
		RepositorioProductos repositorioProductos = contexto.getBean(RepositorioProductos.class);

		String titulo = "Paraguas";
		String descripcion = "Paraguas amplio para dos personas";
		float precio = 20;
		String estado = "NUEVO";
 		String categoriaId = "166"; // Ropa y accesorios
 		boolean envioDisponible = false;

		Optional<Categoria> categoria = repositorioCategorias.findById(categoriaId);
		if (categoria.isPresent() == false)
			throw new EntidadNoEncontrada("categoriaId: debe existir en el repositorio de categorías");

		Optional<Usuario> vendedor = repositorioUsuarios.findById(usuarioId);
		if (vendedor.isPresent() == false)
			throw new EntidadNoEncontrada("vendedorId: debe existir en el repositorio de usuarios");
		
		Producto nuevoProducto = new Producto(titulo				
				   , descripcion
				   , precio
				   , EstadoProducto.valueOf(estado)
				   , LocalDateTime.now()	// fechaPublicacion
				   , categoria.get()
				   , 0						// visualizaciones
				   , envioDisponible
				   , null					// lugarRecogida
				   , vendedor.get());

		String productoId = repositorioProductos.save(nuevoProducto).getId();	
		
		System.out.println("Resumen de productos del mes:");
		for (Producto resumenProducto: repositorioProductos.findByMesAndAnyo(LocalDate.now().getMonthValue(), LocalDate.now().getYear())) {
			System.out.println(resumenProducto);
		}		
		
		contexto.close();
	}
	
}
