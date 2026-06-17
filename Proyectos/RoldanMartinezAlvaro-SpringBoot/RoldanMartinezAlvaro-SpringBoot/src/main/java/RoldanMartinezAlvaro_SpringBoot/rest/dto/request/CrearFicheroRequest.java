package RoldanMartinezAlvaro_SpringBoot.rest.dto.request;

import javax.validation.constraints.NotEmpty;

public class CrearFicheroRequest {

	@NotEmpty
	private String nombre;
	@NotEmpty
	private String contenido;
	
	public CrearFicheroRequest() {} // POJO

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getContenido() {
		return contenido;
	}

	public void setContenido(String contenido) {
		this.contenido = contenido;
	}
	
	
}
