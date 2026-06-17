package segundum.servicio;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

import repositorio.EntidadNoEncontrada;
import repositorio.FactoriaRepositorios;
import repositorio.RepositorioException;
import segundum.modelo.Usuario;
import segundum.repositorio.RepositorioUsuariosAdHoc;

public class ServicioUsuarios implements IServicioUsuarios {

	private RepositorioUsuariosAdHoc repositorio = FactoriaRepositorios.getRepositorio(Usuario.class);
	
	@Override
	public String altaUsuario(String email, String nombre, String apellidos, String clave, LocalDate fechaNacimiento,
			String telefono) throws RepositorioException {

		if (email == null || email.isEmpty())
			throw new IllegalArgumentException("email: no debe ser nulo ni vacio");

		if (nombre == null || nombre.isEmpty())
			throw new IllegalArgumentException("nombre: no debe ser nulo ni vacio");
		if (apellidos == null || apellidos.isEmpty())
			
			throw new IllegalArgumentException("apellidos: no debe ser nulo ni vacio");
		
		if (clave == null || clave.isEmpty())
			throw new IllegalArgumentException("clave: no debe ser nulo ni vacio");

		if (fechaNacimiento == null || LocalDate.now().isBefore(fechaNacimiento))
			throw new IllegalArgumentException("fechaNacimiento: no debe ser nulo ni ser posterior a la fecha actual");

		
		Usuario usuario = repositorio.getByEmail(email);
		
		if (usuario == null) {
			
			usuario = new Usuario(email, nombre, apellidos, clave, fechaNacimiento, telefono, false);

			repositorio.add(usuario);
		}
		
		return usuario.getId();
		
	}

	@Override
	public void modificarUsuario(String id, String nombre, String apellidos, String clave, LocalDate fechaNacimiento,
			String telefono) throws RepositorioException, EntidadNoEncontrada {
			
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
		
		if (clave != null && !clave.isBlank() && !clave.equals(usuario.getNombre())) {
			usuario.setClave(clave);
			existeModificacion = true;
		}
		
		if (fechaNacimiento != null && LocalDate.now().isAfter(fechaNacimiento) && !fechaNacimiento.equals(usuario.getFechaNacimiento())) {
			usuario.setFechaNacimiento(fechaNacimiento);
			existeModificacion = true;		
		}

		if (telefono != null && !telefono.isBlank() && !telefono.equals(usuario.getNombre())) {
			usuario.setTelefono(telefono);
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
	
	@Override
	public Usuario getUsuario(String id) throws RepositorioException, EntidadNoEncontrada {
		
		if (id == null || id.isEmpty())
			throw new IllegalArgumentException("id: no debe ser nulo ni vacio");
		
		return repositorio.getById(id);		
	}

	@Override
	public String getUsuarioIdByEmail(String email) throws RepositorioException {
		
		if (email == null || email.isEmpty())
			throw new IllegalArgumentException("email: no debe ser nulo ni vacio");
		
		return repositorio.getByEmail(email).getId();		
	}

	@Override
	public List<UsuarioResumen> getResumenUsuarios() throws RepositorioException {

		LinkedList<UsuarioResumen> resultado = new LinkedList<>();

		for (String id : repositorio.getIds()) {
			try {
				Usuario usuario = getUsuario(id);
				UsuarioResumen resumen = new UsuarioResumen();
				resumen.setId(usuario.getId());
				resumen.setNombre(usuario.getNombre());
				resumen.setApellidos(usuario.getApellidos());
				resultado.add(resumen);

			} catch (Exception e) {
				// No debe suceder
				e.printStackTrace(); // para depurar
			}
		}

		return resultado;
	}
	
	@Override
	public boolean verificarCredenciales(String email, String clave) throws RepositorioException {
		
		if (email == null || email.isEmpty())
			throw new IllegalArgumentException("email: no debe ser nulo ni vacio");
	
		if (clave == null) 
			throw new IllegalArgumentException("clave: no debe ser nula");
		
		Usuario usuario = repositorio.getByEmail(email);
		if (usuario == null) {
			return false;
		} else {
			return usuario.getClave().equals(clave);		
		}
	}
}
