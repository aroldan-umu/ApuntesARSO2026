package RoldanMartinezAlvaro_SpringBoot.rest;

import java.net.URI;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import RoldanMartinezAlvaro_SpringBoot.servicio.ResumenItem;
import RoldanMartinezAlvaro_SpringBoot.rest.dto.ResumenItemDTO;
import RoldanMartinezAlvaro_SpringBoot.rest.dto.request.CrearFicheroRequest;
import RoldanMartinezAlvaro_SpringBoot.servicio.IServicioDirectorio;

@RestController
@RequestMapping("/ficheros")
public class ControladorDirectorio {
	
	private IServicioDirectorio servicio;
	private ResumenItemDTOAssembler assembler;
	
	@Autowired
	public ControladorDirectorio(IServicioDirectorio servicio, ResumenItemDTOAssembler assembler) {
		this.servicio = servicio;
		this.assembler = assembler;
	}
	
	
	// curl -X POST -H "Content-Type: application/json" -d " { \"nombre\" : \"test_2.txt\" , \"contenido\" : \"prueba contenido\" }" http://172.29.16.1:8081/ficheros
	// -> OK (me da error de permisos, pero debería funcionar
	// curl -X POST -H "Content-Type: application/json" -d " { \"nombre\" : \"test_2.txt\" }" http://172.29.16.1:8081/ficheros
	// -> {"contenido":"no debe estar vacío"}
	@PostMapping
	public ResponseEntity<EntityModel<ResumenItemDTO>> crearFichero(@Valid @RequestBody CrearFicheroRequest request) throws Exception {
		
		ResumenItem resumenItem = this.servicio.crearFichero(request.getNombre(), request.getContenido());

		/* DTO + HATEOAS*/
        EntityModel<ResumenItemDTO> model = assembler.toModel(ResumenItemDTO.fromEntity(resumenItem));

        /* Location*/
		URI nuevaURL = ServletUriComponentsBuilder.fromCurrentRequest()
						.path("/{nombre}").buildAndExpand(resumenItem.getNombre()).toUri();

		
		// 201 CREATED, URL en la cabecera "Location" y DTO + HATEOAS en el cuerpo
		return ResponseEntity.created(nuevaURL).body(model);
	}
	
	// curl -i http://172.29.16.1:8081/ficheros
	@GetMapping
	public CollectionModel<EntityModel<ResumenItemDTO>> obtenerListado() throws Exception {
		
		List<EntityModel<ResumenItemDTO>> ficheros 
			= servicio.obtenerListado().stream()
									   .map(ResumenItemDTO::fromEntity)
                   					   .map(assembler::toModel)
                   					   .toList();
		
		return CollectionModel.of(
                ficheros,
                linkTo(methodOn(ControladorDirectorio.class).obtenerListado()).withSelfRel()
        );
	}
	

	// curl -i http://172.29.16.1:8081/ficheros/test.txt
	// -> OK
	// curl -i http://172.29.16.1:8081/ficheros/test_2.txt
	// -> {"error":"No se ha encontrado el fichero en el directorio"}
	@GetMapping("/{nombre}")
	public EntityModel<ResumenItemDTO> recuperar(@PathVariable @NotBlank String nombre) throws Exception {
		
		ResumenItem resumenItem = servicio.recuperar(nombre);
		
		/* DTO + HATEOAS*/
		return assembler.toModel(ResumenItemDTO.fromEntity(resumenItem));
	}
	
}
