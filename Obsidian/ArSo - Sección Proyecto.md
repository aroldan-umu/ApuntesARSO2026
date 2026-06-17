## Tarea 10

El objetivo de este ejercicio es la introducción de un nuevo microservicio en la arquitectura de la aplicación SegundUM que se encargue de la gestión de valoraciones de los usuarios en el contexto de las compraventas en las que están implicados. El nuevo microservicio debe ser implementado con la **plataforma .NET**.

El ejercicio consta de dos partes. En la primera se presenta el modelo de dominio y funcionalidad del microservicio. En la segunda parte se indica cómo afecta la introducción de este microservicio, en concreto el envío de eventos, a otros componentes de la arquitectura.

### 1. Microservicio Valoraciones

La información que se registra de una valoración es la siguiente:

- id valoración (asignado automáticamente)
- id de la compraventa
- id usuario que valora
- id usuario valorado
- rol usuario valorado (comprador o vendedor)
- puntuación (número entero entre 1 y 5)
- comentario (opcional)

La persistencia del modelo será en MySQL haciendo uso de la tecnología de acceso a datos de .NET Entity Framework Core.

La funcionalidad que ofrece el servicio es la siguiente:

- Registrar una valoración para un vendedor. Tiene como parámetros el id de la compraventa, el id de usuario comprador, la puntuación y el comentario. En primer lugar, se comprueba que no se haya emitido una valoración previa para la compraventa realizada por el usuario comprador. En caso de no existir, comprueba, en segundo lugar, que el usuario que emite la valoración (comprador) sea efectivamente el comprador de la compraventa. Para ello recupera la información de una compraventa del microservicio _Compraventas_. Una vez superadas las comprobaciones, se crea una valoración y se registra.
- Registrar una valoración para un comprador. Método análogo al anterior, con la diferencia de que es el usuario vendedor quien valora a un comprador.
- Consultar las valoraciones de un usuario como vendedor.
- Consultar las valoraciones de un usuario como comprador.
- Recuperación de una valoración.

**Nota**: para las operaciones de registro es necesario que el microservicio _Compraventas_ ofrezca una nueva operación para obtener una compraventa por identificador. Para simplificar la comunicación, esta operación será declarada pública.

La funcionalidad deberá ser implementada siguiendo los principios de diseño estudiados en la asignatura: arquitectura hexagonal, inyección de dependencias, repositorios, etc.

El microservicio ofrece la funcionalidad a través de un **API Web** usando el **enfoque de API mínima** que será desarrollada conforme a los criterios estudiados en la asignatura (patrón DTO, listados con enlaces a los recursos, manejadores globales de errores, OpenAPI).

Como simplificación, este microservicio no realizará control de autorización. Además, no es necesario procesar el token JWT para obtener el identificador del usuario que realiza la valoración. Esa información formará parte del DTO de la petición.

### 2. Evento Valoración Creada

El microservicio _Valoraciones_ se encarga de notificar el evento "valoración creada" a la aplicación. Este evento es de interés para el microservicio _Usuarios_ que mantiene un resumen de las valoraciones de un usuario.

En el modelo de dominio del microservicio _Usuarios_ se introducirán nuevas propiedades en el concepto Usuario:

- Número de valoraciones recibidas como comprador.
- Número de valoraciones recibidas como vendedor.
- Valoración media como comprador (número real entre 1 y 5).
- Valoración media como vendedor (número real entre 1 y 5).

El microservicio _Usuarios_ consume el evento "valoración creada" actualizando las propiedades anteriores del usuario que ha sido valorado.

### Despliegue en Docker

El microservicio _Valoraciones_ debe ser desplegado en Docker junto al resto de la aplicación.

### Valoración del ejercicio

Este ejercicio es opcional. Se valora como una bonificación en la nota del proyecto de hasta **1,5 puntos**. La nota máxima del proyecto es 10 puntos, incluyendo la bonificación. No se exige una nota mínima para aplicar la bonificación.

## Tarea 9

### Puesta en marcha con Docker

La aplicación debe ponerse en funcionamiento con la herramienta _Docker Compose_. Por tanto, tras clonar el repositorio del proyecto, la aplicación se pondrá en marcha con el comando `docker-compose up -d`.

Los componentes (servicios) de la aplicación son los siguientes:

- usuarios: microservicio para la gestión de los usuarios.
- productos: microservicio para la gestión de productos.
- compraventas: microservicio para la gestión de compraventas de productos.
- pasarela: componente que representa el punto de acceso al backend de la aplicación.

