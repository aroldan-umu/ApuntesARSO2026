package RoldanMartinezAlvaro_Jersey.rest.dto;

public class ResumenItemDTO {

	private String nombre;
	private String rutaCompleta;
	private String esFichero;
	private String tamano;
	
	public ResumenItemDTO() {} // POJO

	public String getNombre() {
		return nombre;
	}

	public String getRutaCompleta() {
		return rutaCompleta;
	}

	public String isEsFichero() {
		return esFichero;
	}
	
	public String getTamano() {
		return tamano;
	}
}
