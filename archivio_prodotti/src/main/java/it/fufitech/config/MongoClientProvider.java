package it.fufitech.config;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import java.util.Properties;

public final class MongoClientProvider {

    private static final Properties CONFIG =
            MongoConfiguration.load();

    private static final MongoClient CLIENT =
            MongoClients.create(CONFIG.getProperty("mongodb.uri"));

    private MongoClientProvider() {
    }

    public static MongoClient getClient() {
        return CLIENT;
    }

    public static String getDatabaseName() {
        return CONFIG.getProperty("mongodb.database");
    }

    public static String getCollectionName() {
        return CONFIG.getProperty("mongodb.collection");
    }

    public static void close() {
        CLIENT.close();
    }
}
