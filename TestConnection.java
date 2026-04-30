import java.sql.Connection;
import java.sql.DriverManager;

public class TestConnection {
    public static void main(String[] args) {
        try {
            System.out.println("Connecting...");
            Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:6432/postgres", "postgres", "123456");
            System.out.println("SUCCESS");
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
