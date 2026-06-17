package segundum.rest.request;

import javax.validation.constraints.NotNull;

public class AsignarLugarRequest {

	@NotNull 
	private String id;
	@NotNull 
	private String descripcion;
	@NotNull 
	private String longitud;
	@NotNull 
	private String latitud;

	
	public AsignarLugarRequest() {} // POJO

	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getLongitud() {
		return longitud;
	}

	public void setLongitud(String longitud) {
		this.longitud = longitud;
	}

	public String getLatitud() {
		return latitud;
	}

	public void setLatitud(String latitud) {
		this.latitud = latitud;
	}
}