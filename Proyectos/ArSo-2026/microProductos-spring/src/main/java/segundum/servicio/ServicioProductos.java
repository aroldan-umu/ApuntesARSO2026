package segundum.servicio;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import repositorio.EntidadNoEncontrada;
import segundum.modelo.Categoria;
import segundum.modelo.EstadoProducto;
import segundum.modelo.LugarRecogida;
import segundum.modelo.Producto;
import segundum.modelo.Usuario;
import segundum.repositorio.RepositorioCategorias;
import segundum.repositorio.RepositorioProductos;
import segundum.repositorio.RepositorioUsuarios;

@Service
@Transactional
public class ServicioProductos implements IServicioProductos {

	private RepositorioProductos repositorioProductos;
	private RepositorioCategorias repositorioCategorias;
	private RepositorioUsuarios repositorioUsuarios;
	
	@Autowired
	public ServicioProductos(RepositorioProductos repositorioProductos,
							 RepositorioCategorias repositorioCategorias,
							 RepositorioUsuarios repositorioUsuarios) {
		this.repositorioProductos = repositorioProductos;
		this.repositorioProductos = repositorioProductos;
		this.repositorioProductos = repositorioProductos;
	}
	
	
	@Override
	public String altaProducto(String titulo
							 , String descripcion
							 , float precio
							 , String estado
							 , String categoriaId
							 , boolean envioDisponible
							 , String vendedorId
							  ) throws EntidadNoEncontrada {
		
		
		if (titulo == null || titulo.isEmpty())
			throw new IllegalArgumentException("titulo: no debe ser nulo ni vacio");
	
		if (descripcion == null || descripcion.isEmpty())
			throw new IllegalArgumentException("descripcion: no debe ser nulo ni vacio");
		
		if (precio < 0)
			throw new IllegalArgumentException("precio: el precio debe ser mayor de cero");
		
		if (!Arrays.stream(EstadoProducto.values())
				   .anyMatch(ep -> ep.name().equalsIgnoreCase(estado)))
			throw new IllegalArgumentException("estado: debe ser una opción válida");


		Optional<Categoria> categoria = repositorioCategorias.findById(categoriaId);
		if (categoria.isPresent() == false)
			throw new EntidadNoEncontrada("categoriaId: debe existir en el repositorio de categorías");

		Optional<Usuario> vendedor = repositorioUsuarios.findById(vendedorId);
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
				
		return repositorioProductos.save(nuevoProducto).getId();	  
	}

	@Override
	public void asignarLugarRecogida(String productoId, String descripcion, double longitud, double latitud) throws EntidadNoEncontrada{

		if (descripcion == null || descripcion.isEmpty())
			throw new IllegalArgumentException("descripcion: no debe ser nulo ni vacio");
		
		if ( (longitud < -180 || longitud > 180) 
				|| (latitud < -90 || latitud > 90) ) {
			throw new IllegalArgumentException("longitud y/o latitud: las coordenadas no son válidas");
		}
		
		Optional<Producto> producto = repositorioProductos.findById(productoId);
		if (producto.isPresent() == false)
			throw new EntidadNoEncontrada("productoId: debe existir en el repositorio de productos");
	
		Producto productoRepo = producto.get();
		LugarRecogida lugarRecogida = new LugarRecogida(descripcion, longitud, latitud);		
		productoRepo.setLugarRecogida(lugarRecogida);
		repositorioProductos.save(productoRepo).getId();
	}

	@Override
	public void modificarProducto(String productoId, Float precio, String descripcion)
			throws EntidadNoEncontrada {

		if (descripcion == null && precio == null) {
			throw new IllegalArgumentException("precio y descripcion: alguno de los valores a modificar debe tener valor");
		}
		
		Optional<Producto> producto = repositorioProductos.findById(productoId);
		if (producto.isPresent() == false)
			throw new EntidadNoEncontrada("productoId: debe existir en el repositorio de productos");
		
		Producto productoRepo = producto.get();
		
		boolean existeModificacion = false;
		if (descripcion != null && !descripcion.isEmpty() && !descripcion.equals(productoRepo.getDescripcion())) { 
			productoRepo.setDescripcion(descripcion); 
			existeModificacion = true;
		}
		if (precio != null && precio >= 0 && !precio.equals(productoRepo.getPrecio())) {
			productoRepo.setPrecio(precio);
			existeModificacion = true;
		}
		
		if (existeModificacion) {
			repositorioProductos.save(productoRepo);
		}
	}

