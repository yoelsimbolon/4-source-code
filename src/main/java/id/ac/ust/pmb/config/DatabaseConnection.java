package id.ac.ust.pmb.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;

import java.util.concurrent.TimeUnit;

/**
 * Mengelola koneksi ke MongoDB.
 * Menerapkan pola Singleton: hanya ada satu objek koneksi selama aplikasi berjalan.
 */
public final class DatabaseConnection {

    private static final String DEFAULT_URI = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "db_pmb_unika";

    private static DatabaseConnection instance;

    private final MongoClient client;
    private final MongoDatabase database;

    // Constructor private -> objek tidak bisa dibuat dari luar kelas (encapsulation)
    private DatabaseConnection() {
        String uri = System.getProperty("pmb.mongo.uri",
                System.getenv().getOrDefault("PMB_MONGO_URI", DEFAULT_URI));
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(uri))
                .applyToClusterSettings(b -> b.serverSelectionTimeout(5, TimeUnit.SECONDS))
                .build();
        this.client = MongoClients.create(settings);
        this.database = client.getDatabase(DATABASE_NAME);
        buatIndex();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    /** Index unik agar username, email, dan nomor pendaftaran tidak ganda. */
    private void buatIndex() {
        IndexOptions unik = new IndexOptions().unique(true);
        database.getCollection("users").createIndex(Indexes.ascending("username"), unik);
        database.getCollection("users").createIndex(Indexes.ascending("email"), unik);
        database.getCollection("programStudi").createIndex(Indexes.ascending("kode"), unik);
        database.getCollection("pendaftaran").createIndex(Indexes.ascending("noPendaftaran"), unik);
        database.getCollection("calonMahasiswa").createIndex(Indexes.ascending("userId"), unik);
        database.getCollection("dokumen").createIndex(Indexes.ascending("pendaftaranId"));
    }

    public static synchronized void close() {
        if (instance != null) {
            instance.client.close();
            instance = null;
        }
    }
}
