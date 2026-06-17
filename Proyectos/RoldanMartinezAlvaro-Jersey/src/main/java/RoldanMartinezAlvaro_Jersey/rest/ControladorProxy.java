package RoldanMartinezAlvaro_Jersey.rest;

import java.util.UUID;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.google.gson.JsonObject;

import RoldanMartinezAlvaro_Jersey.puertos.PublicadorEventos;
import RoldanMartinezAlvaro_Jersey.puertos.ClienteDirectorio;
import RoldanMartinezAlvaro_Jersey.adaptadores.ClienteDirectorioRetrofit;
import RoldanMartinezAlvaro_Jersey.adaptadores.PublicadorEventosRabbitMQ;
import RoldanMartinezAlvaro_Jersey.eventos.EventoCrearFichero;
import RoldanMartinezAlvaro_Jersey.rest.dto.ResumenItemDTO;
import RoldanMartinezAlvaro_Jersey.rest.dto.request.CrearFicheroRequest;


@Path("ficheros")
public class ControladorProxy {

	private PublicadorEventos productor = new PublicadorEventosRabbitMQ();
	
	private ClienteDirectorio clienteDirectorio = new ClienteDirectorioRetrofit();
	
	
	// curl -X POST http://localhost:8080/api/ficheros -H "Content-Type: application/json" -d '{"nombre": "prueba.txt", "contenido": "Hola mundo"}'
	
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public Response crearFichero(CrearFicheroRequest request) throws Exception {
	
		String solicitudId = UUID.randomUUID().toString();
		
		EventoCrearFichero evento = new EventoCrearFichero(solicitudId, request.getNombre(), request.getContenido());
		  
		productor.publicarEvento(evento);
	
		// Creamos mensaje de solicitud enviada con GSON
		JsonObject json = new JsonObject();
		json.addProperty("solicitudId", solicitudId);
		json.addProperty("mensaje", "Solicitud de creación enviada");

		return Response.accepted(json.toString()).build();
		
	}
	
	
	// curl -X GET http://localhost:8080/api/ficheros/miarchivo.txt
	
	@GET
	@Path("/{nombre}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response obtenerFichero(@PathParam("nombre") String nombre) throws Exception {
		ResumenItemDTO fichero = clienteDirectorio.obtenerFichero(nombre);
		return Response.ok(fichero).build();
	}
}
