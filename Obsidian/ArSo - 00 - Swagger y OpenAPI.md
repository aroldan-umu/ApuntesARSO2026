
https://swagger.io/tools/swagger-editor

Nosotros lo haremos directamente desde Spring

¿Cómo la obtenemos?

Incluimos la dependencia en *pom.xml*:

```xml
<dependency>
	<groupId>org.springdoc</groupId>
	<artifactId>springdoc-openapi-ui</artifactId>
	<version>1.5.10</version>
</dependency>
```

En el paquete rest creamos la clase OpenApiConfig:

```java
@Configuration
public class OpenApiConfig {

@Bean
public OpenAPI openApi() {
	return new OpenAPI().info(new Info()
						.title("Servicio de Encuestas")
						.description("Gestión de escuestas")
						.version("1.0.0"));
	}
}
```


Se crea una interfaz donde se incluyan las anotaciones openAPI:

```java
public interface EncuestasApi {

	@Operation(summary = "Obtener encuesta", description = "Obtiene una encuesta por su id")
	@GetMapping("/{id}")
	public EntityModel<EncuestaDto> getEncuestaById(@PathVariable String id)
	throws Exception;
	// ...
}
```


Y anotamos los DTOs:

```java
@Schema(description = "DTO de la entidad Encuesta")
public class EncuestaDto {
	
	@Schema(description = "Identificador de la encuesta")
	private String id;
	
	@Schema(description = "Título de la encuesta",
			example = "Fechas examen")
	private String titulo;
	// ..
}
```