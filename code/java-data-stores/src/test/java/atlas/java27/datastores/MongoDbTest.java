package atlas.java27.datastores;

import static com.mongodb.client.model.Accumulators.avg;
import static com.mongodb.client.model.Accumulators.sum;
import static com.mongodb.client.model.Aggregates.group;
import static com.mongodb.client.model.Aggregates.match;
import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.gte;
import static com.mongodb.client.model.Indexes.ascending;
import static com.mongodb.client.model.Indexes.compoundIndex;
import static com.mongodb.client.model.Indexes.descending;
import static com.mongodb.client.model.Updates.set;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mongodb.ExplainVerbosity;
import com.mongodb.MongoWriteException;
import com.mongodb.TransactionOptions;
import com.mongodb.WriteConcern;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.BulkWriteOptions;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.InsertOneModel;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.ValidationOptions;
import com.mongodb.client.model.WriteModel;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MongoDbTest {

    private static final String DATABASE = "atlas_datastores";

    private static MongoClient client;
    private static MongoDatabase database;

    @BeforeAll
    static void connectToReplicaSet() {
        client = MongoClients.create(Containers.mongoUri());
        database = client.getDatabase(DATABASE);
    }

    @AfterAll
    static void closeClient() {
        client.close();
    }

    @BeforeEach
    void resetDatabase() {
        database.drop();
    }

    private static Document product(String sku, String category, double price, String... tags) {
        return new Document("sku", sku)
                .append("category", category)
                .append("price", price)
                .append("tags", List.of(tags))
                .append("expiresAt", new Date(System.currentTimeMillis() + 60_000));
    }

    @Test
    void schemaValidationRejectsInvalidDocument() {
        Document schema = new Document("bsonType", "object")
                .append("required", List.of("sku", "category", "price"))
                .append("properties", new Document("sku", new Document("bsonType", "string"))
                        .append("category", new Document("bsonType", "string"))
                        .append("price", new Document("bsonType", List.of("double", "int", "long", "decimal"))));
        database.createCollection("validated_products", new CreateCollectionOptions()
                .validationOptions(new ValidationOptions()
                        .validator(new Document("$jsonSchema", schema))));
        MongoCollection<Document> collection = database.getCollection("validated_products");

        collection.insertOne(product("sku-1", "db", 19.99, "java"));

        assertThatThrownBy(() -> collection.insertOne(
                new Document("sku", "sku-2").append("category", "db").append("price", "free")))
                .isInstanceOf(MongoWriteException.class)
                .hasMessageContaining("Document failed validation");
    }

    @Test
    void compoundMultikeyAndTtlIndexesSupportDocumentAccessPatterns() {
        MongoCollection<Document> products = database.getCollection("products");
        products.createIndex(compoundIndex(ascending("category"), descending("price")),
                new IndexOptions().name("category_price"));
        products.createIndex(ascending("tags"), new IndexOptions().name("tags_multikey"));
        products.createIndex(ascending("expiresAt"),
                new IndexOptions().name("expires_ttl").expireAfter(0L, TimeUnit.SECONDS));

        List<Document> seed = new ArrayList<>();
        for (int i = 0; i < 600; i++) {
            seed.add(product("sku-" + i, i % 3 == 0 ? "db" : "web", 10.0 + (i % 100), i % 5 == 0 ? "java" : "cloud"));
        }
        products.insertMany(seed);

        List<Document> found = products.find(and(eq("category", "db"), gte("price", 80.0)))
                .sort(Sorts.descending("price")).limit(10).into(new ArrayList<>());
        assertThat(found).isNotEmpty().allSatisfy(document -> {
            assertThat(document.getString("category")).isEqualTo("db");
            assertThat(document.getDouble("price")).isGreaterThanOrEqualTo(80.0);
        });

        String plan = products.find(and(eq("category", "db"), gte("price", 80.0)))
                .sort(Sorts.descending("price"))
                .explain(ExplainVerbosity.EXECUTION_STATS)
                .toJson();
        assertThat(plan).contains("IXSCAN").contains("category_price");

        String multikeyPlan = products.find(eq("tags", "java")).explain(ExplainVerbosity.EXECUTION_STATS).toJson();
        assertThat(multikeyPlan).contains("IXSCAN").contains("tags_multikey");

        Document ttlIndex = products.listIndexes()
                .into(new ArrayList<>())
                .stream()
                .filter(index -> "expires_ttl".equals(index.getString("name")))
                .findFirst()
                .orElseThrow();
        assertThat(((Number) ttlIndex.get("expireAfterSeconds")).longValue()).isZero();
    }

    @Test
    void aggregationPipelineGroupsAndSortsDocuments() {
        MongoCollection<Document> products = database.getCollection("products");
        products.insertMany(List.of(
                product("a-1", "db", 20.0, "java"),
                product("a-2", "db", 40.0, "java"),
                product("a-3", "web", 50.0, "cloud")));

        List<Document> results = products.aggregate(List.of(
                match(Filters.eq("category", "db")),
                group("$category", sum("total", "$price"), avg("average", "$price")),
                com.mongodb.client.model.Aggregates.sort(Sorts.ascending("_id"))))
                .into(new ArrayList<>());

        assertThat(results).hasSize(1);
        Document db = results.getFirst();
        assertThat(db.getString("_id")).isEqualTo("db");
        assertThat(((Number) db.get("total")).doubleValue()).isEqualTo(60.0);
        assertThat(((Number) db.get("average")).doubleValue()).isEqualTo(30.0);
    }

    @Test
    void bulkWriteCombinesInsertsUpdatesAndReplaces() {
        MongoCollection<Document> products = database.getCollection("products");
        List<WriteModel<Document>> writes = List.of(
                new InsertOneModel<>(product("bulk-1", "db", 10.0, "java")),
                new InsertOneModel<>(product("bulk-2", "db", 20.0, "java")),
                new UpdateOneModel<>(eq("sku", "bulk-1"), set("price", 15.0)),
                new ReplaceOneModel<>(eq("sku", "bulk-2"), product("bulk-2", "web", 25.0, "cloud")));

        BulkWriteResult result = products.bulkWrite(writes, new BulkWriteOptions().ordered(false));

        assertThat(result.getInsertedCount()).isEqualTo(2);
        assertThat(result.getModifiedCount()).isEqualTo(2);
        assertThat(products.find(eq("sku", "bulk-1")).first().getDouble("price")).isEqualTo(15.0);
        assertThat(products.find(eq("sku", "bulk-2")).first().getString("category")).isEqualTo("web");
    }

    @Test
    void multiDocumentTransactionCommitsAndAbortsAtomically() {
        MongoCollection<Document> orders = database.getCollection("orders");
        MongoCollection<Document> outbox = database.getCollection("outbox");

        try (ClientSession session = client.startSession()) {
            session.startTransaction(TransactionOptions.builder()
                    .writeConcern(WriteConcern.MAJORITY).build());
            orders.insertOne(session, new Document("_id", "order-1").append("status", "NEW"));
            outbox.insertOne(session, new Document("_id", "event-1").append("orderId", "order-1"));
            session.commitTransaction();
        }

        assertThat(orders.countDocuments()).isEqualTo(1);
        assertThat(outbox.countDocuments()).isEqualTo(1);

        try (ClientSession session = client.startSession()) {
            session.startTransaction(TransactionOptions.builder()
                    .writeConcern(WriteConcern.MAJORITY).build());
            orders.insertOne(session, new Document("_id", "order-2").append("status", "NEW"));
            session.abortTransaction();
        }

        assertThat(orders.countDocuments()).isEqualTo(1);
        assertThat(orders.find(eq("_id", "order-2")).first()).isNull();
    }
}
