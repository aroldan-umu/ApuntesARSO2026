package segundum.rest.request;

public class BuscarProductosRequest {

	private String descripcion;
	private String precio;
	private String estado;
	private String categoriaId;

	
	public BuscarProductosRequest() {} // POJO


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
}