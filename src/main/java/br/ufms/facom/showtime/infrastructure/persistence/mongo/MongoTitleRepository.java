package br.ufms.facom.showtime.infrastructure.persistence.mongo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;

import br.ufms.facom.showtime.domain.common.PageResult;
import br.ufms.facom.showtime.domain.title.Title;
import br.ufms.facom.showtime.domain.title.TitleRepository;
import br.ufms.facom.showtime.domain.title.TitleType;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class MongoTitleRepository implements TitleRepository {

    private final MongoCollection<Document> collection;

    @Inject
    public MongoTitleRepository(MongoDatabase database) {
        this.collection = database.getCollection("titles");
    }

    @Override
    public PageResult<Title> search(String query, TitleType type, String genre, int page, int size) {
        List<Bson> filters = new ArrayList<>();
        if (query != null && !query.isBlank()) {
            filters.add(Filters.regex("name", java.util.regex.Pattern.quote(query), "i"));
        }
        if (type != null) {
            filters.add(Filters.eq("type", type.name()));
        }
        if (genre != null && !genre.isBlank()) {
            filters.add(Filters.eq("genres", genre));
        }
        Bson filter = filters.isEmpty() ? Filters.empty() : Filters.and(filters);

        long total = collection.countDocuments(filter);
        List<Title> items = new ArrayList<>();
        FindIterable<Document> cursor = collection.find(filter)
                .sort(Sorts.ascending("name"))
                .skip(page * size)
                .limit(size);
        for (Document doc : cursor) {
            items.add(toDomain(doc));
        }
        return new PageResult<>(items, page, size, total);
    }

    @Override
    public Optional<Title> findById(String id) {
        if (!ObjectId.isValid(id)) {
            return Optional.empty();
        }
        Document doc = collection.find(Filters.eq("_id", new ObjectId(id))).first();
        return Optional.ofNullable(doc).map(this::toDomain);
    }

    @Override
    public boolean existsById(String id) {
        if (!ObjectId.isValid(id)) {
            return false;
        }
        return collection.countDocuments(Filters.eq("_id", new ObjectId(id))) > 0;
    }

    @SuppressWarnings("unchecked")
    private Title toDomain(Document doc) {
        return new Title(
                doc.getObjectId("_id").toHexString(),
                doc.getString("name"),
                TitleType.valueOf(doc.getString("type")),
                doc.getString("synopsis"),
                doc.getInteger("releaseYear", 0),
                (List<String>) (List<?>) doc.getList("genres", String.class));
    }
}
