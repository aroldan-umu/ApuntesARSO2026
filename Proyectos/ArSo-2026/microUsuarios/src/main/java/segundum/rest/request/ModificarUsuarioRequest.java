package segundum.rest.request;

public class ModificarUsuarioRequest {

	private String nombre;
	private String apellidos;
	private String clave;
	private String fechaNacimiento;
	private String telefono;
	
	public ModificarUsuarioRequest(String nombre, String apellidos, String clave, String fechaNacimiento, String telefono) {
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.clave = clave;
		this.fechaNacimiento = fechaNacimiento;
		this.telefono = telefono;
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
