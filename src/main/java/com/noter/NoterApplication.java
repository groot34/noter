package com.noter;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

public class NoterApplication {

    private static final TextColor BG = TextColor.Factory.fromString("#1E1E2E");

    public static void main(String[] args) throws Exception {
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
