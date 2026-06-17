package segundum.servicio;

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
	 *  - La aplicación proporcionará un identificador único al usuario y lo retornará. 
	 *  - Todos los usuarios se registran como no administradores.
	 */
	String altaUsuario(String email
					  , String nombre
					  , String apellidos) throws RepositorioException;
	
	/*
	 * Modificar un usuario. 
	 *  - Esta operación recibe como parámetros:
	 *     (Requerido) El identificador de un usuario
	 *     (Opcional) Nombre
	 *     (Opcional) Apellidos
	 */
	void modificarUsuario(String id
						  , String nombre
						  , String apellidos) throws RepositorioException, EntidadNoEncontrada;
	
	
	List<Usuario> getUsuarios() throws RepositorioException;
	
}
