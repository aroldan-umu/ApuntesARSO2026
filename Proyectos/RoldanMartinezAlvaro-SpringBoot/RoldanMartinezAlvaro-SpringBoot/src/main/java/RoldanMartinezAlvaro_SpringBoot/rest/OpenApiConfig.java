package RoldanMartinezAlvaro_SpringBoot.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

	// http://localhost:8081/v3/api-docs
	// http://localhost:8081/swagger-ui/index.html
	
	@Bean
	public OpenAPI openApi() {
		return new OpenAPI().info(new Info()
							.title("Servicio de Tiempo")
							.description("Gestión de fechas")
							.version("1.0.0"));
	}
}