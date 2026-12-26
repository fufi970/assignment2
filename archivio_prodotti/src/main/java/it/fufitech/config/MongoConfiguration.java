package it.fufitech.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class MongoConfiguration {

    private static final String DEFAULT_CONFIG_PATH =
            "/run/secrets/mongodb.properties";

    private MongoConfiguration() {
    }

    public static Properties load() {
        String configuredPath = System.getenv()
                .getOrDefault("MONGODB_CONFIG", DEFAULT_CONFIG_PATH);

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(Path.of(configuredPath))) {
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Impossibile leggere la configurazione MongoDB: "
                            + configuredPath,
                    exception
            );
        }

        require(properties, "mongodb.uri");
        require(properties, "mongodb.database");
        require(properties, "mongodb.collection");

        return properties;
    }

    private static void require(Properties properties, String key) {
        if (properties.getProperty(key) == null
                || properties.getProperty(key).isBlank()) {
            throw new IllegalStateException(
                    "Parametro MongoDB mancante: " + key
            );
        }
    }
}
