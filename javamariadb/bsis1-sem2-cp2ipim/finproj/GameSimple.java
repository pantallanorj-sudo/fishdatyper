import java.util.Scanner;
import org.jline.terminal.TerminalBuilder;
import org.jline.terminal.Terminal;

public class GameSimple {

	static Scanner input;
	static boolean isGameRunning;
	static Terminal terminal;

	public static void main(String[] args) {
		input = new Scanner(System.in);
		try {
			terminal = TerminalBuilder.builder().system(true).build();
		} catch (Exception error) {}

		terminal.enterRawMode();

		isGameRunning = true;
		goToMenu();
	}

	public static void goToMenu() {
		String feedback = "";

		while (isGameRunning) {
			clearScreen();
			System.out.println("""
				Menu:
				1. Play
				2. Bestiary
				3. Leaderboard
				4. Backup
				5. Exit""");

			System.out.print(feedback);
			System.out.print("\nEnter a number: ");

			String text = input.nextLine();
			int num = 0;

			boolean isValidInput = true;
			try {
				num = Integer.parseInt(text);
			} catch (Exception error) {
				isValidInput = false;
			}

			if (!isValidInput) {
				feedback = "\nInvalid input! It must be a number.";
			} else if (num <= 0) {
				feedback = "\nInvalid input! The number must be between 1 to 5. Higher!";
			} else if (num >= 6) {
				feedback = "\nInvalid input! The number must be between 1 to 5. Lower!";
			} else {
				feedback = "";
				switch (num) {
					case 1: 
						goToMap();
						break;
					case 2: 
						goToBestiary();
						break;
					case 3: 
						goToLeaderboard();
						break;
					case 4:
						goToBackup();
						break;
					case 5:
						clearScreen();
						System.out.println("Thanks for playing!");
						return;
					default:
				}
			}
		}
	}


	public static void clearScreen() {
		System.out.print("\033[2J\033[H");
	}

	public static void moveCursor(int x, int y) {
		System.out.printf("\033[%d;%dH", y, x);
	}

	public static void showCursor(boolean mustShow) {
		if (mustShow) {
			System.out.println("\033[?25h");
		} else {
			System.out.println("\033[?25l");
		}
	}

	public static void goToMap() {
		boolean mustExitMap = false;
		int playerRow = 3;
		int playerCol = 3;
		while (!mustExitMap) {
			{
				System.out.println("Map");
				System.out.print("""
					+-----------+
					| 1   2   3 |
					|           |
					|     H     |
					|           |
					| B       L |
					+-----------+""");
				int screenRow = playerRow + 2;
				int	screenCol = 2 * playerCol + 1;
				moveCursor(screenCol, screenRow);
				System.out.println("@");
			}

			{
				terminal.
			}
			try { // TODO: replace with actual backup code
				Thread.sleep(10);
			} catch (Exception e) {}
		}
		showCursor(true);
		System.out.print("Enter any key to go back: ");
		input.nextLine();
	}

	public static void goToBestiary() {
		clearScreen();
		System.out.println("Bestiary");
		System.out.print("Enter any key to go back: ");
		input.nextLine();
	}
	
	public static void goToLeaderboard() {
		clearScreen();
		System.out.println("Leaderboard");
		System.out.print("Enter any key to go back: ");
		input.nextLine();
	}
	
	public static void goToBackup(){
		clearScreen();
		System.out.println("""
			Backup:
			1. Save
			2. Load
			* Enter other key to go back""");
			
		System.out.print("\nEnter a number: ");

		String text = input.nextLine();
		int num = 0;

		boolean isValidInput = true;
		try {
			num = Integer.parseInt(text);
		} catch (Exception error) {
			isValidInput = false;
		}

		if (isValidInput && num >= 1 && num <= 2) {
			if (num == 1) {
					System.out.print("Saving... ");
			} else {
					System.out.print("Loading... ");
			}
			try { // TODO: replace with actual backup code
				Thread.sleep(1000);
			} catch (Exception e) {}
			System.out.println("Done.\n");
			System.out.print("Enter any key to go back: ");
			input.nextLine();
		}
	}
}
