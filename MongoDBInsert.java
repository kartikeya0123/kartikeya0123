package Lion;

import com.mongodb.client.*;
import org.bson.Document;

public class MongoDBInsert {
    public static void main(String[] args) {
        // Replace with your MongoDB connection string
        String uri = "mongodb://localhost:27017/"; // Update if needed

        // Create a MongoDB client
        try (MongoClient mongoClient = MongoClients.create(uri)) {
            // Access the database
            MongoDatabase database = mongoClient.getDatabase("kartikeya");

            // Access the collection
            MongoCollection<Document> collection = database.getCollection("myCollection");

            // Create a document to insert
            Document document = new Document("name", "sss")
                .append("age", 25)
                .append("city", "hyd");

            // Insert the document into the collection
            collection.insertOne(document);

            System.out.println("Document inserted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
