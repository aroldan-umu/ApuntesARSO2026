package segundum.servicio;

import java.util.List;

import repositorio.EntidadNoEncontrada;
import repositorio.FactoriaRepositorios;
import repositorio.RepositorioException;
import segundum.modelo.Usuario;
import segundum.repositorio.RepositorioUsuariosAdHoc;

public class ServicioUsuarios implements IServicioUsuarios {

	private RepositorioUsuariosAdHoc repositorio = FactoriaRepositorios.getRepositorio(Usuario.class);
	
	@Override
	public String altaUsuario(String email, String nombre, String apellidos) throws RepositorioException {

		if (email == null || email.isEmpty())
			throw new IllegalArgumentException("email: no debe ser nulo ni vacio");

		if (nombre == null || nombre.isEmpty())
			throw new IllegalArgumentException("nombre: no debe ser nulo ni vacio");
		
		if (apellidos == null || apellidos.isEmpty())			
			throw new IllegalArgumentException("apellidos: no debe ser nulo ni vacio");
		

		Usuario usuario = repositorio.getByEmail(email);
		
		if (usuario == null) {		
			usuario = new Usuario(email, nombre, apellidos);
			repositorio.add(usuario);
		}
		
		return usuario.getId();
		
	}

	@Override
	public void modificarUsuario(String id, String nombre, String apellidos) throws RepositorioException, EntidadNoEncontrada {
			
		if (id == null || id.isEmpty())
			throw new IllegalArgumentException("id: no debe ser nulo ni vacio");
		
		Usuario usuario = repositorio.getById(id);		
		boolean existeModificacion = false;
		
		
		if (nombre != null && !nombre.isBlank() && !nombre.equals(usuario.getNombre())) {
			usuario.setNombre(nombre);
			existeModificacion = true;
		}
		
		if (apellidos != null && !apellidos.isBlank() && !apellidos.equals(usuario.getNombre())) {
			usuario.setApellidos(apellidos);
			existeModificacion = true;
		}
		
		if (existeModificacion) {
			repositorio.update(usuario);
		}
		
	}

	@Override
	public List<Usuario> getUsuarios() throws RepositorioException {
		return repositorio.getAll();
	}



}
