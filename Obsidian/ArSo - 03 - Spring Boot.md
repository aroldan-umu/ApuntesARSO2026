
https://start.spring.io/

Ejemplo de creación de un proyecto Maven con Spring Boot:

Tomar la configuración para **Spring Boot 3** y adaptarla a la *versión 2.6.1*:

**Project Metadata**:
- Group: arso
- Artifact: encuestas-spring
- Name: encuestas-spring
- Description: Servicio Encuestas
- Package name: arso.encuestas
- Packaging: Jar o War (da igual)
- Java: 17 -> debe ajustarse en pom.xml

**pom.xml**:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<project xmlns="http://maven.apache.org/POM/4.0.0"
		 xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		 xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.6.1</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    
    <groupId>arso</groupId>
    <artifactId>proyecto-spring</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>RoldanMartinezAlvaro-SpringBoot</name>
    <description>Proyecto Spring Boot</description>

    <properties>
        <maven.compiler.target>${java.version}</maven.compiler.target>
        <maven.compiler.source>${java.version}</maven.compiler.source>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

**Dependencies**:
- Spring MVC
- Spring Data -> integra JPA
- Spring Security



**Base del proyecto** (*@SpringBootApplication*):

```java
@SpringBootApplication
public class EncuestasApp {
	public static void main(String[] args) throws Exception {
		SpringApplication.run(EncuestasApp.class, args);
	}
}
```

Se ejecuta el proyecto maven con goal: *spring-boot:run*

También puede haber **programas secundarios** (que necesitan utilizar el contexto de ejecución):

```java
public class ProgramaRepositorio {
	public static void main(String[] args) {
		ConfigurableApplicationContext contexto 
			= SpringApplication.run(EncuestasApp.class, args);
		// ...
		contexto.close();
	}
}
```

**Inversión de control** -> El framework Spring destaca por ofrecer un mecanismo de *inyección de dependencias*. Existen **anotaciones** como *@Component, @Service o @Bean* aplicables a clases o métodos que indican las instancias inyectables en otros componentes.

```java
@Service
public class ServicioEncuestas implements IServicioEncuestas {
	// ...
}
```

Se instanciará un objeto de la clase si en otro componente se solicita un objeto de tipo *ServicioEncuestas* o *IServicioEncuestas*. Por ejemplo,

+ Inyección en un **atributo**:
```java
@Autowired
private IServicioEncuentas servicio;
```

- Inyección en un **constructor**:
```java
@Autowired
public EncuestasController(IServicioEncuestas servicio) {
	this.servicio = servicio;
}
```


Para **programas secundarios** también podemos obtener los componentes a través del contexto de ejecución de Spring: 

```java
public static void main(String[] args) {
	ConfigurableApplicationContext contexto 
		= SpringApplication.run(EncuestasApp.class, args);
		
	IServicioEncuestas servicio = contexto.getBean(IServicioEncuestas.class);
	// ...
	contexto.close();
}
```


Creación explícita de componentes con clases `configuración`:
```java
@Configuration
public class DataSourceConfig {
	
	// inyección desde "application.properties"
	@Value("${DB_URL}")
	private String dbUrl;
	
	@Value("${DB_USERNAME}")
	private String dbUsername;
	
	@Value("${DB_PASSWORD}")
	private String dbPassword;

	@Bean
	public DataSource dataSource() {
		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setDriverClassName("org.h2.Driver");
		dataSource.setUrl(dbUrl);
		dataSource.setUsername(dbUsername);
		dataSource.setPassword(dbPassword);
		return dataSource;
	}
}
```

Con `application.properties` con la siguiente información:
```
db.url=...
db.username=...
db.password=...
```


### Sesión 7: Servicios REST

Sustituir la dependencia:

```xml
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter</artifactId>
</dependency>
```

por esta otra (que lanza un servidor Tomcat):

```xml
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-web</artifactId>
</dependency>
```



| Anotación Spring                   | Equivalente en JAX-RS            |
| ---------------------------------- | -------------------------------- |
| @RestController @RequestMapping    | @Path                            |
| @GetMapping                        | @Path + @GET                     |
| ... igual para el resto de métodos | @Path + @POST, etc...            |
| @PathVariable                      | @PathParam                       |
| @RequestBody                       | automático                       |
| @RequestParam                      | @QueryParam , @FormParam , etc.. |
