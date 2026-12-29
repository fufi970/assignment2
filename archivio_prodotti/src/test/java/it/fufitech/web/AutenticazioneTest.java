package it.fufitech.web;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class AutenticazioneTest {
    @Test
    void configurazioneAmministratoreContieneHashSha256() throws Exception {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(Path.of("config/admin.properties"))) {
            properties.load(input);
        }
        assertFalse(properties.getProperty("adminUser", "").isBlank());
        assertTrue(properties.getProperty("adminPassword", "")
                .matches("[0-9a-fA-F]{64}"));
    }
}
