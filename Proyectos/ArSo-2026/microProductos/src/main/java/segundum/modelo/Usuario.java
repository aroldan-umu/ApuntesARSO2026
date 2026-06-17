package segundum.modelo;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import repositorio.Identificable;

@Entity
public class Usuario implements Identificable {

	@Id
	@GeneratedValue(strategy=GenerationType.TABLE)	// TABLE por ser String
	private String id;
	private String email;
	private String nombre;
	private String apellidos;
	
	public Usuario() { // POJO
		
	}
	
	public Usuario(String email
				 , String nombre
				 , String apellidos) {
		this.email = email;
		this.nombre = nombre;
		this.apellidos = apellidos;
	}
	
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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
		
		return "Usuario [id=" + id + ", email=" + email + ", nombre=" + nombre + ", apellidos=" + apellidos + "]";
	}	
	
	
	
}
