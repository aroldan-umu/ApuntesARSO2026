
**Sistemas reactivos** -> sistemas que confían en el *intercambio de mensajes asíncronos* para establecer fronteras entre componentes, lo que asegura bajo acoplamiento, aislamiento y transparencia de ubicación.

https://www.reactivemanifesto.org/es

**Protocolo AMQP** -> es el *protocolo de comunicación asíncrona* basado en colas de mensajes.

En primera instancia, utilizamos https://www.cloudamqp.com -> usaremos Docker

Conceptos básicos del protocolo AMQP:
- **Producer**
- **Exchange** -> Dado un mensaje (que contiene cierta información) consigue distribuirlo a la cola o colas correspondientes. Tiene el rol de distribuidor.
	- Modo *Direct*: por binding key 
	- Modo *Topic*: por routing pattern (el que vamos a usar)
	- Modo *Fanout*: una especie de lista de distribución (colas enlazadas)
- **Consumer** -> Dos modelos:
	- *Push*: recibes los avisos según van llegando los mensajes
	- *Pull*: Se reciben los mensajes cuando el consumidor revisa su cola (es más proactivo).



En el proyecto:

En RabbitMQ, la dependencia es distinta si se trata de un proyecto Java estándar o de un proyecto Spring.

#### Para Java estándar:

```xml
<dependency>
	<groupId>com.rabbitmq</groupId>
	<artifactId>amqp-client</artifactId>
	<version>5.8.0</version>
</dependency>
```


**Productor** de mensajes:

```java
// los mensajes se envían a un exchange
ConnectionFactory factory = new ConnectionFactory();
factory.setUri("amqps://...");

Connection connection = factory.newConnection();
Channel channel = connection.createChannel();

String mensaje = "hola";

// el mensaje se envía en binario, aunque se puede usar cualquier formato MIME
channel.basicPublish("amq.direct" /* exchange */, 
					 "arso" /* cola (si no existe desaparece)  */,
					 new AMQP.BasicProperties.Builder()
						// .contentType("application/json")
						.build(),
						mensaje.getBytes());
channel.close();
connection.close();
```

En la web de administración podemos consultar los mensajes depositados en la cola.


**Consumidor** de mensajes (en el ejemplo -> modelo push):

*No es tal cual, en un escenario real no se crea un objeto anónimo*

```java
// confirmación de entrega (false -> confirmámos explícitamente cuándo se borra el mensaje de la cola)
boolean autoAck = false;

// registramos el consumidor y la cola de la que debe obtener los mensajes
channel.basicConsume("arso-test" /* cola */, 
					 autoAck, /* confirma? */
					 "arso-consumidor" /* id consumer */,
	
	// objeto anónimo -> sería conveniente sacarlo a otra clase
	new DefaultConsumer(channel) {
	
		// código del consumidor (procesa los mensajes - callback) 
		@Override
		public void handleDelivery(String consumerTag, // 1 consumidor : N tags
								   Envelope envelope, // metadatos
								   AMQP.BasicProperties properties, 
								   byte[] body) throws IOException {
			
			String routingKey = envelope.getRoutingKey(); // permite obtener el origen del mensaje
			String contentType = properties.getContentType();
			long deliveryTag = envelope.getDeliveryTag(); // para confirmación
			
			String contenido = new String(body); // body en binario
			System.out.println(contenido);
			
			// Confirma el procesamiento
			channel.basicAck(deliveryTag, false);
		}
	}
);
```

**Mensajes estructurados**

El **envío** de un *mensaje estructurado en XML o JSON* requiere convertir el
documento a una cadena de texto y posteriormente a bytes.
- Para el **consumo** del mensaje se haría a la inversa.

Habitualmente JSON-B o JSON-P, Jackson, Gson, ... (para XML es un poco más complejo - marshall/unmarshall)


**Declaración de un Exchange** (- no corresponde ni al productor ni al consumidor -):

