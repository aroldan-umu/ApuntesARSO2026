### Autenticación vs Autorización

- *Autenticación*: proceso que valida que un usuario es quien dice ser. Es el primer paso en cualquier proceso de seguridad.
- *Autorización*: proceso que concede al usuario permiso para acceder a un recurso o funcionalidad.

|                             | Authentication                                                    | Authorization                                                         |
| --------------------------- | ----------------------------------------------------------------- | --------------------------------------------------------------------- |
| Qué hace?                   | Verifica credenciales                                             | Concede o deniega permiso de acceso                                   |
| Cómo funciona?              | A través de contraseñas, biometría, códigos de un solo uso o apps | A través de configuraciones establecidas por los equipos de seguridad |
| Es visible al usuario?      | Sí                                                                | No                                                                    |
| Modificable por el usuario? | Parcialmente                                                      | No                                                                    |
| Cómo se mueven los datos?   | A través tokens de identificación (ID)                            | A través de tokens de acceso                                          |
IAM -> Identity and Access Management


### Token JWT

JSON Web Token : especificación que permite el intercambio fiable de información entre dos partes.

El token consta de tres apartados:
- **Encabezado**: indica el tipo y el algoritmo de firma:
```json
{
"alg": "HS256",
"typ": "JWT"
}
```

- **Cuerpo**: indica el usuario ( sub ) y cualquier otra información:
```json
{
"sub": "23242343",
"exp": 1740052591,
"name": "Juan",
"roles": "ADMIN,USER"
}
```

- **Firma**: se calcula utilizando el encabezado y el cuerpo codificado en Base64 y una clave secreta.

Herramienta https://jwt.io para visualizar tokens JWT.

IMPORTANTE! Las dos primeras partes codificadas y la firma se combinan para generar el token.

En la asignatura se utilizará la libería JWT oficial de Java - jjwt - (Java JWT):
```xml
<dependency>
	<groupId>io.jsonwebtoken</groupId>
	<artifactId>jjwt</artifactId>
	<version>0.9.1</version>
</dependency>
```

¿Cómo se generan los tokens JWT?

```java
Map<String, Object> claims = // el cuerpo del token

Date caducidad = Date.from(Instant.now().plusSeconds(3600)); // 1 hora de validez

String token = Jwts.builder().setClaims(claims)
							 .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
							 .setExpiration(caducidad) // debe ser Date
							 .compact();
```

**NOTA:** En los *claims* debe incluirse "**sub**" (Subject) con el identificador del usuario.
Adicionalmente se pueden introducir otras propiedades.
**NOTA:** La *SECRET_KEY* es la parte más sensible del código, de modo que debe custodiarse con mucho cuidado.


**¿Cómo se comprueba la validez?**

```java
Claims claims = Jwts.parser()
					.setSigningKey(SECRET_KEY)
					.parseClaimsJws(token)
					.getBody();
// Claims viene a ser un diccionario
```

- Si el token no es válido (formato o firma no es correcta) -> se notifica una excepción.
- En caso de que esté caducado, también se notifica un error.

### Emisión del token JWT en JAX-RS

El token se emite una vez que el usuario se ha autenticado:
- En el siguiente **ejemplo** se utiliza autenticación mediante usuario/contraseña.
- En un controlador con ruta "auth", se registra la operación "login":

```java
@POST
@Path("/login")
public Response login(@FormParam("username") String username,
					 @FormParam("password") String password) {

	// Verificar las credenciales y emisión del token
	Map<String, Object> claims = verificarCredenciales(username, password);
	
	if (claims != null) {
		String token = // generar el token
		return Response.ok(token).build();
	} else {
		return Response.status(Response.Status.UNAUTHORIZED)
					    .entity("Credenciales inválidas").build();
	}
}
```


¿Y cómo se solicita el token en base a esa operación REST?

```sh
curl -X POST -H "Content-Type: application/x-www-form-urlencoded" -d "username=juan&password=clave" http://localhost:8080/api/auth/login
```

NOTA: La respuesta del comando es el token.


¿Y luego cómo se utiliza para siguientes peticiones?

```sh
curl -X GET -H "Authorization: Bearer token_jwt" http://localhost:8080/api/actividades/1
```


