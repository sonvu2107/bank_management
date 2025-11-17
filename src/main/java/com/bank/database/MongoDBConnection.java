package com.bank.database;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;

/**
 * MongoDB Connection Manager
 * Quản lý kết nối đến MongoDB Database (Atlas hoặc Local)
 */
public class MongoDBConnection {
    private static MongoDBConnection instance;
    private MongoClient mongoClient;
    private MongoDatabase database;
    private String databaseName;

    private MongoDBConnection() {
        try {
            Properties config = loadConfig();
            String connectionString = config.getProperty("mongodb.uri");
            databaseName = config.getProperty("mongodb.database", "bankdb");

            // Cấu hình codec để tự động map POJO
            CodecRegistry pojoCodecRegistry = fromRegistries(
                    MongoClientSettings.getDefaultCodecRegistry(),
                    fromProviders(PojoCodecProvider.builder().automatic(true).build())
            );

            // Cấu hình MongoDB Client
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString(connectionString))
                    .codecRegistry(pojoCodecRegistry)
                    .applyToConnectionPoolSettings(builder ->
                            builder.maxSize(Integer.parseInt(config.getProperty("mongodb.maxPoolSize", "10")))
                                    .minSize(Integer.parseInt(config.getProperty("mongodb.minPoolSize", "2")))
                                    .maxConnectionIdleTime(Long.parseLong(config.getProperty("mongodb.maxIdleTimeMS", "60000")), TimeUnit.MILLISECONDS)
                                    .maxConnectionLifeTime(Long.parseLong(config.getProperty("mongodb.maxLifeTimeMS", "300000")), TimeUnit.MILLISECONDS)
                    )
                    .build();

            mongoClient = MongoClients.create(settings);
            database = mongoClient.getDatabase(databaseName);

            System.out.println("✅ Đã kết nối thành công đến MongoDB: " + databaseName);
            
            // Khởi tạo collections và indexes
            initializeDatabase();

        } catch (Exception e) {
            System.err.println("❌ Lỗi kết nối MongoDB: " + e.getMessage());
            System.err.println("\n📋 Hướng dẫn:");
            System.err.println("1. Kiểm tra file 'mongodb.config.properties'");
            System.err.println("2. Đảm bảo connection string đúng");
            System.err.println("3. Kiểm tra kết nối internet (nếu dùng MongoDB Atlas)");
            throw new RuntimeException("Không thể kết nối đến MongoDB", e);
        }
    }

    public static synchronized MongoDBConnection getInstance() {
        if (instance == null) {
            instance = new MongoDBConnection();
        }
        return instance;
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    public MongoClient getMongoClient() {
        return mongoClient;
    }

    /**
     * Load cấu hình từ file mongodb.config.properties
     */
    private Properties loadConfig() throws IOException {
        Properties props = new Properties();
        
        // Thử load từ file trong thư mục gốc
        try (InputStream input = new FileInputStream("mongodb.config.properties")) {
            props.load(input);
            return props;
        } catch (IOException e) {
            // Nếu không tìm thấy file, thử load từ classpath
            try (InputStream input = getClass().getClassLoader().getResourceAsStream("mongodb.config.properties")) {
                if (input != null) {
                    props.load(input);
                    return props;
                }
            }
        }

        // Nếu không tìm thấy file config, sử dụng giá trị mặc định
        System.out.println("⚠️ Không tìm thấy file mongodb.config.properties, sử dụng cấu hình mặc định");
        props.setProperty("mongodb.uri", "mongodb://localhost:27017/bankdb");
        props.setProperty("mongodb.database", "bankdb");
        return props;
    }

    /**
     * Khởi tạo database: tạo collections và indexes
     */
    private void initializeDatabase() {
        try {
            // Tạo collections nếu chưa tồn tại
            createCollectionIfNotExists("users");
            createCollectionIfNotExists("accounts");
            createCollectionIfNotExists("transactions");
            createCollectionIfNotExists("loan_accounts");
            createCollectionIfNotExists("fixed_deposit_accounts");
            createCollectionIfNotExists("credit_accounts");
            createCollectionIfNotExists("joint_accounts");
            createCollectionIfNotExists("scheduled_transfers");
            createCollectionIfNotExists("standing_orders");
            createCollectionIfNotExists("kyc_verifications");
            createCollectionIfNotExists("audit_logs");
            createCollectionIfNotExists("user_daily_limits");
            createCollectionIfNotExists("otps");

            // Tạo indexes
            createIndexes();

            System.out.println("✅ Database đã được khởi tạo thành công");

        } catch (Exception e) {
            System.err.println("❌ Lỗi khởi tạo database: " + e.getMessage());
        }
    }

    /**
     * Tạo collection nếu chưa tồn tại
     */
    private void createCollectionIfNotExists(String collectionName) {
        try {
            if (!database.listCollectionNames().into(new java.util.ArrayList<>()).contains(collectionName)) {
                database.createCollection(collectionName);
                System.out.println("✅ Đã tạo collection: " + collectionName);
            }
        } catch (Exception e) {
            // Collection có thể đã tồn tại, bỏ qua lỗi
        }
    }

    /**
     * Tạo indexes cho các collections
     */
    private void createIndexes() {
        try {
            // Users indexes
            database.getCollection("users").createIndex(
                    new org.bson.Document("username", 1),
                    new com.mongodb.client.model.IndexOptions().unique(true)
            );

            // Accounts indexes
            database.getCollection("accounts").createIndex(
                    new org.bson.Document("account_number", 1),
                    new com.mongodb.client.model.IndexOptions().unique(true)
            );
            database.getCollection("accounts").createIndex(new org.bson.Document("user_id", 1));

            // Transactions indexes
            database.getCollection("transactions").createIndex(
                    new org.bson.Document("transaction_id", 1),
                    new com.mongodb.client.model.IndexOptions().unique(true)
            );
            database.getCollection("transactions").createIndex(new org.bson.Document("account_id", 1));
            database.getCollection("transactions").createIndex(new org.bson.Document("transaction_date", -1));
            database.getCollection("transactions").createIndex(new org.bson.Document("status", 1));

            // Other indexes
            database.getCollection("loan_accounts").createIndex(new org.bson.Document("account_id", 1));
            database.getCollection("fixed_deposit_accounts").createIndex(new org.bson.Document("account_id", 1));
            database.getCollection("credit_accounts").createIndex(new org.bson.Document("account_id", 1));
            database.getCollection("joint_accounts").createIndex(new org.bson.Document("account_id", 1));
            database.getCollection("scheduled_transfers").createIndex(new org.bson.Document("from_account_id", 1));
            database.getCollection("scheduled_transfers").createIndex(new org.bson.Document("status", 1));
            database.getCollection("standing_orders").createIndex(new org.bson.Document("from_account_id", 1));
            database.getCollection("standing_orders").createIndex(new org.bson.Document("status", 1));
            database.getCollection("kyc_verifications").createIndex(new org.bson.Document("user_id", 1));
            database.getCollection("audit_logs").createIndex(new org.bson.Document("username", 1));
            database.getCollection("audit_logs").createIndex(new org.bson.Document("timestamp", -1));
            database.getCollection("otps").createIndex(new org.bson.Document("username", 1));
            database.getCollection("user_daily_limits").createIndex(
                    new org.bson.Document("user_id", 1),
                    new com.mongodb.client.model.IndexOptions().unique(true)
            );

            System.out.println("✅ Đã tạo indexes thành công");

        } catch (Exception e) {
            System.err.println("⚠️ Lỗi tạo indexes (có thể đã tồn tại): " + e.getMessage());
        }
    }

    /**
     * Đóng kết nối MongoDB
     */
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("✅ Đã đóng kết nối MongoDB");
        }
    }

    /**
     * Test connection
     */
    public boolean testConnection() {
        try {
            database.runCommand(new org.bson.Document("ping", 1));
            return true;
        } catch (Exception e) {
            System.err.println("❌ Không thể kết nối đến MongoDB: " + e.getMessage());
            return false;
        }
    }
}

