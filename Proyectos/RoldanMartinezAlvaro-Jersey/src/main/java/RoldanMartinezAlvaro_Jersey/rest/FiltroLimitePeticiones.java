package RoldanMartinezAlvaro_Jersey.rest;

import java.io.IOException;
import java.time.LocalDate;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

/*
- El web.xml escanea RoldanMartinezAlvaro_Jersey.rest buscando recursos y providers. 

@Provider hace que Jersey registre el filtro automáticamente.
  - ContainerRequestFilter intercepta todas las peticiones antes de que lleguen a cualquier controlador.
  - El método está synchronized para evitar condiciones de carrera entre peticiones concurrentes.
  
  
Si quisieramos implementarlo en Spring Boot:

En Spring Boot el equivalente es un HandlerInterceptor. La lógica interna es idéntica, solo cambia el mecanismo de
  registro.

  1. El interceptor (FiltroLimitePeticiones.java):

  @Component
  public class FiltroLimitePeticiones implements HandlerInterceptor {

      private static final int LIMITE = 5;

      private static LocalDate fechaActual = LocalDate.now();
      private static int contador = 0;

      @Override
      public synchronized boolean preHandle(HttpServletRequest request,
                                            HttpServletResponse response,
                                            Object handler) throws Exception {
          LocalDate hoy = LocalDate.now();

          if (!hoy.equals(fechaActual)) {
              fechaActual = hoy;
              contador = 0;
          }

          contador++;

          if (contador > LIMITE) {
              response.setStatus(429);
              response.getWriter().write("Too Many Requests: límite diario de " + LIMITE + " peticiones superado");
              return false; // corta la cadena, no llega al controlador
          }

          return true; // continúa
      }
  }

  2. Registrarlo (WebConfig.java):

  @Configuration
  public class WebConfig implements WebMvcConfigurer {

      @Autowired
      private FiltroLimitePeticiones filtro;

      @Override
      public void addInterceptors(InterceptorRegistry registry) {
          registry.addInterceptor(filtro);
      }
  }
 * */
@Provider
public class FiltroLimitePeticiones implements ContainerRequestFilter {

	private static final int LIMITE = 5;

	private static LocalDate fechaActual = LocalDate.now();
	private static int contador = 0;

	@Override
	public synchronized void filter(ContainerRequestContext ctx) throws IOException {
		LocalDate hoy = LocalDate.now();

		if (!hoy.equals(fechaActual)) {
			fechaActual = hoy;
			contador = 0;
		}

		contador++;

		if (contador > LIMITE) {
			ctx.abortWith(Response.status(429)
					.entity("Too Many Requests: límite diario de " + LIMITE + " peticiones superado")
                    .build());
          }
      }
  }