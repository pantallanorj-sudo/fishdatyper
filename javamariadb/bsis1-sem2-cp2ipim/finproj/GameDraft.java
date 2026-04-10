import java.lang.reflect.Array;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.*;
import com.googlecode.lanterna.terminal.*;

public class GameDraft {
	Terminal terminal;
	Screen screen;
	TextGraphics graphics;
	MultiWindowTextGUI gui;

	public enum GameState {
		MAP,
		COMBAT,
		MENU,
		BESTIARY,
		LEADERBOARDS,
		LOGIN,
		REGISTER,
		BACKUP,
		END,
	}

	public class GameMap {
		final int START_ROW = 3;
		final int START_COL = 3;
		int playerRow = START_ROW;
		int playerCol = START_COL;
		int numRows = 7;
		int numCols = 7;

		public class Location {
			int col;
			int row;
			String symbol;
			TextColor color;
			boolean isLocked;
			String description;
			int goldCost;
			GameState gameState;

			public Location(int col, int row, String symbol, TextColor color, boolean isLocked, String description, int goldCost, GameState gameState) {
				this.col = col;
				this.row = row;
				this.symbol = symbol;
				this.color = color;
				this.isLocked = isLocked;
				this.description = description;
				this.goldCost = goldCost;
				this.gameState = gameState;
			}
		}

		Location[] locations = {
			new Location(1, 1, "1", TextColor.ANSI.BLUE, false, "Play pond 1", 100, GameState.COMBAT),
			new Location(3, 1, "2", TextColor.ANSI.BLUE, true, "Play pond 2", 100, GameState.COMBAT),
			new Location(5, 1, "3", TextColor.ANSI.BLUE, true, "Play pond 3", 100, GameState.COMBAT),
			new Location(1, 5, "B", TextColor.ANSI.GREEN, false, "Go to Bestiary", 0, GameState.BESTIARY),
			new Location(5, 5, "L", TextColor.ANSI.MAGENTA, false, "Go to Leadearboards", 0, GameState.LEADERBOARDS),
			new Location(START_COL, START_ROW, "H", TextColor.ANSI.WHITE, false, "Go to Menu", 0, GameState.MENU),
		};

		Location getLocation(int col, int row) {
			for (Location l : locations) {
				if (row == l.row && col == l.col) {
						return l;
				}
			}

			return null;
		}

		void show() {
			try {
				while (gameState == GameState.MAP) {
					screen.clear();
					draw();
					screen.refresh();

					KeyStroke key = screen.readInput();
					switch (key.getKeyType()) {
						case KeyType.ArrowUp -> move(0, -1);
						case KeyType.ArrowDown -> move(0, 1);
						case KeyType.ArrowLeft -> move(-1, 0);
						case KeyType.ArrowRight -> move(1, 0);
						case KeyType.Enter -> {
							Location location = getLocation(playerCol, playerRow);
							if (!location.isLocked) {
								gameState = location.gameState;
							} else if (goldCount >= location.goldCost) {
								location.isLocked = false;
								goldCount -= location.goldCost;
							}
						}
						case KeyType.Escape -> {
							gameState = GameState.MENU;
						}
						default -> {}
					}
				}
				
			} catch (Exception error) {
				error.printStackTrace();
			}
		}

		void draw() {
			int leftMargin = 2;
			int topMargin = 2;
			int columnGap = 2;

      graphics.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
			graphics.putString(leftMargin, 0, String.format("Balance: %dg", goldCount));

			for (int row = 0; row < numRows; row++) {
				for (int col = 0; col < numCols; col++) {
					int screenRow = row + topMargin;
					int screenCol = col * columnGap + leftMargin;

					Location location = getLocation(col, row);

					if (row == playerRow && col == playerCol) {
            graphics.setForegroundColor(TextColor.ANSI.YELLOW);
						graphics.putString(screenCol, screenRow, "@");
						if (location != null) {
							graphics.setForegroundColor(location.isLocked ? TextColor.ANSI.RED : location.color);
							graphics.putString(leftMargin, 1, location.isLocked ? String.format("LOCKED (%dg)", location.goldCost) : location.description);
						}
					} else if (row == START_ROW && col == START_COL) {
            graphics.setForegroundColor(TextColor.ANSI.WHITE);
						graphics.putString(screenCol, screenRow, "H");
					} else if (location != null) {
						graphics.setForegroundColor(location.isLocked ? TextColor.ANSI.RED : location.color);
						graphics.putString(screenCol, screenRow, location.symbol);
					} else {
            graphics.setForegroundColor(TextColor.ANSI.WHITE);
            graphics.putString(screenCol, screenRow, ".");
					}
				}
			}
		}

		void move(int col, int row) {
			if (playerRow + row >= 0 && playerRow + row < numRows && playerCol + col >= 0 && playerCol + col < numCols) {
				playerRow += row;
				playerCol += col;
			}
		}
	}
	
	public class GameMenu {
		int labelIndex = 0;

		String[] labels = {
			"Play",
			"Bestiary",
			"Leaderboards",
			"Backup",
			"Exit",
		};

		GameState[] labelStates = {
			GameState.MAP,
			GameState.BESTIARY,
			GameState.LEADERBOARDS,
			GameState.BACKUP,
			GameState.END,
		};


		void show() {
			try {
				while (gameState == GameState.MENU) {
					screen.clear();
					draw();
					screen.refresh();

					KeyStroke key = screen.readInput();
					switch (key.getKeyType()) {
						case KeyType.ArrowUp -> {
							if (labelIndex - 1 >= 0) {
								labelIndex -= 1;
							}
						}
						case KeyType.ArrowDown -> {
							if (labelIndex + 1 <= labels.length) {
								labelIndex += 1;
							}
						}
						case KeyType.Enter -> {
							gameState = labelStates[labelIndex];
						}
						case KeyType.Escape -> {
							gameState = GameState.END;
						}
						default -> {}
					}
				}
			} catch (Exception error) {
				error.printStackTrace();
			}
		}

		void draw() {
			int leftMargin = 2;
			int topMargin = 2;
			for (int row = 0; row < labels.length; row++) {
				int screenRow =	topMargin + row;
				int screenCol = leftMargin;
				graphics.setForegroundColor(row == labelIndex ? TextColor.ANSI.GREEN : TextColor.ANSI.WHITE);
				graphics.putString(screenCol, screenRow, labels[row]);
			}
		}
	}

	public class GameCombat {

	}

	GameState gameState;
	GameMap gameMap;
	GameMenu gameMenu;
	int goldCount = 0;

	public static void main(String[] args) {
		new GameDraft().run();
	}

	public void run() {
		try {
			terminal = new DefaultTerminalFactory().createTerminal();
			screen = new TerminalScreen(terminal);
			screen.startScreen();
			graphics = screen.newTextGraphics();
			gui = new MultiWindowTextGUI(screen);

			screen.clear();
			screen.setCursorPosition(null);

			gameMap = new GameMap();
			gameMenu = new GameMenu();

			gameState = GameState.MENU;
			while (gameState != GameState.END) {
				screen.clear();
				screen.refresh();
				switch (gameState) {
					case GameState.MAP -> gameMap.show();
					case GameState.MENU -> gameMenu.show();
					default -> {
            Thread.sleep(800);
					}
				}
			}

      screen.stopScreen();

		} catch (Exception error) {
			error.printStackTrace();
		}
	}


}