Adicionalmente, también se desplegarán instancias de los sistemas gestores de bases de datos (MySQL, MongoDB) y del sistema de mensajería RabbitMQ. En relación a la base de datos, nótese que cada microservicio gestiona su propia base de datos, lo cual no significa que se desplieguen varias instancias del mismo sistema gestor. Por ejemplo, se puede tener una sola instancia de MySQL que tenga una base de datos para el servicio Usuarios y otra base de datos para Productos.

**Nota 1**: todos los componentes deben ser construidos desde el código fuente utilizando las instrucciones de los ficheros `Dockerfile` de cada uno.

**Nota 2**: la configuración de los componentes de la aplicación debe realizarse utilizando variables de entorno que serán establecidas en el fichero _Docker Compose_

**Nota 3**: en el servicio con persistencia JPA, el fichero `persistence.xml` debe situarse en la carpeta `META-INF` dentro de la carpeta `resources` del proyecto Maven.

### Pruebas con Postman

Las pruebas organizadas en una colección de Postman deben ser exportadas en formato JSON y adjuntadas a la tarea de Aula Virtual. También se adjuntará un entorno de Postman para hacer las pruebas.

## Tarea 8

### 1. Control de autorización en los microservicios Spring Boot

En los dos microservicios implementados con Spring Boot se implementará el control de **autorización** con roles y JWT. Nótese que la autenticación y el control de la validez del token quedará a cargo de la pasarela (siguiente ejercicio).

Microservicio _Compraventas_:

- Compraventa de un producto. Usuario registrado (rol USUARIO). Además, el usuario que solicita la operación es el comprador.
- Recuperar las compras de un usuario. Usuario registrado (rol USUARIO) y que sea el usuario que realiza la consulta.
- Recuperar las ventas de un usuario. Usuario registrado (rol USUARIO) y que sea el usuario de la consulta.
- Recuperar las compraventas entre un comprador y un vendedor. Usuario registrado (rol ADMINISTRADOR).

Microservicio _Productos_:

- Recuperar categorías raíz. Pública.
- Recuperar descendientes de una categoría. Pública.
- Alta de un producto. Usuario registrado (rol USUARIO). El usuario que la solicita debe ser el propietario.
- Asignar lugar de recogida. Usuario registrado (rol USUARIO) y propietario del producto.
- Modificar datos de un producto. Usuario registrado (rol USUARIO) y propietario del producto.
- Recuperar producto. Pública.
- Añadir visualización. Pública.
- Historial del mes. Pública.
- Buscar productos a la venta. Pública.

### 2. Pasarela

El backend de la aplicación incorpora un componente que tiene el rol de **pasarela de API**. Para implementar la pasarela se hará uso del componente **Zuul** de Netflix en un proyecto Spring Boot. El proyecto tendrá el nombre `pasarela`.

Además, la pasarela estará a cargo de la **autenticación** de los usuarios. Se ofrecerá una ruta para autenticación con usuario/contraseña ("auth/login") y además se incluirá la autenticación con **GitHub** utilizando OAuth2. En ambos casos se producirá un token JWT. Nótese que la información para generar el token se obtendrá del microservicio _Usuarios_. Para permitir que un usuario pueda utilizar indistintamente ambos métodos de autenticación, los datos del usuario deben almacenar tanto el usuario/contraseña como el identificador de GitHub.

El resultado de la autenticación será un documento JSON con los siguientes campos:

- token: contiene el token JWT.
- identificador del usuario.
- nombre completo del usuario.
- roles.

La información anterior se facilita para que la aplicación web (frontend) pueda conocer la información básica del usuario sin necesidad de realizar una petición posterior al backend.

El control de autorización será realizado por los microservicios (ejercicio anterior y tarea 5). Es decir, los microservicios reciben el token JWT para comprobar que el usuario esté autorizado para el acceso a las operaciones. Nótese que para leer el contenido de un token no es necesario utilizar el secreto con el que ha sido firmado. La validez del token es controlada por la pasarela.

**Nota 1**: la pasarela se comunicará con el microservicio _Usuarios_ utilizando una interfaz _Retrofit_. Como simplificación, la operación para verificar las credenciales será pública.

**Nota 2**: en el servicio implementado con JAX-RS se deshabilitará el controlador "auth" encargado de la autenticación y de la emisión del token. Esa tarea ahora corresponde a la pasarela.

