package br.ufms.facom.showtime.infrastructure.persistence.mongo;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import io.quarkus.runtime.StartupEvent;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

/** Seeds the read-only catalog from a bundled JSON fixture on first startup (T020). */
@ApplicationScoped
public class TitleSeeder {

    @Inject
    MongoDatabase database;

    void onStart(@Observes StartupEvent event) {
        MongoCollection<Document> collection = database.getCollection("titles");
        if (collection.countDocuments() > 0) {
            return;
        }
        try (InputStream in = getClass().getResourceAsStream("/import-titles.json")) {
            if (in == null) {
                return;
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            List<Document> titles = Document.parse(json).getList("titles", Document.class);
            if (!titles.isEmpty()) {
                collection.insertMany(titles);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
