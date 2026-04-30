import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class CreateDb {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:6432/postgres";
        String user = "postgres";
        String password = "123456";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Connected to postgres database successfully.");
            stmt.executeUpdate("CREATE DATABASE ai_app");
            System.out.println("Database ai_app created successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
