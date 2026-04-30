import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class ViewDb {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:6432/ai_app";
        String user = "postgres";
        String password = "123456";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("--- USERS TABLE ---");
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
                boolean hasUsers = false;
                while (rs.next()) {
                    hasUsers = true;
                    System.out.println("ID: " + rs.getInt("id") + 
                                     " | Username: " + rs.getString("username") + 
                                     " | Email: " + rs.getString("email"));
                }
                if (!hasUsers) System.out.println("No users found.");
            } catch (Exception e) {
                System.out.println("Table 'users' might not exist yet.");
            }

            System.out.println("\n--- CHAT SESSIONS ---");
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM chat_session")) {
                boolean hasSessions = false;
                while (rs.next()) {
                    hasSessions = true;
                    System.out.println("ID: " + rs.getInt("id") + 
                                     " | Title: " + rs.getString("title") + 
                                     " | User ID: " + rs.getInt("user_id"));
                }
                if (!hasSessions) System.out.println("No sessions found.");
            } catch (Exception e) {
                System.out.println("Table 'chat_session' might not exist yet.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
