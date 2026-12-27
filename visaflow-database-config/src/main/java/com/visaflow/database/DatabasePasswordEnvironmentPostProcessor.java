package com.visaflow.database;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public final class DatabasePasswordEnvironmentPostProcessor
        implements EnvironmentPostProcessor, Ordered {
    private static final String PASSWORD_FILE_ENV = "DB_PASSWORD_FILE";
    private static final String PASSWORD_PROPERTY = "spring.datasource.password";
    private static final String PROPERTY_SOURCE_NAME = "visaflowDatabasePasswordFile";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String configuredPath = environment.getProperty(PASSWORD_FILE_ENV);
        if (configuredPath == null || configuredPath.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable DB_PASSWORD_FILE must specify the database password file.");
        }

        Path passwordFile;
        try {
            passwordFile = Path.of(configuredPath).toAbsolutePath().normalize();
        } catch (InvalidPathException | SecurityException exception) {
            throw new IllegalStateException(
                    "DB_PASSWORD_FILE does not specify a valid readable file path.");
        }

        String password;
        try {
            password = Files.readString(passwordFile, StandardCharsets.UTF_8).strip();
        } catch (IOException | SecurityException exception) {
            throw new IllegalStateException(
                    "The database password file specified by DB_PASSWORD_FILE does not exist or cannot be read.");
        }
        if (password.isEmpty()) {
            throw new IllegalStateException(
                    "The database password file specified by DB_PASSWORD_FILE is empty.");
        }

        environment.getPropertySources().addFirst(new MapPropertySource(
                PROPERTY_SOURCE_NAME, Map.of(PASSWORD_PROPERTY, password)));
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
