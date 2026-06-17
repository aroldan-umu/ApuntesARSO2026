package RoldanMartinezAlvaro_Jersey.rest.dto.request;

public class RegistrarTextoRequest {
	
	private String texto;
	
	public RegistrarTextoRequest() {} // POJO
	
	public RegistrarTextoRequest(String texto) {
		this.texto = texto;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}
}
