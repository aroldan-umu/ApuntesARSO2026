package RoldanMartinezAlvaro_SpringBoot.rest.dto;

import RoldanMartinezAlvaro_SpringBoot.servicio.ResumenItem;

public class ResumenItemDTO {

	private String nombre;
	private String rutaCompleta;
	private String esFichero;
	private String tamano;
	
	public ResumenItemDTO(String nombre, String rutaCompleta, String esFichero, String tamano) {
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

	public String isEsFichero() {
		return esFichero;
	}

	public void setEsFichero(String esFichero) {
		this.esFichero = esFichero;
	}

	public String getTamano() {
		return tamano;
	}

	public void setTamano(String tamano) {
		this.tamano = tamano;
	}
	
	public static ResumenItemDTO fromEntity(ResumenItem resumenItem) {
		return new ResumenItemDTO(resumenItem.getNombre(), 
								  resumenItem.getRutaCompleta(), 
								  String.valueOf(resumenItem.isEsFichero()), 
								  String.valueOf(resumenItem.getTamano()));
	}
}
