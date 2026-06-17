package segundum.servicio.test;

import java.time.LocalDate;

import segundum.modelo.Usuario;
import segundum.servicio.IServicioUsuarios;
import servicio.FactoriaServicios;

public class Programa {

	public static void main(String[] args) throws Exception {
		
		/**
		 * TEST Usuarios
		 */
		IServicioUsuarios servicioUsuarios = FactoriaServicios.getServicio(IServicioUsuarios.class);
		
		System.out.println("\n-- Test 1 - Usuarios:");
		
		String email = "alvaro.roldan@um.es";
		String nombre = "Álvaro";
		String apellidos = "Roldán";
		String clave = "practicas";
		LocalDate fechaNacimiento = LocalDate.parse("1985-09-13");
		String telefono = "987654321";
		
		String id = servicioUsuarios.altaUsuario(email, nombre, apellidos, clave, fechaNacimiento, telefono);
		
		System.out.println("Listado de usuarios existentes en la base de datos:");
		for (Usuario u : servicioUsuarios.getUsuarios()) {
			System.out.println(u);
		}

		
		Usuario usuario = servicioUsuarios.getUsuarios().get(0);
		// Orden de los atributos para modificación: id, nombre, apellidos, clave, fechaNacimiento, telefono
		servicioUsuarios.modificarUsuario(usuario.getId(), null, "Roldán Martínez", "pruebaCambioClave", LocalDate.of(1985, 9, 15), "667788990");

		System.out.println("Usuario con modificaciones:");
		for (Usuario u : servicioUsuarios.getUsuarios()) {
			System.out.println(u);
		}
		
	}		
}
