package com.projectsByVivek.razorPayM.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration
@Slf4j
public class TestContainerConfig {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgreSQLContainer(){

        log.info("Initializing PostgreSQL TestContainer");
        log.info("Docker image: postgres:16-alpine");

        PostgreSQLContainer container =
                new PostgreSQLContainer(DockerImageName.parse("postgres:16-alpine"));

        log.info("PostgreSQL TestContainer bean created successfully.");
        return container;
    }
}
