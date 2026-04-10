import org.mindrot.jbcrypt.BCrypt;
import java.io.FileReader;
import java.util.Properties;

import java.sql.PreparedStatement;
import java.sql.Connection;

public class LoginSeeder {
	private static Properties config;

	public static void main(String[] args) {
		config = new Properties();
		try {
			config.load(new FileReader("config.properties"));
		} catch (Exception error) {
			System.out.println("Error reading config.properties...");
			System.exit(1);
		}

		String username = config.getProperty("game.default-username");
		String password = config.getProperty("game.default-password");
		String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));

		String sql = "INSERT INTO Players (Username, PasswordHash) VALUES (?, ?)";
		try (Connection conn = Database.connect();
			PreparedStatement pstmt = conn.prepareStatement(sql);) {
			pstmt.setString(1, username);
			pstmt.setString(2, passwordHash);
			int numRowsAffected = pstmt.executeUpdate();
			
			if (numRowsAffected > 0) {
				System.out.printf("Successfully added '%s' to login credentials", username);
			} else {
				System.out.println("Failed to seed default login credentials");
			}
		} catch (Exception error) {
			System.out.println("Error connecting to database");
		}
		
	}
}

