package segundum.rest;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import repositorio.EntidadNoEncontrada;
import segundum.modelo.Categoria;
import segundum.rest.dto.CategoriaDTO;
import segundum.servicio.IServicioCategorias;

@RestController
@RequestMapping("/categorias")
public class CategoriasEndpoint {

	private IServicioCategorias servicio;
	
	@Autowired
	public CategoriasEndpoint(IServicioCategorias servicio) {
		this.servicio = servicio;
	}
	
	
	@GetMapping("/{id}")
	public CategoriaDTO getCategoria(@PathVariable String id) throws Exception {
		Categoria categoria = this.servicio.obtenerCategoria(id);
		
		// retorna el DTO
		return CategoriaDTO.fromEntity(categoria);
	}
	
	@GetMapping("/raiz")
	public List<CategoriaDTO> getCategoriasRaiz() throws Exception {
		return this.servicio.getCategoriasRaiz().stream().map(CategoriaDTO::fromEntity).toList();
	}
	
	@GetMapping("/{id}/subcategorias")
	public List<CategoriaDTO> getSubcategorias(@PathVariable String id) throws Exception {
		return this.servicio.getSubcategorias(id).stream().map(CategoriaDTO::fromEntity).toList();
	}
	
	
}
