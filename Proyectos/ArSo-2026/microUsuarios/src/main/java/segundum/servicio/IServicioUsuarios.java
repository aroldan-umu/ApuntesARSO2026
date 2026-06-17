package segundum.servicio;

import java.time.LocalDate;
import java.util.List;

import repositorio.EntidadNoEncontrada;
import repositorio.RepositorioException;
import segundum.modelo.Usuario;

public interface IServicioUsuarios {

	/*
	 * Alta de un usuario. 
	 *  - Recibe la siguiente información:
	 *     (Requerido) Nombre
	 *     (Requerido) Apellidos
	 *     (Requerido) Email
	 *     (Requerido) Clave
	 *     (Requerido) Fecha de nacimiento
	 * 	   (Opcional) Teléfono
	 *  - La aplicación proporcionará un identificador único al usuario y lo retornará. 
	 *  - Todos los usuarios se registran como no administradores.
	 */
	String altaUsuario(String email
					  , String nombre
					  , String apellidos
					  , String clave
					  , LocalDate fechaNacimiento
					  , String telefono) throws RepositorioException;
	
	/*
	 * Modificar un usuario. 
	 *  - Esta operación recibe como parámetros:
	 *     (Requerido) El identificador de un usuario
	 *     (Opcional) Nombre
	 *     (Opcional) Apellidos
	 *     (Opcional) Clave
	 *     (Opcional) Fecha de nacimiento
	 *     (Opcional) Teléfono
	 */
	void modificarUsuario(String id
						  , String nombre
						  , String apellidos
						  , String clave
						  , LocalDate fechaNacimiento
						  , String telefono) throws RepositorioException, EntidadNoEncontrada;
	
	
	List<Usuario> getUsuarios() throws RepositorioException;
	
	Usuario getUsuario(String id) throws RepositorioException, EntidadNoEncontrada;
	
	String getUsuarioIdByEmail(String email) throws RepositorioException, EntidadNoEncontrada;
	
	List<UsuarioResumen> getResumenUsuarios() throws RepositorioException;
	
	boolean verificarCredenciales(String email, String clave) throws RepositorioException; 
}