**Nota 3**: para facilitar la integración del trabajo con el frontend, se aconseja que el token sea enviado también como una cookie http-only (no accesible por JavaScript). Esto evita que el código del frontend tenga que almacenar el token y enviarlo en cada petición. Al recibir el token en una cookie, el navegador se encargar de enviarla automáticamente. Nótese que habrá que adaptar los filtros de los microservicios para localizar el token en la cabecera o en una cookie. Por último, se implementará en la pasarela una operación de cierre de sesión que tiene como objetivo vaciar el contenido de la cookie. Esta mejora es **opcional**.

A continuación se muestran unos fragmentos de código que ilustran cómo generar y procesar las cookies.

	// Envío del token también en una cookie
	Cookie cookie = new Cookie("jwt", jwt);
	cookie.setMaxAge(JWT_TIEMPO_VALIDEZ); 
	// cookie.setSecure(true);
	cookie.setHttpOnly(true);
	cookie.setPath("/");

	response.addCookie(cookie);

	// Intenta recuperar el token de la cookie
	String jwt = null;
		
	if (request.getCookies() != null) {
		for (Cookie cookie : request.getCookies()) {
			if (cookie.getName().equals("jwt"))
				jwt = cookie.getValue();
		}
	}

## Tarea 7

El objetivo de este ejercicio es implementar un bus de eventos en el proyecto utilizando un sistema de mensajería basado en colas de mensajes (RabbitMQ).

### Cambios en los esquemas de datos

En este apartado se indican nuevos campos de información que han de ser introducidos en el modelo de dominio de los microservicios _Usuarios_ y _Productos_.

Microservicio _Usuarios_:

- Al concepto `Usuario` se añaden dos nuevos campos: contador de compras y contador de ventas.

Microservicio _Productos_:

- Al concepto `Producto` se añade una propiedad booleana que informa que ha sido vendido.

Nótese que la introducción de la propiedad `vendido` en `Producto` implica introducir una nueva regla de negocio en el servicio Compraventa: solo se puede comprar un producto que no ha sido vendido.

### Bus de Eventos

El principal mecanismo de comunicación en una arquitectura basada en microservicios es un bus de eventos. En la asignatura se ha estudiado el software RabbitMQ, que implementa el protocolo de comunicación AMQP. En este ejercicio se implementará un bus de eventos apoyado en RabbitMQ.

El diseño del bus de eventos es el siguiente:

- El bus de eventos estará representado por un _exchange_ de tipo "topic" con nombre `bus`.
- Cada microservicio de la aplicación tendrá una cola propia para recibir eventos. El nombre de la cola corresponderá con el nombre del microservicio (por ejemplo, "productos").
- Las colas deben enlazarse al _exchange_ utilizando un patrón que permita escuchar los eventos de los microservicios en los que estén interesados. Por ejemplo, el servicio _Usuarios_ debe enlazarse utilizando un patrón que permita recibir los eventos del servicio _Compraventa_ (patrón "bus.compraventas.#"). Nótese que una misma cola puede enlazarse varias veces al _exchange_. Cada enlace se interpreta como una suscripción a los eventos que envía otro microservicio.
- Cuando un microservicio notifica un evento utilizará una clave de enrutamiento que identifique el microservicio emisor, por ejemplo, "bus.compraventas". Además, la clave de enrutamiento incluirá el identificador del evento que se emite (por ejemplo, "compraventa-creada"), siendo, por tanto, la clave de enrutamiento completa "bus.compraventa.compraventa-creada".

Los microservicios deben notificar los _eventos del dominio_, esto es, los cambios en el estado de las entidades como creación, modificación o borrado. Cada tipo de evento incluirá las propiedades que describan el suceso. En todo caso, un evento siempre incluirá al menos las siguientes propiedades: fecha-hora del suceso, el identificador de la entidad y el tipo del evento (por ejemplo, "compraventa-creada").

El consumidor de los eventos podrá distinguir el evento (emisor y tipo) por la clave de enrutamiento que se adjunta con el mensaje recibido.

Por último, en la implementación del bus de eventos deben aplicarse los principios de la **arquitectura hexagonal**. Por una parte, se declarará un **puerto de salida** (interfaz) que permita enviar eventos. La implementación del puerto se encargará de preparar la comunicación con RabbitMQ: establecer conexión y canal, construir la clave de enrutamiento, serializar el mensaje, etc. Por otro lado, se definirá un **puerto de entrada** (también una interfaz) con las operaciones que traten la llegada de los eventos, es decir, definen las acciones que deben realizarse cuando se reciban los eventos del dominio. El adaptador de este puerto será un consumidor RabbitMQ que procesará los mensajes recibidos en la cola y según el emisor y el tipo de evento interpretará la operación del puerto que debe aplicar. El puerto de entrada será implementado en el dominio como parte de la funcionalidad de la aplicación.

