package com.taskmanagement.authenticationservice.configs.database;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
	basePackages = {"com.taskmanagement.authenticationservice.repositories"})
public class DBConfiguration {
	private final Environment env;

	public DBConfiguration(Environment env) {
		this.env = env;
	}

	@Primary
	@Bean(name = "dataSourceProperties")
	@ConfigurationProperties("spring.datasource")
	public DataSourceProperties dataSourceProperties() {
		return new DataSourceProperties();
	}


	@Primary
	@Bean(name = "dataSource")
	@ConfigurationProperties("spring.datasource.configuration")
	public DataSource dataSource() {
		return DataSourceBuilder.create()
			.driverClassName(env.getProperty("spring.datasource.driver-class-name"))
			.url(env.getProperty("spring.datasource.url"))
			.username(env.getProperty("spring.datasource.username"))
			.password(env.getProperty("spring.datasource.password"))
			.build();
	}
}
