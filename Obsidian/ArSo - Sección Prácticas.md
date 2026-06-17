
### RabbitMQ

**Despliegue en la nube**

Para desplegar una instancia de RabbitMQ en la nube debemos crear una cuenta en [cloudamqp](https://www.cloudamqp.com). En el proceso de [alta en el servicio](https://customer.cloudamqp.com/login) podemos utilizar una cuenta de Google o GitHub. Una vez que la cuenta ha sido creada, el siguiente paso es la creación de una **instancia** (botón _Create New Instance_):

- Introducimos un nombre para la instancia (por ejemplo, `arso`) y un plan gratuito de RabbitMQ (_Little Lemur_).
- Pulsamos el botón _Select Region_ para elegir el proveedor y región de la plataforma _cloud_ donde será alojada la instancia. Por ejemplo, elegimos _Amazon Web Services_ y _EU-West-3_ en París.
- Al pulsar el botón _Review_ nos ofrece un resumen de la nueva instancia y terminamos el proceso pulsando _Create Instance_.

En el panel para la [gestión de instancias](https://customer.cloudamqp.com/instance/) aparece la instancia creada. Pulsa el nombre de la instancia (`arso`) para acceder a su configuración.

Para realizar conexiones en código necesitamos la **AMQP URL**, `AMQP details` y `URL`.

El botón _RabbitMQ Manager_ que aparece arriba a la izquierda nos da acceso a la web de gestión de las colas de mensajes.

Para probar la herramienta de administración podemos crear una cola llamada "arso-test" que esté enlazada con el _exchange_ `amq.direct` utilizando como clave de enrutamiento "arso".

**Envío y recepción de mensajes**

Crea un proyecto Maven con nombre `rabbitmq` que incluya dos programas:

- `Productor`: envía un mensaje de texto al _exchange_ `amq.direct` utilizando la clave de enrutamiento "arso".
- `Consumidor`: crea un consumidor conectado a la cola "arso-test". El consumidor debe mostrar por la consola los mensajes recibidos y la clave de enrutamiento utilizada.

Crea un proyecto Spring Boot (versión 2.6.1 y Java 8) que incluya:

- Declara un _exchange_ de tipo "direct" llamado `arso-exchange`. Seguidamente una cola con nombre `arso-queue` enlazada con la clave "arso" al exchange anterior.
- Implementa un componente _publicador de mensajes_ que envíe mensajes al exchange con clave de enrutamiento "arso".
- Programa un consumidor de los mensajes de la cola `arso-queue` que muestre el mensaje por la consola. Envía un mensaje _plano_ y otro estructurado en JSON.
- Implementa un programa que envíe mensajes utilizando el publicador.

**Nota 1**: si se utiliza la dependencia `starter-web` no es necesario incluir las dependencias relativas a la librería Jackson para procesar JSON.

**Nota 2**: el consumidor queda a la escucha ejecutando la aplicación principal de Spring.

## Semana 3

Puesta en marcha del servicio REST Bookle

Este apartado parte del proyecto `bookle` incluido en el [repositorio GitHub](https://github.com/MarcosMenarguez/arso-25/).

**Paso 1**. Actualización del fichero `pom.xml`

- Actualización del empaquetado del proyecto:

 ```xml
 <packaging>war</packaging>`` <!-- REST -->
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





### Docker en Codespaces de GitHub

En la grabación de la sesión se hará uso del servicio Codespaces que ofrece GitHub para la ejecución de Docker utilizando como ejemplos los proyectos disponibles en el repositorio de la asignatura.

### Primeros ejemplos

En este apartado se desarrollan ejemplos de uso básico de Docker tomados de la presentación de teoría:

- Ubuntu.
- Servidor Apache.
- Base de datos MySQL.

**Ejemplos con Ubuntu**

# Obtenemos una imagen de Ubuntu

docker pull ubuntu:22.04

# Ejecutamos un contenedor con Ubuntu y abre un terminal

docker run -ti --name ubuntu1 ubuntu:22.04

# Detenemos el contenedor

docker stop ubuntu1

# Lo ponemos en marcha de nuevo y ejecutamos bash

docker start ubuntu1
docker exec -ti ubuntu1 bash

# Eliminamos el contenedor

docker stop ubuntu1
docker rm ubuntu1

**Ejemplos con el servidor web Apache**

# lanza un contenedor en primer plano

docker run --name apache1 -p 8080:80 httpd:2.4

docker rm apache1

# lanza un contenedor en segundo plano

docker run -d --name apache1 -p 8080:80 httpd:2.4
docker ps

# eliminamos el contenedor

docker stop apache1
docker rm apache1

# compartimos una carpeta con el contenedor

mkdir apache
cd apache
curl https://html5up.net/paradigm-shift/download -o template.zip
unzip template.zip
docker run -d --name apache1 -v "$PWD":/usr/local/apache2/htdocs/ -p 8080:80 httpd:2.4

# eliminamos el contenedor
docker stop apache1
docker rm apache1

**Ejemplos con MySQL**

```
docker run -d --name mysql1 -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root mysql:8

docker logs mysql1

docker exec -ti mysql1 mysql -uroot -proot

# create database Test1;
# use Test1;
# quit;

docker stop mysql1
```

### Docker para el despliegue de aplicaciones distribuidas

A continuación se muestran ejemplos de uso de Docker para el despligue de aplicaciones distribuidas con las tecnologías estudiadas en la asignatura.

**Despliegue de un servicio REST**

Este apartado presenta el despliegue del caso de estudio _Bookle_ (JAX-RS) en el servidor [Tomcat](https://hub.docker.com/_/tomcat). Utilizaremos la versión **Bookle-v2**

Versión inicial:

- Se obtiene la aplicación web desde el entorno de desarrollo (`mvn package`) y se prepara el fichero `Dockerfile` de la imagen.

```
FROM tomcat:9-jdk8
WORKDIR /usr/local/tomcat/webapps/
COPY target/bookle-v2-0.0.1-SNAPSHOT.war ROOT.war

EXPOSE 8080
 
CMD ["catalina.sh", "run"]

```

- Se construye y ejecuta la imagen

```
docker build -t bookle:1.0 .

docker run -d --name bookle -p 8080:8080 bookle:1.0

# http://localhost:8080/api/actividades

docker stop bookle
docker rm bookle
```

Versión mejorada: define la construcción de la imagen en dos etapas

- En la primera etapa se construye la aplicación web utilizando una imagen de [Maven](https://hub.docker.com/_/maven)

```
FROM maven:3.8.5-jdk-8 AS builder

WORKDIR /app/
COPY pom.xml .
RUN mvn -e -B dependency:resolve
COPY src ./src
RUN mvn package

FROM tomcat:9-jdk8
WORKDIR /usr/local/tomcat/webapps/
COPY --from=builder /app/target/bookle-v2-0.0.1-SNAPSHOT.war ROOT.war

EXPOSE 8080
 
CMD ["catalina.sh", "run"]
```

- La imagen se construye y ejecuta del mismo modo

```
docker build -t bookle:2.0 .

docker run -d --name bookle -p 8080:8080 bookle:2.0

docker stop bookle
```

**Despliegue de una aplicación Spring Boot**

- Nos situamos en el proyecto `encuestas-spring-no-auth`
- Se utiliza un proceso de construcción de dos fases.

```
FROM maven:3.8.5-jdk-8 AS builder

WORKDIR /app/
COPY pom.xml .
RUN mvn -e -B dependency:resolve
COPY src ./src
RUN mvn package

FROM openjdk:8
COPY --from=builder /app/target/encuestas-spring-0.0.1-SNAPSHOT.jar /root.jar
CMD ["java", "-jar", "/root.jar"]

EXPOSE 8080
```

- Se construye la imagen y se ejecuta.

```
docker build -t encuestas:1.0 .

docker run -d --name encuestas -p 8080:8080 encuestas:1.0

# http://localhost:8080/encuestas

docker stop encuestas
docker rm encuestas
```

En el siguiente punto se modifica la ejecución de la imagen para establecer una variable de entorno con la cadena de conexión a la base de datos.

```
# Elimina la imagen anterior
docker rm encuestas

docker build -t encuestas:1.0 .

docker run -d --name encuestas -p 8080:8080 -e SPRING_DATA_MONGODB_URI="URI_ATLAS" encuestas:1.0

docker stop encuestas

```

**Introducción de Docker Compose**

El primer ejemplo de _Docker Compose_ muestra su uso como alternativa a la ejecución de un contenedor con Docker básico. En el proyecto `bookle-v2` editamos el fichero `docker-compose.yml`

```
services:
  bookle:
    build: .
    ports:
      - "8080:8080"
```

- Se ejecuta con `docker-compose up -d`. Detenemos la ejecución con `docker-compose down`.

**Aplicaciones en varios contenedores**

En este apartado se aprovecha la herramienta _Docker Compose_ para lanzar una aplicación organizada en varios contenedores:

- Aplicación principal (API Encuestas).
- Base de datos: [MongoDB](https://hub.docker.com/_/mongo)
- Gestor de la base de datos: [Mongo Express](https://hub.docker.com/_/mongo-express)

```
services:
  encuestas:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_DATA_MONGODB_URI=mongodb://root:example@mongo:27017/encuestas?authSource=admin
    depends_on:
      - mongo
  mongo: 
    image: mongo
    restart: always
    ports:
      - "27017:27017"
    environment:
      MONGO_INITDB_ROOT_USERNAME: root
      MONGO_INITDB_ROOT_PASSWORD: example
  mongo-express: 
    image: mongo-express
    restart: always
    ports:
      - 8081:8081
    environment:
      ME_CONFIG_BASICAUTH: false
      ME_CONFIG_MONGODB_ADMINUSERNAME: root
      ME_CONFIG_MONGODB_ADMINPASSWORD: example
      ME_CONFIG_MONGODB_URL: mongodb://root:example@mongo:27017/
    depends_on:
      - mongo

```

Finalmente, se modifica la configuración para que la base de datos tenga almacenamiento persistente.

Utilizando un punto de anclaje:

```
mongo: 
    image: mongo
    restart: always
    ports:
      - "27017:27017"
    volumes:
      - ./data:/data/db
    environment:
      MONGO_INITDB_ROOT_USERNAME: root
```

Alternativa: utilizando un volumen nombrado

```
    volumes:
      - mongo_data:/data/db

# ...

volumes:
  mongo_data:

```

**Otros ejemplos**

[RabbitMQ en Docker Hub](https://hub.docker.com/_/rabbitmq)

```

docker run -d --hostname my-rabbit --name rabbit1 -p 15672:15672 -p 5672:5672 rabbitmq:3-management

# cadena de conexión amqp://guest:guest@localhost:5672

# web de administración: http://localhost:15672 credenciales guest/guest
```