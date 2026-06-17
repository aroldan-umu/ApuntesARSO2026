package segundum.rest;

import java.util.List;

import segundum.servicio.UsuarioResumen;


public class Listado {
	
	public static class ResumenExtendido {
		
		private String url;
		private UsuarioResumen resumen;

		public String getUrl() {
			return url;
		}
		
		public void setUrl(String url) {
			this.url = url;
		}
		
		public UsuarioResumen getResumen() {
			return resumen;
		}
		
		public void setResumen(UsuarioResumen resumen) {
			this.resumen = resumen;
		}
		
		
	}

	private List<ResumenExtendido> usuario;

	public List<ResumenExtendido> getUsuario() {
		return usuario;
	}

	public void setUsuario(List<ResumenExtendido> usuario) {
		this.usuario = usuario;
	}
	
	
}