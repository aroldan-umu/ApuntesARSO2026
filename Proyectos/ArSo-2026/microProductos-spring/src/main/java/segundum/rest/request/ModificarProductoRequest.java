package segundum.rest.request;

public class ModificarProductoRequest {
 
	private String descripcion; 
	private String precio;

	public ModificarProductoRequest() {} // POJO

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
}