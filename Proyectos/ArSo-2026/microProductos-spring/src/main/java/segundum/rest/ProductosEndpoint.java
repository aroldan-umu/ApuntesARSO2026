package segundum.rest;

import java.net.URI;
import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import segundum.modelo.Producto;
import segundum.rest.dto.ProductoDTO;
import segundum.rest.request.AsignarLugarRequest;
import segundum.rest.request.BuscarProductosRequest;
import segundum.rest.request.ModificarProductoRequest;
import segundum.rest.request.RegistrarProductoRequest;
import segundum.servicio.IServicioProductos;
import segundum.servicio.ProductoResumen;

@RestController
@RequestMapping("/productos")
public class ProductosEndpoint implements ProductosApi {

	private IServicioProductos servicio;

	@Autowired
	private PagedResourcesAssembler<ProductoResumen> pagedResourcesAssembler;	// HATEOAS para ListadoPaginado
	
	@Autowired
	private ProductoResumenAssembler productoResumenAssembler;
	
	@Autowired
	public ProductosEndpoint(IServicioProductos servicio) {
		this.servicio = servicio;
	}
	
	
	@PostMapping
	public ResponseEntity<Void> registrarProducto(@Valid @RequestBody RegistrarProductoRequest request) throws Exception {
		
		String id = this.servicio.altaProducto(request.getTitulo(), 
											   request.getDescripcion(), 
											   Float.parseFloat(request.getPrecio()),
											   request.getEstado(), 
											   request.getCategoriaId(), 
											   Boolean.parseBoolean(request.getEnvioDisponible()), 
											   request.getVendedorId());
		
		// Construye la URL completa del nuevo recurso
		URI nuevaURL = ServletUriComponentsBuilder.fromCurrentRequest()
						.path("/{id}").buildAndExpand(id).toUri();
		
		// 201 CREATED y URL en la cabecera "Location"
		return ResponseEntity.created(nuevaURL).build();
	}
	
	@PatchMapping("/{id}")
	public ResponseEntity<Void> modificarProducto(@PathVariable String id, 
												  @RequestBody ModificarProductoRequest request) throws Exception {

		this.servicio.modificarProducto(id, 
										Float.parseFloat(request.getPrecio()), 
										request.getDescripcion());
		
		// 200 OK
		return ResponseEntity.ok().build();
	}
	
	@PatchMapping("/{id}/lugar-recogida")
	public ResponseEntity<Void> asignarLugarRecogida(@PathVariable String id, 
													 @Valid @RequestBody AsignarLugarRequest request) throws Exception {
		
		this.servicio.asignarLugarRecogida(id, 
										   request.getDescripcion(), 
										   Double.parseDouble(request.getLongitud()),
										   Double.parseDouble(request.getLatitud()));

		// 200 OK
		return ResponseEntity.ok().build();
	}
		
	@PostMapping("/{id}/visualizaciones")
	public ResponseEntity<Void> addVisualizacion(@PathVariable String id) throws Exception {
		
		this.servicio.addVisualizacion(id);
		
		// 204 NO_CONTENT
		return ResponseEntity.noContent().build();
	}
	
/*
	@GetMapping("/{id}")
	public ProductoDTO obtenerProducto(@PathVariable String id) throws Exception {
		Producto producto = this.servicio.obtenerProducto(id);
	
		// retorna el DTO
		return ProductoDTO.fromEntity(producto);
	}
*/	
	
	@GetMapping("/{id}")
	public EntityModel<ProductoDTO> obtenerProducto(@PathVariable String id) throws Exception {
		
		Producto producto = this.servicio.obtenerProducto(id);
		ProductoDTO productoDto = ProductoDTO.fromEntity(producto);
		
		// Envolver el DTO con EntityModel y agregar enlace self
		EntityModel<ProductoDTO> model = EntityModel.of(productoDto);
		model.add(
			WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProductosEndpoint.class).obtenerProducto(id)).withSelfRel()
		);
	
		return model;
	}
	
	@GetMapping("/resumen-mensual")
	public ResponseEntity<Void> resumenMensual(@RequestParam String mes, @RequestParam String anyo) {
		List<String> resumen = this.servicio.resumenMensual(mes, anyo);
		
		// 200 OK
		return ResponseEntity.ok().build();
	}
	
	@GetMapping
	public ResponseEntity<Void> buscarProductos(@Valid @RequestBody BuscarProductosRequest request) {
		
		this.servicio.buscarProductos(request.getCategoriaId(), 
									  request.getDescripcion(), 
									  request.getEstado(), 
									  request.getPrecio());
		
		// 200 OK
		return ResponseEntity.ok().build();
	}
	

	// GET /encuestas?page=0&size=10&sort=visualizaciones,desc
/*
	@GetMapping
	public List<ProductoResumen> getProductos() throws Exception {
		List<ProductoResumen> productos = this.servicio.getListadoResumen();
	}
*/
	
/*
	@GetMapping
	public Page<ProductoResumen> getProductosPaginado(Pageable paginacion) throws Exception {
		return this.servicio.getListadoPaginado(paginacion);
	}
*/
	
/*
	@GetMapping
	public PagedModel<EntityModel<ProductoResumen>> getProductosPaginado(Pageable paginacion) throws Exception {
		
		Page<ProductoResumen> resultado = this.servicio.getListadoProductos(paginacion);
		
		return this.pagedResourcesAssembler.toModel(resultado);
	}
*/	
	@GetMapping
	public PagedModel<EntityModel<ProductoResumen>> getProductosPaginado(Pageable paginacion) throws Exception {
		
		Page<ProductoResumen> resultado = this.servicio.getListadoPaginado(paginacion);
		
		return this.pagedResourcesAssembler.toModel(resultado, productoResumenAssembler);
	}
	

}
