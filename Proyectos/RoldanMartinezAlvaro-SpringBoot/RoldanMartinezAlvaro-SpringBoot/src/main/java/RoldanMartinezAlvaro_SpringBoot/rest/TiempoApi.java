package RoldanMartinezAlvaro_SpringBoot.rest;

import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.GetMapping;

import RoldanMartinezAlvaro_SpringBoot.rest.dto.TiempoDTO;
import io.swagger.v3.oas.annotations.Operation;

public interface TiempoApi {

	@Operation(summary = "Obtener fecha actual", description = "Obtiene un JSON con year, month y day de la fecha actual")
	@GetMapping("/{id}")
	public EntityModel<TiempoDTO> getFechaActual() throws Exception;
}
