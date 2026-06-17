package segundum.rest.dto;

public class UsuarioDTO {
	private String id;
	private String email;
	private String nombre;
	private String apellidos;
	//private String clave;
	private String fechaNacimiento;
	private String telefono;
	//private boolean administrador;
	
	public UsuarioDTO(String id, String email, String nombre, String apellidos, String fechaNacimiento, String telefono) {
		this.id = id;
		this.email =  email;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.fechaNacimiento = fechaNacimiento;
		this.telefono = telefono;
	}

	public String getId() {
		return id;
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

	public String getFechaNacimiento() {
		return fechaNacimiento;
	}

	public String getTelefono() {
		return telefono;
	}

}
