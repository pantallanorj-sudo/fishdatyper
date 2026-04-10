import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class main {
    public static void main(String[] args) {
        String url;
        String user;
        String password;
        String dbname;
        
        // config file
        java.util.Properties props = new java.util.Properties();
        try {
            props.load(new java.io.FileInputStream("config.properties"));
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");
            dbname = props.getProperty("db.name");
        } catch (java.io.IOException e) {
            System.err.println("Config file not found: " + e.getMessage());
            return; // Exit if config file is missing
        }

        // Connect to MariaDB
        try {
            Connection connection = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to MariaDB successfully!");
            connection.close();
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage());
        }




        // Simpleng save at load menu
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        System.out.println("\n=== Backup Menu ===");
        System.out.println("1. Save backup");
        System.out.println("2. Load backup");
        System.out.print("Choose option: ");
        int choice = scanner.nextInt();

        if (choice == 1) {
            try {
                Connection connection = DriverManager.getConnection(url, user, password);
                ProcessBuilder pb = new ProcessBuilder("mysqldump", "-u", user, "-p" + password, "-h", "localhost", dbname);
                pb.redirectOutput(new java.io.File("backup.sql"));
                pb.start().waitFor();
                System.out.println("Database backed up to backup.sql");
                connection.close();
            } catch (Exception e) {
                System.err.println("Backup failed: " + e.getMessage());
            }
        } else if (choice == 2) {
            java.io.File backupFile = new java.io.File("backup.sql");
            if (!backupFile.exists()) {
                System.out.println("No backup file found!");
                return;
            }
            try {
                Connection connection = DriverManager.getConnection(url, user, password);
                ProcessBuilder pb = new ProcessBuilder("mysql", "-u", user, "-p" + password, "-h", "localhost", dbname);
                pb.redirectInput(backupFile);
                pb.start().waitFor();
                System.out.println("Database restored from backup.sql");
                connection.close();
            } catch (Exception e) {
                System.err.println("Restore failed: " + e.getMessage());
            }
        } else {
            System.out.println("Invalid option");
        }
        scanner.close();
    }
}