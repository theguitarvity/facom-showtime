package br.ufms.facom.showtime.infrastructure.persistence.mongo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;

import br.ufms.facom.showtime.domain.common.PageResult;
import br.ufms.facom.showtime.domain.watch.Watch;
import br.ufms.facom.showtime.domain.watch.WatchRepository;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class MongoWatchRepository implements WatchRepository {

    private final MongoCollection<Document> collection;

    @Inject
    public MongoWatchRepository(MongoDatabase database) {
        this.collection = database.getCollection("watches");
    }

    @PostConstruct
    void ensureUniqueIndex() {
        collection.createIndex(Indexes.ascending("userId", "titleId"), new IndexOptions().unique(true));
    }

    @Override
    public MarkResult markAsWatched(String userId, String titleId, Instant now) {
        Bson filter = keyFilter(userId, titleId);
        Bson update = Updates.combine(
                Updates.setOnInsert("userId", userId),
                Updates.setOnInsert("titleId", titleId),
                Updates.setOnInsert("watchedAt", Date.from(now)),
                Updates.setOnInsert("createdAt", Date.from(now)),
                Updates.set("updatedAt", Date.from(now)));
        Document result = collection.findOneAndUpdate(filter, update,
                new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER));
        Watch watch = toDomain(result);
        boolean created = watch.getWatchedAt().equals(now);
        return new MarkResult(watch, created);
    }

    @Override
    public Optional<Watch> findByUserAndTitle(String userId, String titleId) {
        Document doc = collection.find(keyFilter(userId, titleId)).first();
        return Optional.ofNullable(doc).map(this::toDomain);
    }

    @Override
    public Optional<Watch> updateRating(String userId, String titleId, int rating, String review,
            String reviewerDisplayName, Instant now) {
        Bson update = Updates.combine(
                Updates.set("rating", rating),
                Updates.set("review", review),
                Updates.set("reviewerDisplayName", reviewerDisplayName),
                Updates.set("updatedAt", Date.from(now)));
        Document result = collection.findOneAndUpdate(keyFilter(userId, titleId), update,
                new FindOneAndUpdateOptions().upsert(false).returnDocument(ReturnDocument.AFTER));
        return Optional.ofNullable(result).map(this::toDomain);
    }

    @Override
    public Optional<Watch> clearRating(String userId, String titleId, Instant now) {
        Bson update = Updates.combine(
                Updates.set("rating", null),
                Updates.set("review", null),
                Updates.set("reviewerDisplayName", null),
                Updates.set("updatedAt", Date.from(now)));
        Document result = collection.findOneAndUpdate(keyFilter(userId, titleId), update,
                new FindOneAndUpdateOptions().upsert(false).returnDocument(ReturnDocument.AFTER));
        return Optional.ofNullable(result).map(this::toDomain);
    }

    @Override
    public PageResult<Watch> findByUser(String userId, int page, int size) {
        Bson filter = Filters.eq("userId", userId);
        long total = collection.countDocuments(filter);
        List<Watch> items = new ArrayList<>();
        FindIterable<Document> cursor = collection.find(filter)
                .sort(Sorts.descending("updatedAt"))
                .skip(page * size)
                .limit(size);
        for (Document doc : cursor) {
            items.add(toDomain(doc));
        }
        return new PageResult<>(items, page, size, total);
    }

    @Override
    public List<Watch> findRatedByTitle(String titleId) {
        Bson filter = Filters.and(Filters.eq("titleId", titleId), Filters.ne("rating", null));
        List<Watch> items = new ArrayList<>();
        for (Document doc : collection.find(filter).sort(Sorts.descending("updatedAt"))) {
            items.add(toDomain(doc));
        }
        return items;
    }

    private static Bson keyFilter(String userId, String titleId) {
        return Filters.and(Filters.eq("userId", userId), Filters.eq("titleId", titleId));
    }

    private Watch toDomain(Document doc) {
        Object id = doc.get("_id");
        return Watch.reconstitute(
                id instanceof ObjectId objectId ? objectId.toHexString() : String.valueOf(id),
                doc.getString("userId"),
                doc.getString("titleId"),
                doc.getDate("watchedAt").toInstant(),
                doc.getInteger("rating"),
                doc.getString("review"),
                doc.getString("reviewerDisplayName"),
                doc.getDate("createdAt").toInstant(),
                doc.getDate("updatedAt").toInstant());
    }
}
