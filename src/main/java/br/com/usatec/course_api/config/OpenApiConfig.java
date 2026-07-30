package br.com.usatec.course_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI customOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("Minha API de Estudos")
						.version("1.0")
						.description("API de gerenciamento de cursos, categorias e usuários. Fornece endpoints para autenticação, " +
								"criação e gerenciamento de cursos, categorias, e usuários com diferentes níveis de permissão.")
						.contact(new Contact()
								.name("Suporte Técnico")
								.email("support@minhapideestudos.com")
								.url("https://minhapideestudos.com"))
						.license(new License()
								.name("MIT License")
								.url("https://opensource.org/licenses/MIT")));
	}
}

