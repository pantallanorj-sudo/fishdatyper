import org.mindrot.jbcrypt.BCrypt;
import java.io.File;

import java.io.FileReader;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.util.Properties;
import java.util.Scanner;

import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;


public class GameSimple2 {
	static LineReader jlineInput;
	static Scanner input;
	static String feedback;
	static boolean hasLogin;

	public static void main(String[] args) {
		try {
			Terminal terminal = TerminalBuilder.builder().jansi(false).jni(false).build();
			jlineInput = LineReaderBuilder.builder().terminal(terminal).build();
		} catch (Exception error) {
			System.out.println("Error reading terminal...");
			System.exit(1);
		}

		input = new Scanner(System.in);

		auth();
	}

	static void auth() {

		hasLogin = false;
		feedback = "";

		while (!hasLogin) {
			clearScreen();
			System.out.println("""
				LOGIN/REGISTER:
				1. Login
				2. Register
				3. Exit
				""");

			System.out.println(feedback);
			System.out.print("Enter a number: ");

			// Get input
			String text = input.nextLine();

			// Check if input is a number
			boolean isInputValid = true;
			int choice = -1;
			try {
				choice = Integer.parseInt(text);
			} catch (Exception error) {
				isInputValid = false;
			}
			
			if (!isInputValid) {
				// If input is not a number
				feedback = "Invalid input. Enter a number.";
			} else if (choice < 1 || choice > 3) {
				// If choice is not in the options
				feedback = "Invalid input. Choose a number between 1 to 3.";
			} else if (choice == 1) {
				// If login
				login();
			} else if (choice == 2) {
				// If register
				register();
			} else {
				// If exit
				System.out.println("Thanks for playing!");
				return;
			}

		}

		menu();
	}
	
