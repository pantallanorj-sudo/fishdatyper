import com.googlecode.lanterna.*;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

import java.io.IOException;
import java.util.*;

public class Combat {
    // Word database: 5 words for each length 3-7
    static final String[][] WORDS = {
        {"CAT", "DOG", "BAT", "HAT", "RAT"},
        {"FISH", "BIRD", "LION", "DEER", "FROG"},
        {"SHARK", "WHALE", "SNAKE", "TIGER", "EAGLE"},
        {"TURTLE", "RABBIT", "MONKEY", "DONKEY", "SPIDER"},
        {"OCTOPUS", "DOLPHIN", "CHEETAH", "PANTHER", "LEOPARD"}
    };
    
    // Game state
    Screen screen;
    TextGraphics graphics;
    Random random = new Random();
    List<Fish> fishes = new ArrayList<>();
    boolean gameOver;
    int gold;
    long startTime;
    long deathTime;
    long lastMoveTime;
    long lastSpawnTime;
    int moveSpeed = 400;
    int spawnRate = 2500;
    
    // Fish stores word, lane, x position, and typing progress
    class Fish {
        String word;
        int lane;
        int x;
        int progress;
        
        Fish(String word, int lane, int x) {
            this.word = word;
            this.lane = lane;
            this.x = x;
        }
        
        char nextLetter() {
            return progress < word.length() ? word.charAt(progress) : '\0';
        }
        
        int width() {
            return word.length() + 6; // <(WORD)><|
        }
    }
    
    public static void main(String[] args) throws Exception {
        new Combat().run();
    }
    
    void run() throws Exception {
        setupTerminal();
        startTime = System.currentTimeMillis();
        
        while (true) {
            long now = System.currentTimeMillis();
            handleInput(now);
            if (!gameOver) updateGame(now);
            draw();
            Thread.sleep(16);
        }
    }
    
    void setupTerminal() throws IOException {
        screen = new TerminalScreen(new DefaultTerminalFactory().createTerminal());
        screen.startScreen();
        screen.setCursorPosition(null);
        graphics = screen.newTextGraphics();
    }
    
    void handleInput(long now) throws IOException {
        KeyStroke key = screen.pollInput();
        if (key == null) return;
        
        if (key.getKeyType() == KeyType.Escape) {
            screen.stopScreen();
            System.exit(0);
        }
        
        if (gameOver) {
            screen.stopScreen();
            System.exit(0);
        }
        
        if (key.getKeyType() == KeyType.Character) {
            handleTyping(Character.toUpperCase(key.getCharacter()));
        }
    }
    
    void handleTyping(char typedChar) {
        for (Fish fish : fishes) {
            char needed = fish.nextLetter();
            
            if (needed == typedChar) {
                fish.progress++;
                if (fish.progress == fish.word.length()) {
                    fishes.remove(fish);
                    gold++;
                    break;
                }
            } else if (fish.progress > 0 && typedChar != fish.word.charAt(0)) {
                fish.progress = 0;
            }
        }
    }
    
    void updateGame(long now) {
        if (now - lastMoveTime > moveSpeed) {
            moveFishes();
            checkCollisions(now);
            lastMoveTime = now;
        }
        
        if (now - lastSpawnTime > spawnRate) {
            spawnFish();
            lastSpawnTime = now;
            increaseDifficulty();
        }
    }
    
    void moveFishes() {
        for (Fish fish : fishes) {
            fish.x--;
        }
    }
    
    void checkCollisions(long now) {
        for (Fish fish : fishes) {
            if (fish.x + 2 <= 4) { // <( hits stickman
                gameOver = true;
                deathTime = now;
                return;
            }
        }
    }
    
    void spawnFish() {
        int lane = random.nextInt(5);
        int rightmost = findRightmostInLane(lane);
        
        if (rightmost == -1 || 75 - rightmost > 15) {
            String word = WORDS[random.nextInt(5)][random.nextInt(5)];
            fishes.add(new Fish(word, lane, 75));
        }
    }
    
    int findRightmostInLane(int lane) {
        int rightmost = -1;
        for (Fish fish : fishes) {
            if (fish.lane == lane) {
                rightmost = Math.max(rightmost, fish.x + fish.width());
            }
        }
        return rightmost;
    }
    
    void increaseDifficulty() {
        if (spawnRate > 1200) spawnRate -= 50;
        if (moveSpeed > 200) moveSpeed -= 5;
    }
    
    void draw() throws IOException {
        drawLanes();
        drawStickman();
        drawFishes();
        drawHud();
        screen.refresh();
    }
    
    void drawLanes() {
        for (int i = 0; i < 5; i++) {
            int row = 4 + i * 2;
            graphics.setForegroundColor(TextColor.ANSI.WHITE);
            graphics.drawLine(0, row, 79, row, '-');
            graphics.drawLine(0, row + 1, 79, row + 1, '-');
        }
    }
    
    void drawStickman() {
        graphics.setForegroundColor(TextColor.ANSI.GREEN);
        graphics.putString(3, 5, "O");
        graphics.putString(3, 6, "|");
        graphics.putString(2, 7, "/");
        graphics.putString(4, 7, "\\");
    }
    
    void drawFishes() {
        for (Fish fish : fishes) {
            drawFish(fish);
        }
    }
    
    void drawFish(Fish fish) {
        int row = 5 + fish.lane * 2;
        
        // Draw fish body
        graphics.setForegroundColor(TextColor.ANSI.CYAN);
        graphics.putString(fish.x, row, "<(");
        graphics.putString(fish.x + 2 + fish.word.length(), row, ")><|");
        
        // Draw word with progress colors
        for (int i = 0; i < fish.word.length(); i++) {
            if (i < fish.progress) {
                graphics.setForegroundColor(TextColor.ANSI.GREEN);
                graphics.setModifiers(EnumSet.of(SGR.BOLD));
            } else {
                graphics.setForegroundColor(TextColor.ANSI.RED);
                graphics.setModifiers(EnumSet.noneOf(SGR.class));
            }
            graphics.putString(fish.x + 2 + i, row, String.valueOf(fish.word.charAt(i)));
        }
        graphics.setModifiers(EnumSet.noneOf(SGR.class));
    }
    
    void drawHud() {
        graphics.setForegroundColor(TextColor.ANSI.YELLOW);
        long time = gameOver ? (deathTime - startTime) / 1000 : (System.currentTimeMillis() - startTime) / 1000;
        graphics.putString(60, 1, "Gold:" + gold + " Time:" + time + "s");
        
        if (gameOver) {
            graphics.setForegroundColor(TextColor.ANSI.RED);
            graphics.putString(30, 10, "GAME OVER");
            graphics.putString(30, 11, "Gold:" + gold);
            graphics.putString(30, 12, "Time:" + time + "s");
            graphics.putString(30, 14, "Press any key to exit");
        }
    }
}