```java
String exchangeName = "arso-exchange";
boolean durable = true;

channel.exchangeDeclare(exchangeName, "direct", durable);
```

**Declaración de una Cola** (- corresponde al consumidor declarar sus colas -):

```java
final String exchangeName = "arso-exchange";
final String queueName = "arso-queue";
final String bindingKey = "arso";

boolean durable = true;
boolean exclusive = false;
boolean autodelete = false;
Map<String, Object> properties = null; // sin propiedades
channel.queueDeclare(queueName, durable, exclusive, autodelete, properties);

// enlazamos la cola con el exchange
channel.queueBind(queueName, exchangeName, bindingKey);
```

La cola debe estar sí o sí enlazada a un exchange para recibir mensajes.




#### Para un proyecto Spring:


En application.properties:
```
spring.rabbitmq.addresses=amqp://...
```

En pom.xml:
```xml
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-amqp</artifactId>
</dependency>

<!-- y serialización JSON con Jackson (no necesario si starter-web) -->
<dependency>
	<groupId>com.fasterxml.jackson.core</groupId>
	<artifactId>jackson-databind</artifactId>
</dependency>
<!-- tipos temporales LocalDate,LocalDateTime (no necesario si starter-web) -->
<dependency>
	<groupId>com.fasterxml.jackson.datatype</groupId>
	<artifactId>jackson-datatype-jsr310</artifactId>
</dependency>
```


```java
@Configuration
public class RabbitMQConfig {
	public static final String QUEUE_NAME = "arso-queue";
	public static final String EXCHANGE_NAME = "arso-exchange"
	public static final String BINDING_KEY = "arso";
	public static final String ROUTING_KEY = "arso";
	
	@Bean
	public DirectExchange exchange() {
		return new DirectExchange(EXCHANGE_NAME);
	}
	
	@Bean
	public Queue queue() {
		boolean durable = true;
		boolean exclusive = false;
		boolean autodelete = false;
		return new Queue(QUEUE_NAME, durable, exclusive, autodelete);
	}
	
	@Bean
	public Binding binding(Queue queue, Exchange exchange) {
		
		Map<String, Object> propiedades = null;
		
		// enlaza la cola con el exchange y las propiedades que queramos
		return BuildingBuilder.bind(queue)
							  .to(exchange).with(BINDING_KEY).and(propiedades);
	}
	
	// se utiliza en rabbitTemplate, que es el importante
	@Bean
	public MessageConverter jsonMessageConverter() {
		ObjectMapper object = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
		objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
		
		return new Jackson2JsonMessageConverter(objectMapper);
	}
	
	@Bean
	public RabbitTemplate rabbitTemplate(
		ConnectionFactory connectionFactory, // de application.properties
		MessageConverter converter) {
		
		RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
		rabbitTemplate.setMessageConverter(converter);
		return rabbitTemplate;
	}
}
```


¿Y cómo se publica un evento en el canal?

Publicador:

```java
@Component
public class PublicadorEventos {

	@Autowired
	private RabbitTemplate rabbitTemplate;
	
	public void emitirEvento(Object evento) {
		// convertAndSend lo convierte a JSON
		rabbitTemplate.convertAndSend(
			RabbitMQConfig.EXCHANGE_NAME,
			RabbitMQConfig.ROUTING_KEY,
			evento
			)
	}
}
```

Consumidor:

```java
@Component
public class EventListener {

	@RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
	public void handleEvent(Message mensaje) {
		System.out.println("Mensaje recibido: " + mensaje);
		// Message también tiene propiedades (como la clave de enrutamiento)
		
		String body = new String(mensaje.getBody());
		System.out.println("Evento:" + body);
	}
}
```



Ejemplos:
- Para el *proyecto Java estándar* podemos encontrar un ejemplo en `rabbitmq`
- Para el *proyecto Spring* podemos encontrar un ejemplo en `encuestas-spring` en el paquete encuestas.test.rabbitmq

