package RoldanMartinezAlvaro_SpringBoot.rest;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import RoldanMartinezAlvaro_SpringBoot.rest.dto.ResumenItemDTO;

@Component
public class ResumenItemDTOAssembler implements RepresentationModelAssembler<ResumenItemDTO, EntityModel<ResumenItemDTO>> {

    @Override
    public EntityModel<ResumenItemDTO> toModel(ResumenItemDTO resumenItemDto) {
    
    	try {
			return EntityModel.of(resumenItemDto, 
					 linkTo(methodOn(ControladorDirectorio.class)
					 			.recuperar(resumenItemDto.getNombre()))
			 					.withSelfRel());
		} catch (Exception e) {
	    	return  EntityModel.of(resumenItemDto);
		}
    }
}