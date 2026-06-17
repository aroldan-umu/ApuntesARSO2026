
La **pasarela de API** es el componente que da acceso a una aplicación basada en microservicios. Su *rol* es encaminar las peticiones a los servicios y devolver las respuestas (**proxy inverso**).

Se pueden implementar procesos de autenticación en un solo punto (y no en cada componente - microservicio -), así como de la emisión y validación de los tokens.

También puede tener otros roles: monitorización, logs, etc..

*Netflix Zuul* (antecesor de Gateway) - es más sencillo - :


Dependencia en *pom.xml* (debe ser *spring-boot-starter-web*):

```xml
<dependency>
	<groupId>org.springframework.cloud</groupId>
	<artifactId>spring-cloud-starter-netflix-zuul</artifactId>
	<version>2.2.10.RELEASE</version> <!-- versión fija -->
</dependency>
```

```java
@SpringBootApplication
@EnableZuulProxy  // habilita el proxy inverso
public class Pasarela {

	public static void main(String[] args) {
		SpringApplication.run(Pasarela.class, args);
	}
}
```

Y modificación del fichero *application.properties*:

```
server.port = 8090;
spring.application.name = pasarela

zuul.sensitiveHeaders =

zuul.routes.actividades.path = /actividades/**
zuul.routes.actividades.url = http://localhost:8080/api/actividades/
```

Utiliza el puerto 8090 para que no haya colisión con los componentes de la aplicación.

En el ejemplo, estamos indicando que todas las peticiones que lleguen a la pasarela a la ruta /actividades (con cualquier nivel de profundidad) se mapeen directamente a http://localhost:8080/api/actividades/ (se le añade la extensión o profundidad)

Las rutas:
- zuul.routes.actividades.path
- zuul.routes.actividades.url
suelen utilizarse a través de variables de entorno, por ejemplo,
	ZUUL_ROUTES_MICROSERVICIO1_PATH (para la primera)
lo que es conveniente, por ejemplo, cuando usamos Docker.

Ejemplo proyecto `pasarela` (que mapea al proyecto `bookle-v2`)