### Control de autorización en JAX-RS

La aplicación debe comprobar en cada petición a un recurso protegido que el usuario tiene un token válido.

En JAX-RS se implementa con un filtro:

```java
@Provider
@Priority(Priorities.AUTHENTICATION)
public class JwtTokenFilter implements ContainerRequestFilter {
	
	@Override
	public void filter(ContainerRequestContext requestContext) {
		
		// Se recupera el tipo de ruta (pública o privada)
		String path = requestContext.getUriInfo().getPath();
				
		// Se permite el acceso a rutas públicas sin verificar token
		if (path.equals("auth/login") || path.equals("/otra")) {
			return; // no se controla la autorización
		}
		
		// Para el resto de rutas se procede a su verificación -
		// Implementación del control de autorización
		String authorization = requestContext.getHeaderString("Authorization");
		
		if (authorization == null || !authorization.startsWith("Bearer ")) {
			requestContext.abortWith(
				Response.status(Response.Status.UNAUTHORIZED).build()
			);
		} else {
			String token = authorization.substring("Bearer ".length()).trim();
			try {
			// Validar el token ...
			} catch (Exception e) { // Error de validación
				requestContext.abortWith(
				Response.status(Response.Status.UNAUTHORIZED).build());
			}
		}
	}
}
```

Más adelante se presenta una alternativa basada en anotaciones.

### Autorización basada en roles

En JAX-RS se ofrece la anotación *RolesAllowed* para indicar los roles de usuario que pueden ejecutar una operación:

```java
@POST
@Consumes(MediaType.APPLICATION_XML)
@RolesAllowed("PROFESOR")
public Response createActividad(Actividad actividad) throws Exception
```

En la emisión del token JWT debe incluirse una propiedad en los claims (por ejemplo, "roles") para incluir los roles del usuario autenticado en la aplicación.

El filtro debe controlar que el token del usuario tenga alguno de los roles permitidos (anotación)

Para procesar la anotación @RolesAllowed , el filtro requiere que sea inyectada la información del recurso que se ha solicitado:

```java
@Context
private ResourceInfo resourceInfo;
```

Control de autorización en el filtro:

```java

// Comprobamos si la ruta tiene la anotación @PermitAll
if (resourceInfo.getResourceMethod()
				.isAnnotationPresent(PermitAll.class)) {
	return;
}


Set<String> roles = new HashSet<>(Arrays.asList(
						claims.get("roles", String.class).split(",")
					));

// Consulta si la operación está protegida por rol
if (this.resourceInfo.getResourceMethod()
					 .isAnnotationPresent(RolesAllowed.class)) {

	String[] allowedRoles 
		= resourceInfo.getResourceMethod()
					  .getAnnotation(RolesAllowed.class).value();

	if (roles.stream()
			 .noneMatch(userRole -> Arrays.asList(allowedRoles)
			 .contains(userRole))) {

		requestContext.abortWith(
			Response.status(Response.Status.FORBIDDEN).build()
		);
	}
}
```


### Disponibilidad de la información del token

Es útil que la información del token esté disponible en el controlador REST.

Existen dos modos de establecer la información:
1. En el contexto de seguridad de JAX-RS: disponible para la aplicación, pero limitado en información.
2. En la petición HTTP: más flexible, pero limitada a la petición.

Es más común utilizar la opción 2, ¿cómo se implementa?
- En el filtro, inyectamos la petición HTTP y añadimos los claims:
```java
@Context
private HttpServletRequest servletRequest;
this.servletRequest.setAttribute("claims", claims);
```

En pom.xml se añade la dependencia:
```xml
<dependency>
	<groupId>javax.servlet</groupId>
	<artifactId>servlet-api</artifactId>
	<version>2.5</version>
	<scope>provided</scope>
</dependency>
```

En el controlador REST, también inyectamos la petición HTTP y se extrae la información:

```java
if (this.servletRequest.getAttribute("claims") != null) {
	Claims claims = (Claims) this.servletRequest.getAttribute("claims");
	
	System.out.println("Usuario autenticado: " + claims.getSubject());
	System.out.println("Roles: " + claims.get("roles"));
}
```