package br.ufms.facom.showtime.domain.audit;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable, write-once record of a change to a business entity. This is
 * business data with its own retention/access control — never a debug log
 * line (Constitution Principle IV/V).
 */
public final class AuditEvent {

    public enum Action {
        CREATED,
        UPDATED
    }

    private final String id;
    private final String entityType;
    private final String entityId;
    private final Action action;
    private final String actorUserId;
    private final Instant timestamp;
    private final Map<String, Object> snapshot;

    private AuditEvent(String id, String entityType, String entityId, Action action, String actorUserId,
            Instant timestamp, Map<String, Object> snapshot) {
        this.id = id;
        this.entityType = Objects.requireNonNull(entityType, "entityType");
        this.entityId = Objects.requireNonNull(entityId, "entityId");
        this.action = Objects.requireNonNull(action, "action");
        this.actorUserId = Objects.requireNonNull(actorUserId, "actorUserId");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.snapshot = Map.copyOf(snapshot);
    }

    public static AuditEvent of(String entityType, String entityId, Action action, String actorUserId,
            Instant timestamp, Map<String, Object> snapshot) {
        return new AuditEvent(null, entityType, entityId, action, actorUserId, timestamp, snapshot);
    }

    public String getId() {
        return id;
    }

    public String getEntityType() {
        return entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public Action getAction() {
        return action;
    }

    public String getActorUserId() {
        return actorUserId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Map<String, Object> getSnapshot() {
        return snapshot;
    }
}
