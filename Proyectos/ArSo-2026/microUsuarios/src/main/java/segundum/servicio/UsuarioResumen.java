package segundum.servicio;

public class UsuarioResumen {

	private String id;
	private String nombre;
	private String apellidos;
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	@Override
	public String toString() {
		return "UsuarioResumen [id=" + id + ", nombre=" + nombre + ", apellidos=" + apellidos + "]";
	}
}