**Nota**: en el servicio implementado con JAX-RS es necesario _despertar_ el consumidor RabbitMQ cuando arranque la aplicación. Una solución sería declarar un servlet (o un web listener) que se inicie en la carga y arranque el consumidor.

### Análisis de los eventos del dominio

Los microservicios de la aplicación tienen información redundante. Por ejemplo, un usuario mantiene un contador de ventas o una compraventa almacena el nombre del vendedor. Por tanto, es necesario identificar los eventos del dominio a los que tiene que suscribirse cada microservicio para mantener la consistencia de la información. Por ejemplo, el microservicio _Usuarios_ debe registrarse al evento "compraventa-creada" del microservicio _Compraventas_ con el fin de actualizar los contadores de ventas y compras del usuario vendedor y comprador, respectivamente.

## Tarea 6

El trabajo de esta tarea consta de dos partes. En la primera se introduce el controlador REST en el microservicio _Productos_. La segunda parte consiste en el desarrollo de un nuevo microservicio en Spring Boot.

### Parte 1: Controlador REST del microservicio Productos

En el microservicio _Productos_ se incluirá un controlador REST con los siguientes requisitos:

- Solo se utilizará el formato JSON.
- El tratamiento de errores debe ser implementado utilizando manejadores globales de error.
- Uso del patrón DTO.
- Los DTO deben ser validados.
- Los listados deben ser paginados e incluir enlaces para navegar a los recursos (**HATEOAS**).
- Se publicará la especificación **OpenAPI** del controlador REST y se ofrecerá la interfaz Swagger UI.

### Parte 2: Microservicio _compraventas_

En la aplicación vamos a introducir un nuevo microservicio encargado de registrar las transacciones entre los usuarios al que denominamos _Compraventas_. Este microservicio será desarrollado en **Spring Boot**.

El **modelo de dominio** es el siguiente:

Compraventa:

- id: texto
- idProducto: texto
- titulo: texto
- precio: número
- recogida: texto
- idVendedor: texto
- nombreVendedor: texto
- idComprador: texto
- nombreComprador: texto
- fecha: fecha y hora

Observa que este servicio almacena información redundante (idVendedor, titulo, precio y recogida de un producto) que también está disponible en el microservicio _Productos_. Además, la información con la recogida se almacena de forma simplificada como cadena de texto. Finalmente, también es redundante la información con los nombres de los usuarios.

La persistencia del modelo será en **MongoDB**. En esta tarea se utilizará MongoDB Atlas. Más adelante se utilizará MongoDB desplegada en un contenedor Docker.

La **funcionalidad** del servicio es:

- Compraventa de un producto. El parámetro es el identificador del producto y el identificador del usuario comprador.
- Recuperar las compras de un usuario.
- Recuperar las ventas de un usuario.
- Recuperar las compraventas entre un comprador y un vendedor.

La operación más destacada es la compraventa. En esta operación es necesario recuperar información de los microservicios _Productos_ y _Usuarios_. Del primero se obtendrá el identificador del vendedor, el título, el precio y la recogida del producto, mientras que del microservicio _Usuarios_ se recuperarán los nombres del comprador y del vendedor.

La comunicación con los microservicios _productos_ y _usuarios_ se hará de acuerdo con la **arquitectura hexagonal**. Para ambos servicios se definirá un puerto de salida (interfaz) que declare solo las operaciones del microservicio externo que son necesarias. Estos puertos serán implementados utilizando como apoyo una interfaz _Retrofit_ (interfaz distinta al puerto).

El **controlador REST** tiene los mismos requisitos de implementación que la primera parte de la tarea.

**Nota 1**: el microservicio _Usuarios_ tiene implementado control de autorización. En particular, la operación de recuperación de información de un usuario requiere el envío de un token JWT válido. Para simplificar este ejercicio, se aconseja introducir una nueva **operación pública** en el microservicio _Usuarios_ para recuperar el nombre de un usuario a partir de su identificador.

**Nota 2**: la operación de compraventa debería tener como requisito que el producto que se está comprando no esté vendido. Actualmente este requisito no se puede comprobar porque no se almacena esa información. En una tarea posterior será incorporado y habrá que incluir el control de este requisito.

