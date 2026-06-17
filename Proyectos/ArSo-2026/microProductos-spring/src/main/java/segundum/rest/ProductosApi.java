package segundum.rest;


import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import io.swagger.v3.oas.annotations.Operation;

import segundum.rest.dto.ProductoDTO;

public interface ProductosApi {

/*
	@PostMapping
	public ResponseEntity<Void> registrarProducto(@RequestBody AltaProductoRequest request) throws Exception;
		
	@PatchMapping("/{id}")
	public ResponseEntity<Void> modificarProducto(@PathVariable id, @RequestBody ModificarProductoRequest request) throws Exception;
	
	@PatchMapping("/{id}/lugar-recogida")
	public ResponseEntity<Void> asignarLugarRecogida(@RequestBody AsignarLugarRequest request) throws Exception;
		
	@PostMapping("/{id}/visualizaciones")
	public ResponseEntity<Void> addVisualizacion(@PathVariable String productoId) throws Exception;
*/	
	@Operation(summary = "Obtener producto", description = "Obtiene un producto por su id")
	@GetMapping("/{id}")
	public EntityModel<ProductoDTO> obtenerProducto(@PathVariable String id) throws Exception;
/*
	@GetMapping("/resumen-mensual")
	public ResponseEntity<Void> resumenMensual() throws Exception;
	
	@GetMapping
	public List<> buscarProductos() throws Exception;
	
	@GetMapping
	public PagedModel<EntityModel<ProductoResumen>> getProductosPaginado(Pageable paginacion) throws Exception;
*/
}
