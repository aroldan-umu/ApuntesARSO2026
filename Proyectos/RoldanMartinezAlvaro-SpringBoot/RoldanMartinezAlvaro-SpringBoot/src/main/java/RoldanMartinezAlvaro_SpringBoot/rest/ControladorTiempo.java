package RoldanMartinezAlvaro_SpringBoot.rest;

import java.time.LocalDate;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import RoldanMartinezAlvaro_SpringBoot.rest.dto.TiempoDTO;

@RestController
@RequestMapping("/tiempo")
public class ControladorTiempo {
	
	@GetMapping("/hoy")
	public TiempoDTO getFechaActual() throws Exception {
		
		return TiempoDTO.fromLocalDate(LocalDate.now());
	}
}