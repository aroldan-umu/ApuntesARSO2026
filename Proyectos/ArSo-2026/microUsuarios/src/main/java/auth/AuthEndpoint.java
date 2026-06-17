package auth;

import java.util.HashMap;
import java.util.Map;

import javax.ws.rs.FormParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;

import segundum.servicio.IServicioUsuarios;
import servicio.FactoriaServicios;

@Path("auth")
public class AuthEndpoint {

	private IServicioUsuarios servicio = FactoriaServicios.getServicio(IServicioUsuarios.class);
	
	// curl -X POST -H "Content-Type: application/x-www-form-urlencoded" -d "username=Alvaro&password=clave" http://localhost:8080/api/auth/login
	
	// En mi caso, con WSL:
	// 	curl -X POST -H "Content-Type: application/x-www-form-urlencoded" -d "username=Alvaro&password=clave" http://172.29.16.1:8080/api/auth/login
	
	@POST
	@Path("/login")
	public Response login(@FormParam("username") String username,
						  @FormParam("password") String password) {

		// Verificar las credenciales y emisión del token
		Map<String, Object> claims = verificarCredenciales(username, password);
		
		if (claims != null) {
			String token = JwtUtils.generateToken(claims); // generar el token
			return Response.ok(token).build();
		} else {
			return Response.status(Response.Status.UNAUTHORIZED)
						    .entity("Credenciales inválidas").build();
		}
	}

	// Devuelve null para credenciales inválidas
	private Map<String, Object> verificarCredenciales(String username, String password) {
		
		try {
			// verificar las credenciales
			if (servicio.verificarCredenciales(username, password) == false) {
				return null;
			}
			
			HashMap<String, Object> claims = new HashMap<String, Object>();
			claims.put("sub", username);
			claims.put("roles", "USUARIO");
			
			return claims;
		} catch (Exception e) {
			return null;
		}
	}
}