	@Override
	public void addVisualizacion(String productoId) throws EntidadNoEncontrada {

		Optional<Producto> producto = repositorioProductos.findById(productoId);
		if (producto.isPresent() == false)
			throw new EntidadNoEncontrada("El identificador del producto no existe en el repositorio");
		
		Producto productoRepo = producto.get();
		productoRepo.addVisualizacion();
		repositorioProductos.save(productoRepo);
		
	}

	@Override
	public List<String> resumenMensual(String mes, String anio) {

		if (mes == null || mes.isEmpty())
			throw new IllegalArgumentException("mes: no debe ser nulo ni vacio");
	
		if (anio == null || anio.isEmpty())
			throw new IllegalArgumentException("año: no debe ser nulo ni vacio");
		
		int mesInt;
		int anyoInt;
		try {
			mesInt = Integer.parseInt(mes);
			anyoInt = Integer.parseInt(anio);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("mes y/o año: deben ser números válidos");
		}
		
		if (mesInt < 1 || mesInt > 12) {
			throw new IllegalArgumentException("mes: debe estar ente 1 y 12");
		}
		
		DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		
		List<String> productosFiltrados = repositorioProductos.findByMesAndAnyo(mesInt, anyoInt).stream()
											.sorted(Comparator.comparing(Producto::getId))
											.map(producto -> "ProductoResumen [id=" + producto.getId()
														   + ", titulo=" + producto.getTitulo()	
														   + ", precio=" + String.valueOf(producto.getPrecio())
														   + ", fecha_publicacion=" + String.valueOf(producto.getFechaPublicacion().format(f))
														   + ", categoria=" + producto.getCategoria().getNombre()
														   + ", visualizaciones= " + String.valueOf(producto.getVisualizaciones()) + "]")
											.toList();

		return productosFiltrados;
		
	}

	@Override
	public List<Producto> buscarProductos(String categoriaId, String descripcion, String estado, String precio) {
		
		if (categoriaId == null && descripcion == null && estado == null && precio == null) {
			throw new IllegalArgumentException("criterios de búsqueda: alguno de los filtros debe tener valor");
		}
		
		
		if (descripcion != null && descripcion.isEmpty())
			throw new IllegalArgumentException("descripcion: cuando se busca por descripción no puede ser vacía");
		
		if (precio != null && Double.valueOf(precio) < 0)
			throw new IllegalArgumentException("precio: cuando se busca por precio el importe debe ser mayor de cero");
		
		if (estado != null && !Arrays.stream(EstadoProducto.values())
				   				.anyMatch(ep -> ep.name().equalsIgnoreCase(estado)))
			throw new IllegalArgumentException("estado: cuando se busca por estado entonces debe ser una opción válida");
		
		return new ArrayList<>();
		//return repositorioProductos.findByFilters(categoriaId, descripcion, estado, precio);
	}
	
	
	@Override
	public Producto obtenerProducto(String productoId) throws EntidadNoEncontrada {
		Optional<Producto> producto = repositorioProductos.findById(productoId);
		if (producto.isPresent() == false)
			throw new EntidadNoEncontrada("El identificador del producto no existe en el repositorio");
		
		return producto.get();
	}
	
	@Override
	public Page<ProductoResumen> getListadoPaginado(Pageable pageable) {
		
		return this.repositorioProductos.findAll(pageable).map(producto -> {
			ProductoResumen resumen = new ProductoResumen();
			resumen.setId(producto.getId());
			resumen.setTitulo(producto.getTitulo());
			return resumen;
		});
	}
	
}