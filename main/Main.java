package main;

import javax.swing.SwingUtilities;
import ui.LibraryManagerGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryManagerGUI());
    }
}