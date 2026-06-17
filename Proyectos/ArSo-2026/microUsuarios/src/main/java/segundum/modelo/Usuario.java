package segundum.modelo;

import java.time.LocalDate;

import javax.persistence.Column;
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
	private String clave;
	@Column(name = "FECHA_NACIMIENTO")	// comprobar el valor, si tiene hora añadir: columnDefinition = "DATE"
	private LocalDate fechaNacimiento;
	private String telefono;
	private boolean administrador;
	
	public Usuario() { // POJO
		
	}
	
	public Usuario(String email
				 , String nombre
				 , String apellidos
				 , String clave
				 , LocalDate fechaNacimiento
				 , String telefono
				 , boolean administrador) {
		this.email = email;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.clave = clave;
		this.fechaNacimiento = fechaNacimiento;
		this.telefono = telefono;
		this.administrador = administrador;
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

	public String getClave() {
		return clave;
	}

	public void setClave(String clave) {
		this.clave = clave;
	}

	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(LocalDate fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public boolean isAdministrador() {
		return administrador;
	}

	public void setAdministrador(boolean administrador) {
		this.administrador = administrador;
	}
	
	@Override
	public String toString() {
		
		return "Usuario [id=" + id + ", email=" + email + ", clave=" + clave + ", nombre=" + nombre + ", apellidos=" + apellidos + ", fechaNacimiento=" + fechaNacimiento + ", telefono=" + telefono + "]";
	}	
	
	
	
}
