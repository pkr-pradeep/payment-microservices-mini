package com.visaflow.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.io.support.SpringFactoriesLoader;
import org.springframework.mock.env.MockEnvironment;

class DatabasePasswordEnvironmentPostProcessorTest {
    private final DatabasePasswordEnvironmentPostProcessor postProcessor =
            new DatabasePasswordEnvironmentPostProcessor();

    @TempDir
    Path temporaryDirectory;

    @Test
    void readsAndTrimsPasswordFileBeforeDatasourceBinding() throws IOException {
        Path passwordFile = temporaryDirectory.resolve("db-password.txt");
        Files.writeString(passwordFile, " \r\nunit-test-password \t\r\n");
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DB_PASSWORD_FILE", passwordFile.toString());

        postProcessor.postProcessEnvironment(environment, new SpringApplication());

        assertEquals("unit-test-password", environment.getProperty("spring.datasource.password"));
    }

    @Test
    void failsClearlyWhenPasswordFileVariableIsMissing() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> postProcessor.postProcessEnvironment(new MockEnvironment(), new SpringApplication()));

        assertTrue(exception.getMessage().contains("DB_PASSWORD_FILE"));
    }

    @Test
    void failsClearlyWhenPasswordFileDoesNotExist() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DB_PASSWORD_FILE", temporaryDirectory.resolve("missing.txt").toString());

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> postProcessor.postProcessEnvironment(environment, new SpringApplication()));

        assertTrue(exception.getMessage().contains("does not exist or cannot be read"));
    }

    @Test
    void failsClearlyWhenPasswordFileIsEmptyOrWhitespace() throws IOException {
        Path passwordFile = temporaryDirectory.resolve("db-password.txt");
        Files.writeString(passwordFile, " \r\n\t ");
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DB_PASSWORD_FILE", passwordFile.toString());

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> postProcessor.postProcessEnvironment(environment, new SpringApplication()));

        assertTrue(exception.getMessage().contains("is empty"));
    }

    @Test
    void isRegisteredForSpringBootStartup() {
        boolean registered = SpringFactoriesLoader.loadFactoryNames(
                        EnvironmentPostProcessor.class, getClass().getClassLoader())
                .contains(DatabasePasswordEnvironmentPostProcessor.class.getName());

        assertTrue(registered);
    }
}
