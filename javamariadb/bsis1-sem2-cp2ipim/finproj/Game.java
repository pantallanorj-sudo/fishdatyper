import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Game {
    
    private static final int SIZE = 7;
    private int playerX = 3, playerY = 3;
    private int gold = 100;
    private Screen screen;
    private TextGraphics tg;
    
    // locations: x,y -> unlocked?
    private Map<String, Boolean> locations = new HashMap<>();
    
    public Game() {
        // Top row: 1 (unlocked), 2, 3 (locked)
        locations.put("1,1", true);
        locations.put("3,1", false);
        locations.put("5,1", false);
        // Bottom: B and L (unlocked)
        locations.put("1,5", true);
        locations.put("5,5", true);
    }
    
    public static void main(String[] args) {
        new Game().run();
    }
    
    public void run() {
        try {
            Terminal terminal = new DefaultTerminalFactory().createTerminal();
            screen = new TerminalScreen(terminal);
            screen.startScreen();
            screen.setCursorPosition(null);
            tg = screen.newTextGraphics();
            
            boolean running = true;
            while (running) {
                draw();
                screen.refresh();
                
                KeyStroke key = screen.readInput();
                if (key.getKeyType() == KeyType.ArrowUp) move(0, -1);
                else if (key.getKeyType() == KeyType.ArrowDown) move(0, 1);
                else if (key.getKeyType() == KeyType.ArrowLeft) move(-1, 0);
                else if (key.getKeyType() == KeyType.ArrowRight) move(1, 0);
                else if (key.getKeyType() == KeyType.Enter) handleEnter();
                else if (key.getKeyType() == KeyType.Escape) running = false;
            }
            screen.stopScreen();
        } catch (IOException e) {
            e.printStackTrace();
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
        if (!locations.containsKey(key)) return;
        
        boolean unlocked = locations.get(key);
        if (!unlocked) {
            // TODO: implement unlock condition check
            locations.put(key, true);
        } else {
            enterLocation(playerX, playerY);
        }
    }
    
    private void enterLocation(int x, int y) {
        // TODO: implement location entry logic
        tg.setForegroundColor(TextColor.ANSI.MAGENTA);
        tg.putString(0, SIZE + 5, "Entering location at (" + x + "," + y + ")...      ");
        try {
            screen.refresh();
            Thread.sleep(800);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void draw() {
        screen.clear();
        tg.putString(0, 0, "Arrows: Move | Enter: Unlock/Enter | ESC: Quit");
        
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int sx = x * 2 + 2, sy = y + 2;
                String key = x + "," + y;
                
                if (x == playerX && y == playerY) {
                    tg.setForegroundColor(TextColor.ANSI.YELLOW);
                    tg.putString(sx, sy, "@");
                } else if (x == 3 && y == 3) {
                    tg.setForegroundColor(TextColor.ANSI.WHITE);
                    tg.putString(sx, sy, "H");
                } else if (locations.containsKey(key)) {
                    boolean unlocked = locations.get(key);
                    tg.setForegroundColor(unlocked ? TextColor.ANSI.GREEN : TextColor.ANSI.RED);
                    String symbol = getLocationSymbol(x, y);
                    tg.putString(sx, sy, unlocked ? symbol : "X");
                } else {
                    tg.setForegroundColor(TextColor.ANSI.WHITE);
                    tg.putString(sx, sy, ".");
                }
            }
        }
        
        tg.setForegroundColor(TextColor.ANSI.CYAN);
        tg.putString(0, SIZE + 3, "Pos: (" + playerX + "," + playerY + ") | Gold: " + gold + "g");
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

