package segundum.rest.request;

public class AltaUsuarioRequest {

	private String email;
	private String nombre;
	private String apellidos;
	private String clave;
	private String fechaNacimiento;
	private String telefono;
	
	public AltaUsuarioRequest(String id, String email, String nombre, String apellidos, String clave, String fechaNacimiento, String telefono) {
		this.email =  email;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.clave = clave;
		this.fechaNacimiento = fechaNacimiento;
		this.telefono = telefono;
	}

	public String getEmail() {
		return email;
	}

	public String getNombre() {
		return nombre;
	}

	public String getApellidos() {
		return apellidos;
	}
	
	public String getClave() {
		return clave;
	}

	public String getFechaNacimiento() {
		return fechaNacimiento;
	}

	public String getTelefono() {
		return telefono;
	}
}
