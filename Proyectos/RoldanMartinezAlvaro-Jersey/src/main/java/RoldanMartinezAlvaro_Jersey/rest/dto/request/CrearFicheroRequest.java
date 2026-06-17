package RoldanMartinezAlvaro_Jersey.rest.dto.request;

public class CrearFicheroRequest {

	private String nombre;
	private String contenido;
	
	public CrearFicheroRequest(String nombre, String contenido) {
		this.nombre = nombre;
		this.contenido = contenido;
	}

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
