package comp371.intramural.repository.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConnection implements AutoCloseable {
    private final MongoClient client;
    private final MongoDatabase database;

    public MongoConnection(String connectionString, String databaseName) {
        this.client = MongoClients.create(connectionString);
        this.database = client.getDatabase(databaseName);
    }

    public MongoDatabase database() { return database; }

    @Override
    public void close() { client.close(); }
}
