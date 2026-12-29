package it.fufitech.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class StatusConfiguration {
    private StatusConfiguration() { }

    public static Properties load() {
        String path = System.getenv().getOrDefault("STATUS_CONFIG", "/run/secrets/status.properties");
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(Path.of(path))) {
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException("Impossibile leggere la configurazione status: " + path, exception);
        }
        return properties;
    }
}
