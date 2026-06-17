package auth;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.annotation.Priority;
import javax.annotation.security.RolesAllowed;
import javax.servlet.http.HttpServletRequest;
import javax.annotation.security.PermitAll;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ResourceInfo;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

import io.jsonwebtoken.Claims;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class JwtTokenFilter implements ContainerRequestFilter {

	@Context
	private ResourceInfo resourceInfo;
	
	@Context
	private HttpServletRequest servletRequest;		// para incluir los claims en la petición
	
	@Override
	public void filter(ContainerRequestContext requestContext) {
		
		String path = requestContext.getUriInfo().getPath();
		
		// Comprobamos si la ruta tiene la anotación @PermitAll
		if (resourceInfo.getResourceMethod().isAnnotationPresent(PermitAll.class)) {
			return;
		}
		
		// rutas públicas
		if (path.equals("auth/login")) {
			return;	// no se controla la autorización para la operación login del endpoint de autorización (servicio REST)
		}
		
		// Implementación del control de autorización
		String authorization = requestContext.getHeaderString("Authorization");
		
		if (authorization == null || !authorization.startsWith("Bearer ")) {
			requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).entity("No se adjunta el token correctamente").build());
	
		} else {
			String token = authorization.substring("Bearer ".length()).trim();
			try {
				// Validar el token ...
				Claims claims = JwtUtils.validateToken(token);
				
				
				// Añadimos los claims a la petición HTTP -> Necesaria para extraer el usuario que hace la petición en UsuariosEndpoint
				this.servletRequest.setAttribute("claims", claims);
				
				
				
				// Extracción y comprobación de los roles
				Set<String> roles = new HashSet<>(Arrays.asList(claims.get("roles", String.class).split(",")));
				
				//Consulta si la operación está protegida por rol
				if (this.resourceInfo.getResourceMethod().isAnnotationPresent(RolesAllowed.class)) {
					
					String[] allowedRoles = resourceInfo.getResourceMethod().getAnnotation(RolesAllowed.class).value();
					
					if (roles.stream().noneMatch(userRole -> Arrays.asList(allowedRoles).contains(userRole))) {
						requestContext.abortWith(
							Response.status(Response.Status.FORBIDDEN).entity("no tiene rol de acceso").build());
					}
				}


			} catch (Exception e) {
				requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).entity(e.getMessage()).build());
			}
		}
	}
}
