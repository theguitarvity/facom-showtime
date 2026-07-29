package br.ufms.facom.showtime.infrastructure.persistence.mongo;

import java.util.Date;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import br.ufms.facom.showtime.domain.audit.AuditEvent;
import br.ufms.facom.showtime.domain.audit.AuditEventRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class MongoAuditEventRepository implements AuditEventRepository {

    private final MongoCollection<Document> collection;

    @Inject
    public MongoAuditEventRepository(MongoDatabase database) {
        this.collection = database.getCollection("audit_events");
    }

    @Override
    public void save(AuditEvent event) {
        Document doc = new Document()
                .append("entityType", event.getEntityType())
                .append("entityId", event.getEntityId())
                .append("action", event.getAction().name())
                .append("actorUserId", event.getActorUserId())
                .append("timestamp", Date.from(event.getTimestamp()))
                .append("snapshot", new Document(event.getSnapshot()));
        collection.insertOne(doc);
    }
}
