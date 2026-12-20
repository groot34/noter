package com.noter;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.ActionListBox;
import com.googlecode.lanterna.gui2.BasicWindow;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.Interactable;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LayoutData;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class NoteApp {

    private enum State { HOME, NEW, EDITOR, LIST, CONFIRM }

    private static final TextColor PURPLE = TextColor.Factory.fromString("#7C3AED");
    private static final TextColor PINK = TextColor.Factory.fromString("#EC4899");
    private static final TextColor TEXT = TextColor.Factory.fromString("#F8F8F2");
    private static final TextColor MUTED = TextColor.Factory.fromString("#6C7086");
    private static final TextColor GREEN = TextColor.Factory.fromString("#10B981");
    private static final TextColor RED = TextColor.Factory.fromString("#EF4444");
    private static final TextColor BG = TextColor.Factory.fromString("#1E1E2E");

    private final Screen screen;
    private final MultiWindowTextGUI gui;
    private final NoteService service;
    private final BasicWindow window;

    private State state = State.HOME;
    private boolean running = true;

    private final List<NoteService.NoteInfo> notes = new ArrayList<>();
    private String currentNote;
    private String deleteTarget;

    private TextBox nameBox;
    private TextBox editorBox;
    private ActionListBox listBox;
    private Label statusLabel;

    public NoteApp(Screen screen, MultiWindowTextGUI gui, NoteService service) {
        this.screen = screen;
        this.gui = gui;
        this.service = service;

        TerminalSize termSize = screen.getTerminalSize();
        int w = Math.min(92, termSize.getColumns() - 4);
        int h = Math.min(34, termSize.getRows() - 4);

        window = new BasicWindow("noter");
        window.setHints(List.of(Window.Hint.CENTERED, Window.Hint.FIXED_SIZE));
        window.setFixedSize(new TerminalSize(Math.max(w, 40), Math.max(h, 15)));
        window.setComponent(buildHome());
        gui.addWindow(window);
    }

    public void run() throws IOException {
        while (running) {
            gui.updateScreen();
            KeyStroke ks = screen.readInput();
            if (ks == null) {
                continue;
            }
            handleKey(ks);
        }
    }

    private void handleKey(KeyStroke ks) {
        if (ks.getKeyType() == KeyType.EOF) {
            running = false;
            return;
        }
        if (state == State.CONFIRM) {
            handleConfirmKey(ks);
            return;
        }

        Character c = ks.getCharacter();
        char lower = c == null ? 0 : Character.toLowerCase(c);

        if (ks.isCtrlDown() && c != null) {
            switch (lower) {
                case 'n' -> { showNew(); return; }
                case 'l' -> { showList(); return; }
                case 's' -> { if (state == State.EDITOR) saveNote(); return; }
                case 'd' -> { if (state == State.LIST) showConfirm(); return; }
                case 'c' -> { running = false; return; }
            }
        }

        if (ks.getKeyType() == KeyType.Escape) {
            goBack();
            return;
        }

        if (c != null && !ks.isCtrlDown() && !ks.isAltDown()) {
            if (lower == 'q' && state != State.EDITOR && state != State.NEW) {
                running = false;
                return;
            }
        }

        if (ks.getKeyType() == KeyType.Enter) {
            switch (state) {
                case NEW -> { createNote(); return; }
                case LIST -> { openSelected(); return; }
                default -> { }
            }
        }

        gui.handleInput(ks);
    }

    private void handleConfirmKey(KeyStroke ks) {
        Character c = ks.getCharacter();
        char lower = c == null ? 0 : Character.toLowerCase(c);
        if (lower == 'y') {
            confirmDelete();
        } else if (lower == 'n' || ks.getKeyType() == KeyType.Escape) {
            showList();
        }
    }

    private void goBack() {
        switch (state) {
            case NEW, EDITOR, LIST -> showHome();
            default -> { }
        }
    }

    // ---------- actions ----------

    private void createNote() {
        String name = nameBox.getText().trim();
        if (name.isEmpty()) {
            return;
        }
        try {
            String created = service.create(name);
            if (created == null) {
                status("Note already exists");
                return;
            }
            openNote(created);
        } catch (Exception e) {
            status("Error: " + e.getMessage());
        }
    }

    private void openSelected() {
        if (listBox != null && listBox.getSelectedIndex() >= 0
                && listBox.getSelectedIndex() < notes.size()) {
            openNote(notes.get(listBox.getSelectedIndex()).name());
        }
    }

    private void openNote(String name) {
        try {
            String content = service.read(name);
            currentNote = name;
            editorBox = new TextBox(new TerminalSize(78, 20), "", TextBox.Style.MULTI_LINE);
            editorBox.setText(content);
            showEditor();
        } catch (Exception e) {
            status("Error: " + e.getMessage());
        }
    }

    private void saveNote() {
        if (currentNote == null || editorBox == null) {
            return;
        }
        try {
            service.write(currentNote, editorBox.getText());
            showHome();
            status("File Saved Successfully!");
        } catch (Exception e) {
            status("Cannot Save the File :(");
        }
    }

    private void showConfirm() {
        if (listBox == null || listBox.getSelectedIndex() < 0
                || listBox.getSelectedIndex() >= notes.size()) {
            return;
        }
        deleteTarget = notes.get(listBox.getSelectedIndex()).name();
        state = State.CONFIRM;
        window.setComponent(buildConfirm());
        window.invalidate();
    }

    private void confirmDelete() {
        try {
            service.delete(deleteTarget);
        } catch (Exception ignored) {
        }
        deleteTarget = null;
        showList();
    }

    // ---------- screens ----------

    private void showHome() {
        currentNote = null;
        state = State.HOME;
        window.setComponent(buildHome());
        window.invalidate();
    }

    private void showNew() {
        state = State.NEW;
        nameBox = new TextBox();
        window.setComponent(buildNew());
        window.setFocusedInteractable(nameBox);
        window.invalidate();
    }

    private void showEditor() {
        state = State.EDITOR;
        window.setComponent(buildEditor());
        window.setFocusedInteractable(editorBox);
        window.invalidate();
    }

    private void showList() {
        state = State.LIST;
        listBox = new ActionListBox();
        notes.clear();
        try {
            notes.addAll(service.list());
        } catch (Exception e) {
            status("Error listing notes: " + e.getMessage());
        }
        for (NoteService.NoteInfo n : notes) {
            listBox.addItem(n.name() + "    " + n.lastModified(), () -> openNote(n.name()));
        }
        window.setComponent(buildList());
        window.setFocusedInteractable(listBox);
        window.invalidate();
    }

    private Panel basePanel(LinearLayout layout) {
        Panel panel = new Panel();
        panel.setLayoutManager(layout);
        return panel;
    }

    private LayoutData fill() {
        return LinearLayout.createLayoutData(LinearLayout.Alignment.Fill);
    }

    private LayoutData center() {
        return LinearLayout.createLayoutData(LinearLayout.Alignment.Center);
    }

    private Label label(String text, TextColor fg) {
        Label l = new Label(text);
        l.setForegroundColor(fg);
        return l;
    }

    private Panel buttonRow(Button... buttons) {
        Panel row = new Panel();
        row.setLayoutManager(new LinearLayout(Direction.HORIZONTAL).setSpacing(2));
        for (Button b : buttons) {
            row.addComponent(b);
        }
        return row;
    }

    private Panel buildHome() {
        Panel panel = basePanel(new LinearLayout(Direction.VERTICAL).setSpacing(1));

        Label banner = new Label("        noter — Your Personal Note Vault        ");
        banner.setBackgroundColor(PURPLE);
        banner.setForegroundColor(TEXT);
        banner.addStyle(SGR.BOLD);
        panel.addComponent(banner, center());

        panel.addComponent(label("", TEXT), center());
        panel.addComponent(label(
                "Press Ctrl+N to create a new note or Ctrl+L to view your notes",
                MUTED), center());

        panel.addComponent(buttonRow(
                new Button("New Note  (Ctrl+N)", this::showNew),
                new Button("List Notes  (Ctrl+L)", this::showList)), center());

        statusLabel = label("", GREEN);
        panel.addComponent(statusLabel, center());
        return panel;
    }

    private Panel buildNew() {
        Panel panel = basePanel(new LinearLayout(Direction.VERTICAL).setSpacing(1));

        Label prompt = label("Create a new note", PINK);
        prompt.addStyle(SGR.BOLD);
        panel.addComponent(prompt);

        panel.addComponent(label("Enter note name (e.g., my-awesome-note)", MUTED));
        panel.addComponent(nameBox, fill());

        panel.addComponent(buttonRow(
                new Button("Create", this::createNote),
                new Button("Back  (Esc)", this::showHome)), center());

        statusLabel = label("", GREEN);
        panel.addComponent(statusLabel, center());
        return panel;
    }

    private Panel buildEditor() {
        Panel panel = basePanel(new LinearLayout(Direction.VERTICAL).setSpacing(1));

        Label title = label("Editing: " + currentNote, PINK);
        title.addStyle(SGR.BOLD);
        panel.addComponent(title);

        panel.addComponent(editorBox, fill());

        panel.addComponent(buttonRow(
                new Button("Save  (Ctrl+S)", this::saveNote),
                new Button("Back  (Esc)", this::showHome)), center());

        statusLabel = label("", GREEN);
        panel.addComponent(statusLabel, center());
        return panel;
    }

    private Panel buildList() {
        Panel panel = basePanel(new LinearLayout(Direction.VERTICAL).setSpacing(1));

        Label title = new Label("Your Notes");
        title.setBackgroundColor(PURPLE);
        title.setForegroundColor(TEXT);
        title.addStyle(SGR.BOLD);
        panel.addComponent(title, fill());

        if (notes.isEmpty()) {
            panel.addComponent(label("No notes yet — press Ctrl+N to create one", MUTED), fill());
        } else {
            panel.addComponent(listBox, fill());
        }

        panel.addComponent(label("Enter: open   Ctrl+D: delete   Esc: back", MUTED), center());
        panel.addComponent(buttonRow(
                new Button("Open", this::openSelected),
                new Button("Delete", this::showConfirm),
                new Button("Back  (Esc)", this::showHome)), center());

        statusLabel = label("", GREEN);
        panel.addComponent(statusLabel, center());
        return panel;
    }

    private Panel buildConfirm() {
        Panel panel = basePanel(new LinearLayout(Direction.VERTICAL).setSpacing(1));

        Label warn = new Label("DELETE CONFIRMATION\n\nAre you sure you want to delete '"
                + deleteTarget + "'?\n\nY: confirm   N/Esc: cancel");
        warn.setForegroundColor(TEXT);
        warn.setBackgroundColor(RED);
        warn.addStyle(SGR.BOLD);
        panel.addComponent(warn, center());

        panel.addComponent(buttonRow(
                new Button("Yes, delete", this::confirmDelete),
                new Button("Cancel", this::showList)), center());
        return panel;
    }

    private void status(String msg) {
        if (statusLabel != null) {
            statusLabel.setText(msg);
            statusLabel.invalidate();
        }
    }
}
