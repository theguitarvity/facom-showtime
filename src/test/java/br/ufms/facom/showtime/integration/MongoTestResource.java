package br.ufms.facom.showtime.integration;

import java.util.Map;

import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;

/** Shared Testcontainers MongoDB instance for integration tests (research.md #9). */
public class MongoTestResource implements QuarkusTestResourceLifecycleManager {

    private MongoDBContainer mongoDBContainer;

    @Override
    public Map<String, String> start() {
        mongoDBContainer = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));
        mongoDBContainer.start();
        return Map.of(
                "quarkus.mongodb.connection-string", mongoDBContainer.getConnectionString(),
                "quarkus.mongodb.database", "showtime-it");
    }

    @Override
    public void stop() {
        if (mongoDBContainer != null) {
            mongoDBContainer.stop();
        }
    }
}
