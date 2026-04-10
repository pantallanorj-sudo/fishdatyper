import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp;
import org.jline.keymap.KeyMap;
import org.jline.utils.NonBlockingReader;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class GameWithMenuJline {

    private Terminal terminal;
    private NonBlockingReader reader;
    
    private boolean running = true;
    private boolean inGame = false;
    private int menuIndex = 0;
    private final String[] menuItems = {"Play", "Bestiary", "Leaderboards", "Exit"};

    // Game state
    private static final int SIZE = 7;
    private int playerX = 3, playerY = 3;
    private int gold = 100;
    private Map<String, Boolean> locations = new HashMap<>();

    public JLineGame() {
        locations.put("1,1", true);
        locations.put("3,1", false);
        locations.put("5,1", false);
        locations.put("1,5", true);
        locations.put("5,5", true);
    }

    public static void main(String[] args) {
        new JLineGame().run();
    }

    public void run() {
        try {
            // Initialize Terminal in raw mode to capture single keypresses
            terminal = TerminalBuilder.builder().system(true).build();
            terminal.enterRawMode();
            reader = terminal.reader();
            
            // Hide cursor and clear screen
            terminal.puts(InfoCmp.Capability.cursor_invisible);
            
            while (running) {
                if (!inGame) {
                    drawMenu();
                    handleMenuInput();
                } else {
                    drawGame();
                    handleGameInput();
                }
            }

            // Cleanup on exit
            terminal.puts(InfoCmp.Capability.cursor_normal);
            terminal.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void drawMenu() {
        terminal.puts(InfoCmp.Capability.clear_screen);
        terminal.writer().println("=== MAIN MENU ===");
        for (int i = 0; i < menuItems.length; i++) {
            if (i == menuIndex) {
                terminal.writer().println("> " + menuItems[i] + " <");
            } else {
                terminal.writer().println("  " + menuItems[i]);
            }
        }
        terminal.flush();
    }

    private void handleMenuInput() throws IOException {
        int code = reader.read();
        switch (code) {
            case 27: // Potential Escape sequence (Arrows)
                int next = reader.read();
                if (next == 91) { // '['
                    int arrow = reader.read();
                    if (arrow == 65) menuIndex = Math.max(0, menuIndex - 1); // Up
                    if (arrow == 66) menuIndex = Math.min(menuItems.length - 1, menuIndex + 1); // Down
                }
                break;
            case 13: // Enter
                if (menuIndex == 0) inGame = true;
                if (menuIndex == 3) running = false;
                break;
        }
    }

    private void drawGame() {
        terminal.puts(InfoCmp.Capability.clear_screen);
        terminal.writer().println("Arrows: Move | Enter: Action | ESC: Menu");
        terminal.writer().println("------------------------------------------");

        for (int y = 0; y < SIZE; y++) {
            StringBuilder line = new StringBuilder("  ");
            for (int x = 0; x < SIZE; x++) {
                String key = x + "," + y;
                if (x == playerX && y == playerY) line.append("\u001B[33m@ \u001B[0m"); // Yellow @
                else if (x == 3 && y == 3) line.append("H ");
                else if (locations.containsKey(key)) {
                    boolean unlocked = locations.get(key);
                    String color = unlocked ? "\u001B[32m" : "\u001B[31m";
                    line.append(color).append(unlocked ? getLocationSymbol(x, y) : "X").append(" \u001B[0m");
                } else {
                    line.append(". ");
                }
            }
            terminal.writer().println(line.toString());
        }

        terminal.writer().println("\n\u001B[36mPos: (" + playerX + "," + playerY + ") | Gold: " + gold + "g\u001B[0m");
        terminal.flush();
    }

    private void handleGameInput() throws IOException {
        int code = reader.read();
        if (code == 27) { // Escape or Arrow
            int next = reader.read(-1);
            if (next == -1) { // Pure Escape
                inGame = false;
                return;
            }
            if (next == 91) { // Arrow sequence
                int arrow = reader.read();
                if (arrow == 65) move(0, -1); // Up
                if (arrow == 66) move(0, 1);  // Down
                if (arrow == 68) move(-1, 0); // Left
                if (arrow == 67) move(1, 0);  // Right
            }
        } else if (code == 13) {
            handleEnter();
        }
    }

    private void move(int dx, int dy) {
        int nx = playerX + dx, ny = playerY + dy;
        if (nx >= 0 && nx < SIZE && ny >= 0 && ny < SIZE) {
            playerX = nx;
            playerY = ny;
        }
    }

    private void handleEnter() {
        String key = playerX + "," + playerY;
        if (locations.containsKey(key) && !locations.get(key)) {
            locations.put(key, true);
        }
    }

    private String getLocationSymbol(int x, int y) {
        if (x == 1 && y == 1) return "1";
        if (x == 3 && y == 1) return "2";
        if (x == 5 && y == 1) return "3";
        if (x == 1 && y == 5) return "B";
        if (x == 5 && y == 5) return "L";
        return "O";
    }
}

