package com.noter;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import org.springframework.boot.SpringApplication;

public class NoterApplication {

    private static final TextColor BG = TextColor.Factory.fromString("#1E1E2E");

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--api")) {
            SpringApplication.run(NoterApiApplication.class, args);
            return;
        }
        runTui();
    }

    private static void runTui() throws Exception {
        Screen screen = new DefaultTerminalFactory().createScreen();
        screen.startScreen();
        try {
            MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, BG);
            NoteService service = new NoteService();
            NoteApp app = new NoteApp(screen, gui, service);
            app.run();
        } finally {
            screen.stopScreen();
        }
        System.out.println("Thank you for using noter!");
    }
}
