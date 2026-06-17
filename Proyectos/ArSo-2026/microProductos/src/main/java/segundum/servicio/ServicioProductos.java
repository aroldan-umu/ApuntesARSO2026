package segundum.servicio;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import repositorio.EntidadNoEncontrada;
import repositorio.FactoriaRepositorios;
import repositorio.RepositorioException;
import segundum.modelo.Categoria;
import segundum.modelo.EstadoProducto;
import segundum.modelo.LugarRecogida;
import segundum.modelo.Producto;
import segundum.modelo.Usuario;
import segundum.repositorio.RepositorioProductosAdHoc;
import segundum.repositorio.RepositorioUsuariosAdHoc;
import segundum.repositorio.RepositorioCategoriasAdHoc;

public class ServicioProductos implements IServicioProductos {

	private RepositorioProductosAdHoc repositorioProductos = FactoriaRepositorios.getRepositorio(Producto.class);
	private RepositorioCategoriasAdHoc repositorioCategorias = FactoriaRepositorios.getRepositorio(Categoria.class);
	private RepositorioUsuariosAdHoc repositorioUsuarios = FactoriaRepositorios.getRepositorio(Usuario.class);
			
	@Override
	public String altaProducto(String titulo
							 , String descripcion
							 , float precio
							 , String estado
							 , String categoriaId
							 , boolean envioDisponible
							 , String vendedorId) throws RepositorioException {
		
		
		if (titulo == null || titulo.isEmpty())
			throw new IllegalArgumentException("titulo: no debe ser nulo ni vacio");
	
		if (descripcion == null || descripcion.isEmpty())
			throw new IllegalArgumentException("descripcion: no debe ser nulo ni vacio");
		
		if (precio < 0)
			throw new IllegalArgumentException("precio: el precio debe ser mayor de cero");
		
		if (!Arrays.stream(EstadoProducto.values())
				   .anyMatch(ep -> ep.name().equalsIgnoreCase(estado)))
			throw new IllegalArgumentException("estado: debe ser una opción válida");

		Categoria categoria;
		try {
			categoria = repositorioCategorias.getById(categoriaId);
		} catch (EntidadNoEncontrada e) {
			throw new IllegalArgumentException("categoriaId: debe existir en el repositorio de categorías", e);
		}

		Usuario vendedor;
		try {
			vendedor = repositorioUsuarios.getById(vendedorId);
		} catch (EntidadNoEncontrada e) {
			throw new IllegalArgumentException("vendedorId: debe existir en el repositorio de usuarios", e);
		}
		
		Producto nuevoProducto = new Producto(titulo				
									   , descripcion
									   , precio
									   , EstadoProducto.valueOf(estado)
									   , LocalDateTime.now()	// fechaPublicacion
									   , categoria
									   , 0						// visualizaciones
									   , envioDisponible
									   , null					// lugarRecogida
									   , vendedor);
				
		return repositorioProductos.add(nuevoProducto);	  
	}

	@Override
	public void asignarLugarRecogida(String productoId, String descripcion, double longitud, double latitud) throws RepositorioException, EntidadNoEncontrada{

		Producto producto;
		try {
			producto = repositorioProductos.getById(productoId);
		} catch (EntidadNoEncontrada e) {
			throw new IllegalArgumentException("productoId: debe existir en el repositorio de productos", e);
		}
		
		if (descripcion == null || descripcion.isEmpty())
			throw new IllegalArgumentException("descripcion: no debe ser nulo ni vacio");
		
		if ( (longitud < -180 || longitud > 180) 
				|| (latitud < -90 || latitud > 90) ) {
			throw new IllegalArgumentException("longitud y/o latitud: las coordenadas no son válidas");
		}
	
		LugarRecogida lugarRecogida = new LugarRecogida(descripcion, longitud, latitud);
		producto.setLugarRecogida(lugarRecogida);
		repositorioProductos.update(producto);
	}

	@Override
	public void modificarProducto(String productoId, Float precio, String descripcion)
			throws RepositorioException, EntidadNoEncontrada {

		if (descripcion == null && precio == null) {
			throw new IllegalArgumentException("precio y descripcion: alguno de los valores a modificar debe tener valor");
		}
		
		Producto producto;
		try {
			producto = repositorioProductos.getById(productoId);
		} catch (EntidadNoEncontrada e) {
			throw new IllegalArgumentException("productoId: debe existir en el repositorio de productos", e);
		}
			
		
		boolean existeModificacion = false;
		if (descripcion != null && !descripcion.isEmpty() && !descripcion.equals(producto.getDescripcion())) { 
			producto.setDescripcion(descripcion); 
			existeModificacion = true;
		}
		if (precio != null && precio >= 0 && !precio.equals(producto.getPrecio())) {
			producto.setPrecio(precio);
			existeModificacion = true;
		}
		
		if (existeModificacion) {
			repositorioProductos.update(producto);
		}
	}

	@Override
	public void addVisualizacion(String productoId) throws RepositorioException, EntidadNoEncontrada{

		Producto producto;
		try {
			producto = repositorioProductos.getById(productoId);
		} catch (EntidadNoEncontrada e) {
			throw new IllegalArgumentException("El identificador del producto no existe en el repositorio", e);
		}
		
		producto.addVisualizacion();
		repositorioProductos.update(producto);
		
	}

	@Override
	public List<String> resumenMensual(String mes, String anio) throws RepositorioException {

		if (mes == null || mes.isEmpty())
			throw new IllegalArgumentException("mes: no debe ser nulo ni vacio");
	
		if (anio == null || anio.isEmpty())
			throw new IllegalArgumentException("año: no debe ser nulo ni vacio");
		
		int mesInt;
		int anioInt;
		try {
			mesInt = Integer.parseInt(mes);
			anioInt = Integer.parseInt(anio);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("mes y/o año: deben ser números válidos");
		}
		
		if (mesInt < 1 || mesInt > 12) {
			throw new IllegalArgumentException("mes: debe estar ente 1 y 12");
		}
		
		DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		
		List<String> productosFiltrados = repositorioProductos.getByMonth(mesInt, anioInt).stream()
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
	public List<Producto> buscarProductos(String categoriaId, String descripcion, String estado, String precio) throws RepositorioException {
		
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
		
		return repositorioProductos.getByFilters(categoriaId, descripcion, estado, precio);
	}
	
}