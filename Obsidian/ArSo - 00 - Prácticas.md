
Dejamos de utilizar repositorio y servicio para comenzar a usar los que proporciona Spring Boot.

#### Repositorio

`CrudRepository<S, ID>`:

```java
save(S entity)    // sirve para create y update
findById(ID id)   // devuelve un Optional
existById(ID id)
findAll()         // devuelve un iterable -> se recuperan poco a poco al iterar
deleteById(ID id) // y delete(T entity) -> debemos tener las dos
```

Implementación de repositorios concretos (o ad-hoc) donde *@NoRepositoryBean* significa que está *incompleto*:
```java
@NoRepositoryBean
public interface RepositorioEncuestas extends CrudRepository<Encuesta, String> {
	List<Encuesta> findByTitulo(String titulo);
	
	// Encuestas que contengan el parámetro en el título
	// ordenadas de forma ascendente por la propiedad cierre
	List<Encuesta> findByTituloContainingOrderByCierre(String titulo);
	
	// Encuestas fecha actual entre apertura y cierre
	List<Encuesta> findActivas();
}
```

Y *se completa* con su **implementación** (llama la atención que también es una interfaz):
- Aplica **convención de nombrado para la implementación de las consultas**.
```java
@Repository
public interface RepositorioEncuestasJPA 
	extends RepositorioEncuestas, JpaRepository<Encuestas, String> {

	// List<Encuesta> findByTitulo(String titulo); // -> implem. automática
	
	// Las operaciones complejas sí se deben especificar
	// Esta primera se nombra de forma que se puede deducir la query
	@Query("SELECT e FROM Encuesta e " +
	"WHERE e.titulo LIKE %:titulo% ORDER BY e.cierre")
	List<Encuesta> findByTituloContainingOrderByCierre(String titulo);
	// Esta segunda sí que hay que implementarla, no se puede obtener directam.
	@Query("SELECT e FROM Encuesta e " +
	"WHERE e.apertura < CURRENT_TIMESTAMP AND e.cierre > CURRENT_TIMESTAMP")
	List<Encuesta> findActivas();
}
```

*Están en JPA, pero podrían ser también en MongoDB!!!*


**En nuestro caso** (los dos repositorios anotados con @NoRepositoryBean -> incompleto): 
```java
@NoRepositoryBean
public interface RepositorioUsuarios extends CrudRepository<Usuario, String> {
	// introducimos las operaciones a medida
}
```

```java
@NoRepositoryBean
public interface RepositorioProductos extends CrudRepository<Producto, String> {
	// introducimos las operaciones a medida
}
```

**¿¿ RepositorioCategorías ??**


> ¿Y cómo se inyecta el repositorio en el servicio?

```java
@Service          // Servicio inyectable
@Transactional    // Todas las operaciones son transaccionales
public class ServicioEncuentas implements IServicioEncuestas {
	private RepositorioEncuestas repositorio;
	
	@Autowired
	public ServicioEncuestas(RepositorioEncuestas repositorio) {
		this.repositorio = repositorio;
	}
}
```



> Excepciones en los repositorios!! ¿Cómo se adaptan a Spring Boot?

Ahora ya no tenemos control sobre el repositorio, por lo que tenemos que controlar en el servicio los errores de la persistencia!!!

En Spring Boot, estoos errores se notifican con esta excepción:
`org.springframework.dao.DataAccessException`

Si queremos mantener las excepciones que ya tenía nuestro repositorio (RepositorioException) habría que capturar DataAccessException y lanzar RepositorioException.

No obstante, en el contexto de Spring *se podrían dejar escapar las excepciones runtime de tipo DataAccessException, pero sí controlar la entidad no encontrada utilizando*
`javax.persistence.EntityNotFoundException` 

Se puede hacer así: (*término médio: mantenemos EntidadNoEncontrada para evitar EntityNotFoundException pero prescindimos de RepositorioException*) --> MÁS FÁCIL!!!!

```java
public Encuesta getEncuesta(String id) 
	throws RepositorioException, EntidadNoEncontrada {
	
	if (id == null || id.isEmpty())
		throw new IllegalArgumentException("id: no debe ser nulo ni vacío");
		
	Optional<Encuesta> resultado = repositorio.findById(id);
	if (resultado.isPresent() == false)
		throw new EntidadNoEncontrada("No existe encuesta con id: " + id);
	else
		return resultado.get();
}
```



> ¿Qué opciones ofrece Spring Data para la persistencia?

- **JPA**
```java
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
```

- **MongoDB**  --> 
```java
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-data-mongodb</artifactId>
</dependency>
```

*Deberemos elegir el que se ajuste a nuestro repositorio actual para el proyecto o proyectos adaptados, mientras que utilizamos MongoDB para si se necesita alguno nuevo.*





Con **MongoDB**, las clases se anotarían así:
```java
@Document(collection = "encuestas")
public class Encuesta {
	@Id
	private String id;
	// ...
}
```

Y la implementación del repositorio cambia, ya que no se utiliza la anotación *@Repository*, hereda de *MongoRepository*, y requiere la *query en formato MongoDB*:
- También aplica **convención de nombrado para la implementación de las consultas**.
```java
public interface RepositorioEncuestasMongo
	extends RepositorioEncuestas, MongoRepository<Encuesta, String> {
	
	// List<Encuesta> findByTitulo(String titulo);
	
	// List<Encuesta> findByTituloContainingOrderByCierre(String titulo);
	
	@Query("{'apertura': {$lt: new Date()}, 'cierre': {$gt: new Date()}}")
	List<Encuesta> findActivas();
}
```