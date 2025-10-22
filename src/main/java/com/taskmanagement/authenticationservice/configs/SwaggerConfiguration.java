package com.taskmanagement.authenticationservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class SwaggerConfiguration {
	private final Environment env;

	public SwaggerConfiguration(Environment env) {
		this.env = env;
	}

	@Bean
	public OpenAPI springDoc() {
		return new OpenAPI()
			.info(new Info()
				.title(env.getProperty("spring.application.name"))
				.version(env.getProperty("spring.application.version"))
				.description("Authentication Service API for user login, registration, and user management")
				.contact(new Contact()
					.name("Reynaldi Akbar Maulana")
					.email("akbarreynaldi77@gmail.com")
					.url("https://github.com/akbarreynaldi")));
	}
}
