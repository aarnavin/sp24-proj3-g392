package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;

import java.awt.*;
import java.io.*;

public class MainMenu {

    public static void showMainMenu() {
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char key = Character.toLowerCase(StdDraw.nextKeyTyped());
                switch (key) {
                    case 'n':
                    case 'N':
                        startNewGame();
                        return;
                    case 'l':
                    case 'L':
                        loadSavedGame();
                        return;
                    case ':':
                        handleColonCommand();
                        return;
                    case 'q':
                    case 'Q':
                        quitGame();
                        return;
                    default:
                        // Handle other keys if needed
                        break;
                }
            }
        }
    }

    private static void startNewGame() {
        // Implement logic to start a new game
        // For example:
        System.out.println("Starting a new game...");
    }

    private static void loadSavedGame() {
        // Implement logic to load a saved game
        // For example:
        System.out.println("Loading saved game...");
    }

    private static void handleColonCommand() {
        if (StdDraw.hasNextKeyTyped()) {
            char command = Character.toUpperCase(StdDraw.nextKeyTyped());
            if (command == 'Q') {
                saveAndQuit();
            }
        }
    }

    private static void saveAndQuit() {
        // Implement logic to save the game state and quit
        // For example:
        System.out.println("Saving and quitting...");
        // Save game state
        // Quit the program
        System.exit(0);
    }

    private static void quitGame() {
        // Implement logic to quit the game without saving
        // For example:
        System.out.println("Quitting without saving...");
        // Quit the program
        System.exit(0);
    }
}
