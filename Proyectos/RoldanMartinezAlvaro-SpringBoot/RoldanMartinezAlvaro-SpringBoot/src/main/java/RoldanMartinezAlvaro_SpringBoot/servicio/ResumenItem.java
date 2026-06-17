package RoldanMartinezAlvaro_SpringBoot.servicio;

public class ResumenItem {

	private String nombre;
	private String rutaCompleta;
	private boolean esFichero;
	private long tamano;
	
	public ResumenItem(String nombre, String rutaCompleta, boolean esFichero, long tamano) {
		this.nombre = nombre;
		this.rutaCompleta = rutaCompleta;
		this.esFichero = esFichero;
		this.tamano = tamano;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getRutaCompleta() {
		return rutaCompleta;
	}

	public void setRutaCompleta(String rutaCompleta) {
		this.rutaCompleta = rutaCompleta;
	}

	public boolean isEsFichero() {
		return esFichero;
	}

	public void setEsFichero(boolean esFichero) {
		this.esFichero = esFichero;
	}

	public long getTamano() {
		return tamano;
	}

	public void setTamano(long tamano) {
		this.tamano = tamano;
	}
	
	
}
