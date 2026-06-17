package RoldanMartinezAlvaro_Jersey.rest.dto.request;

public class ModificarTextoRequest {
	
	private String texto;
	
	public ModificarTextoRequest() {} // POJO
	
	public ModificarTextoRequest(String texto) {
		this.texto = texto;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}
}
