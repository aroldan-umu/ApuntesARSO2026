
JAX-RS es la **especificación Java**, basada en el uso de anotaciones, **para** el desarrollo de **servicios REST**.

Existen **diferentes implementaciones**: *Jersey* (usaremos la *versión 2.X*), RestEasy, etc..

El *servicio REST* se implementa como **adaptador** del **puerto** definido en la *interfaz del servicio de aplicación* (en este ejemplo el puerto sería *IServicioBookle*):

```Java
@Path("actividades")
public class BookleControladorRest {
	private IServicioBookle servicio = ...;
	// ...
}
```

donde *@Path* establece el fragmento de URL del servicio (en plural) - en su totalidad compuesta por **Path del servicio +** *Path relativo* -, y el *servicio de aplicación* se obtiene de una factoría.

Parámetros: 
- En el cuerpo
- En el path de la URL
- En la parte query de la URL
- En la cabecera HTTP

Todas las operaciones dejan escapar **excepciones**: ``throws Exception``. Suelen ser de tres tipos:  fallo en *precondiciones* (IllegalArgumentException), fallo en el *repositorio* (RepositoryException) y fallo de *entidad no encontrada* (EntidadNoEncontradaException).

**Operaciones (ejemplo completo)**:

```Java
// Cuidado con los imports, deben ser todos del paquete javax.ws.rs.*;

@Path("actividades")
public class BookleControladorRest {
	private IServicioBookle servicio // se recupera de una factoría
			= FactoriaServicios.getServicio(IServicioBookle.class);
	// ...
	@Context
	private UriInfo uriInfo;

	@GET
	@Path("/{id}")
	@Produces(MediaType.APPLICATION_XML)
	public Response getActividad( @PathParam("id") String id ) throws Exception {
		return Response.status(Response.Status.OK)
					   .entity(servicio.recuperar(id)) // método adaptado
					   .build();
	}
	
	@PUT
	@Path("/{id}")
	@Consumes(MediaType.APPLICATION_XML)
	public Response update(@PathParam("id") String id
						 , Actividad actividad // llega en el cuerpo (anotada)
	) throws Exception {
		if (!id.equals(actividad.getId()))
			throw new IllegalArgumentException("El identificador no coincide: " + id);
		servicio.actualizar(actividad);  // método adaptado
		return Response.status(Response.Status.NO_CONTENT)
					   .build();
	}

	@DELETE
	@Path("/{id}")
	public Response removeActividad(@PathParam("id") String id) throws Exception {
		servicio.borrar(id);  // método adaptado
		return Response.status(Response.Status.NO_CONTENT)
					   .build();
	}
	
	@POST
	@Consumes(MediaType.APPLICATION_XML)
	public Response createActividad(Actividad actividad) throws Exception {
		
		// El servicio le asigna un identificador
		String id = servicio.crear(actividad);  // método adaptado
		
		// Se extiende la URL de la petición con el id anterior
		URI nuevaURL = this.uriInfo.getAbsolutePathBuilder()
								   .path(id)
								   .build();
		// Respuesta 201 + "location" en la cabecera con la nueva URL
		return Response.created(nuevaURL)
					   .build();
	}
}
```


**Ejemplo avanzado**:
- **Path**: */actividades/{id}/agenda/{fecha}/turnos/{indice}/reserva*
- **Método**: *POST*
- **Contenido de la petición**: *alumno, email*
- **Código de retorno**: *NO_CONTENT*

```Java
@POST
@Path("/{id}/agenda/{fecha}/turnos/{indice}/reserva")
public Response reservar(
						// PathParam -> en la ruta principal
						@PathParam("id") String id,
						@PathParam("fecha") String fecha,
						@PathParam("indice") int indice, // convers. automática
						// FormParam -> como diccionario
						@FormParam("alumno") String alumno,
						@FormParam("email") String email
						
	) throws Exception {

	LocalDate fechaDate = null;
	try {
		fechaDate = LocalDate.parse(fecha);  // convers. manual
	} catch (DateTimeParseException e) {
		throw new IllegalArgumentException(e);
	}
	servicio.reservar(id, fechaDate, indice, alumno, email);
	return Response.status(Response.Status.NO_CONTENT)
				   .build();
}
```

**Pruebas** con *cURL*: --> el path del servicio se configura en `web.xml`
- **@GET** */actividades/{id}*
```bash
curl http://localhost:8080/api/actividades/1
```

- **@PUT** */actividades/{id}*
```bash
curl -i -X PUT -H "Content-type: application/xml" -d @test-files/1.xml
http://localhost:8080/api/actividades/1
```

- **@DELETE** */actividades/{id}*
```bash
curl -i -X DELETE http://localhost:8080/api/actividades/1
```

- **@POST** */actividades*
```bash
curl -i -X POST -H "Content-type: application/xml" -d @test-files/1.xml
http://localhost:8080/api/actividades/
```

- **@POST** */actividades/{id}/agenda/{fecha}/turnos/{indice}/reserva*
```bash
curl -i -X POST --data "alumno=Pepe&email=pepe@um.es"
http://localhost:8080/api/actividades/1/agenda/2026-02-07/turno/1/reserva
```


##### Ejemplos Tema 2: Servicios REST - JAX-RS

**Paso 1**. Actualización del fichero `pom.xml`

- Actualización del empaquetado del proyecto:

```xml
 <packaging>war</packaging> <!-- REST -->
```

- Dependencias de Jersey (implementación de JAX-RS):

```xml
	<dependency>
		<groupId>org.glassfish.jersey.containers</groupId>
		<artifactId>jersey-container-servlet</artifactId>
		<version>2.41</version>
	</dependency>

	<dependency>
		<groupId>org.glassfish.jersey.inject</groupId>
		<artifactId>jersey-hk2</artifactId>
		<version>2.41</version>
	</dependency>
```

- Dependencias de los serializadores XML y JSON para Jersey:

```xml
	<dependency>
		<groupId>org.glassfish.jersey.media</groupId>
		<artifactId>jersey-media-jaxb</artifactId>
		<version>2.41</version>
	</dependency>
	<dependency>
		<groupId>org.glassfish.jersey.media</groupId>
		<artifactId>jersey-media-json-gson</artifactId>
		<version>2.41</version>
	</dependency>
```

- En la sección `plugins`, incluir el _plugin_ de **Jetty**:

```xml
	<build>
	    <pluginManagement>
	        <plugins>
                <plugin>
                    <groupId>org.eclipse.jetty</groupId>
                    <artifactId>jetty-maven-plugin</artifactId>
                    <version>9.4.53.v20231009</version>
                </plugin>
            </plugins>
        </pluginManagement>
	</build>
```

**Paso 2**: Introducir el fichero `web.xml` para la configuración del servicio REST

- En la carpeta `src/main` crear las carpetas `webapp/WEB-INF`.
    
- Dentro de la carpeta `WEB-INF` copiar el fichero `web.xml` con la configuración de Jersey:
    
    - En Aula Virtual está disponible un fichero [web.xml](https://aulavirtual.um.es/access/content/group/3876_G_2025_N_N/pr%C3%A1cticas/web.xml) con la configuración específica para el proyecto _bookle_.
    - **Nota**: En otros proyectos hay que cambiar el valor del parámetro `jersey.config.server.provider.packages` con la ubicación del controlador REST.
- El servicio se pone en un funcionamiento con el objetivo `jetty:run` de Maven.


