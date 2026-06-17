package segundum.rest;

import java.net.URI;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import io.jsonwebtoken.Claims;
import segundum.mapper.UsuarioMapper;
import segundum.rest.Listado.ResumenExtendido;
import segundum.rest.request.AltaUsuarioRequest;
import segundum.rest.request.ModificarUsuarioRequest;
import segundum.servicio.IServicioUsuarios;
import segundum.servicio.UsuarioResumen;
import servicio.FactoriaServicios;

@Path("usuarios")
public class UsuariosEndpoint {

	private IServicioUsuarios servicio = FactoriaServicios.getServicio(IServicioUsuarios.class);
	
	@Context
	private UriInfo uriInfo;
	
	@Context
	private HttpServletRequest servletRequest;
	
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@PermitAll	// Alta de usuario: pública, no requiere control de autorización
	public Response registrarUsuario(AltaUsuarioRequest request) throws Exception {
		
		// El servicio le asigna un identificador
		String id = servicio.altaUsuario(request.getEmail(),
										 request.getNombre(), 
										 request.getApellidos(),
										 request.getClave(), 
										 request.getFechaNacimiento() != null ? LocalDate.parse(request.getFechaNacimiento()) : null,
										 request.getTelefono());
				
		// Se extiende la URL de la petición con el id anterior
		URI nuevaURL = this.uriInfo.getAbsolutePathBuilder()
								   .path(id)
								   .build();
		
		// Respuesta 201 + "location" en la cabecera con la nueva URL
		return Response.created(nuevaURL).build();
		
	}
	
	
	// export TOKEN_JWT="eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJBbHZhcm8iLCJyb2xlcyI6IkFETUlOIiwiZXhwIjoxNzgxNDY1ODE5fQ.282OKWo3AWjCtL6KPp_2q5sdm1vFMkoq6Imt2vqt9mk"
	// curl -X GET -H "Authorization: Bearer $TOKEN_JWT" http://172.29.16.1:8080/api/usuarios/1
	
	@GET
	@Path("/{id}")
	@Produces(MediaType.APPLICATION_JSON)
	@RolesAllowed("USUARIO")
	// Recuperación de usuario: usuario autenticado y con rol "USUARIO"
	public Response obtenerUsuario(@PathParam("id") String id) throws Exception {
		return Response.status(Response.Status.OK)
					   .entity(UsuarioMapper.toDTO(servicio.getUsuario(id)))
					   .build();
	}
	
	@PATCH
	@Path("/{id}")
	@RolesAllowed("USUARIO")
	// Modificar usuario: usuario autenticado y con rol "USUARIO". Además, solo el usuario podrá modificar sus datos.
	public Response modificarUsuario(@PathParam("id") String id, ModificarUsuarioRequest request) throws Exception {
		
		if (this.servletRequest.getAttribute("claims") == null) {
			return Response.status(Response.Status.UNAUTHORIZED).entity("No se encuentran los claims").build();
		}
		
		Claims claims = (Claims) this.servletRequest.getAttribute("claims");

		String usuarioId = servicio.getUsuarioIdByEmail(claims.getSubject());
			
		if (usuarioId == null) {
			return Response.status(Response.Status.FORBIDDEN).entity("No se adjunta un username válido en el token").build();
		}
			
		if (!usuarioId.equals(id)) {
			return Response.status(Response.Status.FORBIDDEN).entity("Solo el usuario puede modificar sus propios datos").build();
		}
				
		servicio.modificarUsuario(id, 
				  request.getNombre(), 
				  request.getApellidos(), 
				  request.getClave(), 
				  request.getFechaNacimiento() != null ? LocalDate.parse(request.getFechaNacimiento()) : null, 
				  request.getTelefono());
				
		return Response.status(Response.Status.NO_CONTENT).build();
	}
	
	@GET
	@Produces({ MediaType.APPLICATION_JSON})
	@RolesAllowed("USUARIO")
	// Listado de usuarios: usuario autenticado y con rol "USUARIO".
	public Response resumenUsuarios() throws Exception {
		
		List<UsuarioResumen> resultado = servicio.getResumenUsuarios();
		
		LinkedList<ResumenExtendido> extendido = new LinkedList<>();
		for (UsuarioResumen actividadResumen : resultado) {
			ResumenExtendido resumenExtendido = new ResumenExtendido();
			resumenExtendido.setResumen(actividadResumen);

			// Construir la URL
			String id = actividadResumen.getId();
			URI nuevaURL = this.uriInfo.getAbsolutePathBuilder().path(id).build();
			resumenExtendido.setUrl(nuevaURL.toString());

			extendido.add(resumenExtendido);
		}
		Listado listado = new Listado();
		listado.setUsuario(extendido);
		return Response.ok(listado).build();
	}	
}