	static void register() {
		clearScreen();
		System.out.println("Register");
		System.out.print("Username: ");
		String username = input.nextLine().toLowerCase();
		System.out.print("Password: ");
		String password = input.nextLine();
		System.out.print("Confirm password: ");
		String passwordRepeated = input.nextLine();

		if (password.length() < 1) {
			feedback = "Username must be atleast 1 character long";
		} else if (!Character.isLetter(username.charAt(0))) {
			feedback = "Username must start with a character";
		} else if (!username.chars().allMatch(Character::isLetterOrDigit)) {
			feedback = "Username must only contain letters and numbers";
		} else if (findUsername(username)) {
			feedback = "Username already exists";
		} else if (!password.chars().noneMatch(Character::isWhitespace)) {
			feedback = "Password must not contain whitespace";
		} else if (!password.equals(passwordRepeated)) {
			feedback = "Passwords don't match";
		} else if (password.length() < 8) {
			feedback = "Password must be atleast 8 characters long";
		} else {
			String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));
			String sql = "INSERT INTO Players (Username, PasswordHash) VALUES (?, ?)";
			try (Connection conn = Database.connect();
				PreparedStatement pstmt = conn.prepareStatement(sql);) {
				pstmt.setString(1, username);
				pstmt.setString(2, passwordHash);
				int numRowsAffected = pstmt.executeUpdate();
				
				if (numRowsAffected > 0) {
					feedback = "Registered successfully";
				} else {
					feedback = "Error registering your acccount";
				}
			} catch (Exception error) {
				System.out.println("Error connecting to database");
				System.exit(1);
			}
		}
	}

	static boolean findUsername(String username) {
		String sql = "SELECT * FROM Players WHERE Username = ?";
		try (Connection conn = Database.connect();
			PreparedStatement pstmt = conn.prepareStatement(sql);) {
			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();
			
			return rs.next();
		} catch (Exception error) {
			System.out.println("Error connecting to database");
			System.exit(1);
		}

		return false;
	}

	static void login() {
		clearScreen();
		System.out.println("LOGIN");
		System.out.print("Username: ");
		String username = input.nextLine().toLowerCase();
		System.out.print("Password: ");
		String password = input.nextLine();
		
		if (password.length() < 1) {
			feedback = "Invalid username or password";
		} else if (!Character.isLetter(username.charAt(0))) {
			feedback = "Invalid username or password";
		} else if (!username.chars().allMatch(Character::isLetterOrDigit)) {
			feedback = "Invalid username or password";
		} else if (!findUsername(username)) {
			feedback = "Invalid username or password";
		} else if (!password.chars().noneMatch(Character::isWhitespace)) {
			feedback = "Invalid username or password";
		} else if (password.length() < 8) {
			feedback = "Invalid username or password";
		} else {
			String sql = "SELECT PasswordHash FROM Players WHERE Username = ?";
			try (Connection conn = Database.connect();
					PreparedStatement pstmt = conn.prepareStatement(sql);) {
				pstmt.setString(1, username);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					String storedPasswordHash = rs.getString("PasswordHash");
					hasLogin = BCrypt.checkpw(password, storedPasswordHash);
				}
			} catch (Exception error) {
				System.out.println("Error connecting to database");
				System.exit(1);
			}

			if (hasLogin) {
				System.out.println();
				System.out.println("Login successful!");
				System.out.print("Press any key to continue: ");
				input.nextLine();
			} else {
				feedback = "Invalid username or password";
			}
		}

				
	}

	static void menu() {
		feedback = "";

		boolean isRunning = true;
		while (isRunning) {

			clearScreen();

			System.out.println("""
				MENU:
				1. Play
				2. Bestiary
				3. Leaderboard
				4. Backup
				5. Exit
				""");
			System.out.println(feedback);
			System.out.print("Enter a number: ");
	
			// Get input
			String text = input.nextLine();

			// Check if input is a number
			boolean isInputValid = true;
			int choice = -1;
			try {
				choice = Integer.parseInt(text);
			} catch (Exception error) {
				isInputValid = false;
			}
			
			if (!isInputValid) {
				// If input is not a number
				feedback = "Invalid input. Enter a number.";
			} else if (choice < 1 || choice > 5) {
				// If choice is not in the options
				feedback = "Invalid input. Choose a number between 1 to 5.";
			} else {
				// else (choice is in the options)
				switch (choice) {
					case 1: // Play
						enterMap();
						break;
					case 2:
						enterBestiary();
						break;
					case 3:
						enterLeaderboard();
						break;
					case 4:
						enterBackup();
						break;
					case 5: 
						// Exit
						System.out.println("Thanks for playing!");
						isRunning = false;
						break;
				}
			}
		}
	}


	static void enterMap() {
		
	}

	static void enterBestiary() {

	}

	static void enterLeaderboard() {

	}

	static void enterBackup() {
		clearScreen();

		System.out.println("""
			BACKUP:
			1. Save
			2. Load
			""");
		System.out.print("Enter a number: ");

		// Get input
		String text = input.nextLine();

		// Check if input is a number
		boolean isInputValid = true;
		int choice = -1;
		try {
			choice = Integer.parseInt(text);
		} catch (Exception error) {
			isInputValid = false;
		}
		
		if (!isInputValid) {
			// If input is not a number
			feedback = "Invalid input. Enter a number.";
		} else if (choice < 1 || choice > 2) {
			// If choice is not in the options
			feedback = "Invalid input. Choose a number between 1 to 2.";
		} else if (choice == 1) {
			// if save
			boolean mustSave = true;
			File file = new File("backup.sql");
			if (file.exists()) {
				System.out.println();
				System.out.println("Overwrite the backup file (Enter y to confirm)? ");
				String answer = input.nextLine().toLowerCase();
				mustSave = answer.equals("y");
			}
			if (mustSave) {
				try (Connection conn = Database.connect();
					Statement stmt = conn.createStatement()) {
					stmt.execute("SCRIPT TO 'backup.sql'");
					feedback = "Successfully backed up database";
				} catch (Exception error) {
					System.out.println("Error connecting to database");
					System.exit(1);
				}
			}
		} else {
			// if load
			File file = new File("backup.sql");
			if (file.exists()) {
				try (Connection conn = Database.connect();
					Statement stmt = conn.createStatement()) {
					stmt.execute("RUNSCRIPT FROM 'backup.sql'");
					feedback = "Successfully backed up database";
				} catch (Exception error) {
					System.out.println("Error connecting to database");
					System.exit(1);
				}
			} else {
				feedback = "No backup file found";
			}
		}
	}

	static void clearScreen() {
		// \033[H - put cursor to topleft
		// \033[2J - clear screen
    System.out.print("\033[H\033[2J");
	}
	
}
