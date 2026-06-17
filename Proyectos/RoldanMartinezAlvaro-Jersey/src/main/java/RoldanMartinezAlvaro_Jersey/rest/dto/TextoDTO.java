package RoldanMartinezAlvaro_Jersey.rest.dto;

public class TextoDTO {

	private String texto;
	private String actualizado;
	
	public TextoDTO(String texto, String actualizado) {
		this.texto = texto;
		this.actualizado = actualizado;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}
	
	public String getActualizado() {
		return actualizado;
	}

	public void setActualizado(String actualizado) {
		this.actualizado = actualizado;
	}
}
