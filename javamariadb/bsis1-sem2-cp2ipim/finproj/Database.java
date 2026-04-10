import java.io.FileReader;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Connection;
import java.util.Properties;

public class Database {
	private static Properties config;

	static {
		config = new Properties();
		try {
			config.load(new FileReader("config.properties"));
		} catch (Exception error) {
			System.out.println("Error reading config.properties...");
			System.exit(1);
		}
	}

	public static Connection connect() {
		String url = config.getProperty("db.url");
		String user = config.getProperty("db.user");
		String password = config.getProperty("db.password");
		try {
			return DriverManager.getConnection(url, user, password);
		} catch (Exception error) {
			System.out.println("Error connecting to database");
			System.exit(1);
		}
		return null;
	}
}