## Tarea 5

La tarea de esta semana consiste en la implementación de los procesos de autenticación y autorización en el microservicio _Usuarios_. Para ello se seguirá la propuesta estudiada en clase (grabación semana 6) y disponible en el repositorio GitHub (proyecto `bookle`).

En relación al control de autorización por roles, todos los usuarios tienen el rol USUARIO. En cuanto a las operaciones:

- Alta de usuario: pública, no requiere control de autorización.
- Modificar usuario: usuario autenticado. Además, solo el usuario podrá modificar sus datos.
- Recuperación de usuario: usuario autenticado.
- Listado de usuarios: usuario autenticado.
- Login: pública.

## Tarea 4

El objetivo de esta tarea es migrar el proyecto _Productos_ a Spring Boot.

**Nota 1**: en Spring Boot no es necesario declarar un fichero `persistence.xml` de JPA. La configuración de la persistencia se establece en el fichero `application.properties` utilizando las propiedades de Spring Data. Por ejemplo, `spring.datasource.url` se utiliza para establecer la URL de la base de datos. Por último, Spring Boot también detecta automáticamente las entidades persistentes (clases `Entity`).

**Nota 2**: por defecto, Spring Boot utiliza Hibernate como implementación de JPA. Se recomienda mantener Hibernate, adaptando las propiedades que sean específicas para Eclipse Link en el fichero `application.properties`. Estas propiedades, como por ejemplo, `eclipselink.ddl-generation`, tienen un equivalente en Hibernate.

## Tarea 3

La tercera tarea del proyecto consiste en la implementación del controlador REST del microservicio _Usuarios_ con JAX-RS. Ten en cuenta que en la tarea 2 se han introducido dos nuevas operaciones: listado de usuarios y recuperación de un usuario.

Los requisitos de implementación del controlador REST son:

- Solo se utilizará el formato JSON.
- El tratamiento de errores debe ser implementado utilizando manejadores globales de error.
- Uso del patrón DTO.
- El listado debe ofrecer un resumen de cada usuario y un enlace para obtener el recurso completo.

## Tarea 2

La segunda tarea del proyecto consiste en especificar la interfaz REST de los servicios _Usuarios_ y _Productos_.

Las operaciones de los servicios se pueden especificar de manera informal del siguiente modo:

**Operación**: crear una encuesta

- `POST` `/encuestas`
- Contenido petición: titulo, etc.
- Retorno: `CREATED` y URL en la cabecera "Location"

**Nota 1**: para simplificar la funcionalidad del microservicio _Productos_ se propone excluir del API REST una parte de la funcionalidad del servicio `ServicioCategorias`. En concreto, solo se incluirán las operaciones de consulta de las categorías.

**Nota 2**: en cumplimiento de las recomendaciones de diseño de REST es necesario que los servicios ofrezcan una operación de recuperación individual de los recursos que gestionan. En ambos servicios es necesario añadirlas.

**Nota 3**: en el microservicio _Usuarios_ se incluirá una operación de listado de los usuarios.

## Tarea 1

La primera tarea del proyecto consiste en extraer del proyecto realizado en Aplicaciones Distribuidas (entrega 1) la funcionalidad sobre la gestión de usuarios (microservicio _Usuarios_) y gestión de productos (microservicio _Productos_) en dos proyectos independientes.

Requisitos técnicos:

- La configuración Maven de los proyectos debe contener solo las dependencias necesarias para la funcionalidad (por ejemplo, no deben incluirse librerías JSF).
- Los proyectos (microservicios) tendrán **esquemas de base de datos independientes**.

**Nota 1**: la principal dificultad del ejercicio es la división del esquema de base de datos. En el microservicio _Productos_ un producto hace referencia a un vendedor (usuario) cuya información está en el microservicio _Usuarios_. Para que el microservicio _Productos_ tenga autonomía mantendrá una versión simplificada de la entidad Usuario con la siguiente información: id, email, nombre y apellidos.

**Nota 2**: La base de datos de _Productos_ será inicializada con un conjunto inicial de usuarios para que se puedan dar de alta productos. Esta inicialización será provisional, ya que más adelante el microservicio _Productos_ introducirá los usuarios en respuesta a los eventos de creación de los usuarios en el otro microservicio.

[Enunciado entrega 1 de Aplicaciones Distribuidas](https://aulavirtual.um.es/access/content/group/3871_G_2025_N_N/proyecto/Entregable1.pdf)