import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.*;
import com.googlecode.lanterna.terminal.*;

public class Menu {
    public static void main(String[] args) throws Exception {
        Terminal terminal = new DefaultTerminalFactory()
            .setInitialTerminalSize(new TerminalSize(30, 30))
            .createTerminal();
        
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();
        
        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);
        BasicWindow window = new BasicWindow("Menu");
        window.setSize(new TerminalSize(28, 10));
        
        Panel panel = new Panel();
        ActionListBox menu = new ActionListBox(new TerminalSize(20, 5));
        
        menu.addItem("Play", () -> {});
        menu.addItem("Bestiary", () -> {});
        menu.addItem("Leaderboards", () -> {});
        menu.addItem("Backup", () -> {});
        menu.addItem("Exit", () -> window.close());
        
        panel.addComponent(menu);
        window.setComponent(panel);
        
        gui.addWindowAndWait(window);
        screen.stopScreen();
    }
}

