package segundum.rest.request;

import javax.validation.constraints.NotNull;

public class RegistrarProductoRequest {

	@NotNull 
	private String titulo;
	@NotNull 
	private String descripcion;
	@NotNull 
	private String precio;
	@NotNull 
	private String estado;
	@NotNull 
	private String categoriaId;
	@NotNull 
	private String envioDisponible;
	@NotNull 
	private String vendedorId;

	public RegistrarProductoRequest() {} // POJO

	public String getTitulo() {
		return titulo;
	}
	
	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}
	
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getPrecio() {
		return precio;
	}
	
	public void setPrecio(String precio) {
		this.precio = precio;
	}

	public String getEstado() {
		return estado;
	}
	
	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getCategoriaId() {
		return categoriaId;
	}
	
	public void setCategoriaId(String categoriaId) {
		this.categoriaId = categoriaId;
	}

	public String getEnvioDisponible() {
		return envioDisponible;
	}
	
	public void setEnvioDisponible(String envioDisponible) {
		this.envioDisponible = envioDisponible;
	}

	public String getVendedorId() {
		return vendedorId;
	}

	public void setVendedorId(String vendedorId) {
		this.vendedorId = vendedorId;
	}
}