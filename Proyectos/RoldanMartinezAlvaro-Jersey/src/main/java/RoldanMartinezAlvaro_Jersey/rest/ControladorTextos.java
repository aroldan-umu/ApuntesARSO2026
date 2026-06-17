package RoldanMartinezAlvaro_Jersey.rest;

import java.net.URI;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import RoldanMartinezAlvaro_Jersey.excepciones.EntidadNoEncontrada;
import RoldanMartinezAlvaro_Jersey.mapper.TextoMapper;
import RoldanMartinezAlvaro_Jersey.rest.dto.request.ModificarTextoRequest;
import RoldanMartinezAlvaro_Jersey.rest.dto.request.RegistrarTextoRequest;

@Path("textos")
public class ControladorTextos {

	private static Map<String, LocalDate> fechas = new HashMap<>();
	private static Map<String, String> textos = new HashMap<>();
	
	static {
	      fechas.put("1", LocalDate.now());
	      textos.put("1", "texto inicial");
	}
	
	private static int nextId = 2;	// comienza en el 2 porque el 1 se incluye a mano para las pruebas
	
	@Context
	private UriInfo uriInfo;
	

	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public Response registrarTexto(RegistrarTextoRequest request) throws Exception {
		
		fechas.put(String.valueOf(nextId), LocalDate.now());
		textos.put(String.valueOf(nextId), request.getTexto());
		
		// Se extiende la URL de la petición con el id anterior
		URI nuevaURL = this.uriInfo.getAbsolutePathBuilder()
								   .path(String.valueOf(nextId))
								   .build();
		nextId++;
		
		// Respuesta 201 + "location" en la cabecera con la nueva URL
		return Response.created(nuevaURL).build();
		
	}
	
	@GET
	@Path("/{id}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response obtenerTexto(@PathParam("id") String id) throws Exception {
		if (!textos.containsKey(id)) {
			throw new EntidadNoEncontrada("No se encuentra el texto con el id");
		}
		return Response.status(Response.Status.OK)
					   .entity(TextoMapper.toDTO(textos.get(id), fechas.get(id)))
					   .build();
	}
	
	
	@PUT
	@Path("/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response modificarTexto(@PathParam("id") String id, ModificarTextoRequest request) throws Exception {
		if (!textos.containsKey(id)) {
			throw new EntidadNoEncontrada("No se encuentra el texto con el id");
		}
		textos.put(id, request.getTexto());	
		return Response.status(Response.Status.NO_CONTENT).build();
	}
}
