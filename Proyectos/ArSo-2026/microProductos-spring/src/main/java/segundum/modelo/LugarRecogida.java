package segundum.modelo;

import javax.persistence.Embeddable;
import javax.persistence.Lob;

@Embeddable
public class LugarRecogida {

	@Lob
	private String descripcion;
	private double longitud;
	private double latitud;
	
	public LugarRecogida() { // POJO
		
	}
	
	public LugarRecogida(String descripcion, double longitud, double latitud) {
		this.descripcion = descripcion;
		this.longitud = longitud;
		this.latitud = latitud;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public double getLongitud() {
		return longitud;
	}

	public void setLongitud(double longitud) {
		this.longitud = longitud;
	}

	public double getLatitud() {
		return latitud;
	}

	public void setLatitud(double latitud) {
		this.latitud = latitud;
	}
	
}
