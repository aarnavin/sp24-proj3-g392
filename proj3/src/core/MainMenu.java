package core;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;
import utils.FileUtils;

import java.awt.*;
import java.io.*;

public class MainMenu {
    private static final int W = 60;
    private static final int H = 40;
    private static final String SAVE_FILE = "src/save.txt";
    private boolean isGameOver;
    private final TERenderer ter = new TERenderer();

    private void showMainMenu() {
        // Set up colors
        Color backgroundColor = new Color(30, 30, 30);
        Color titleColor = new Color(255, 255, 255);
        Color menuItemColor = new Color(255, 255, 255);
        Color selectionColor = new Color(255, 255, 255);

        // Set up fonts
        Font titleFont = new Font("Monaco", Font.BOLD, 25);
        Font menuFont = new Font("Monaco", Font.PLAIN, 16);

        // Clear the canvas with background color
        StdDraw.clear(backgroundColor);

        // Draw title
        StdDraw.setFont(titleFont);
        StdDraw.setPenColor(titleColor);
        StdDraw.text(W / 2, H * 2 / 3, "CS61B Build Your Own World");

        // Draw menu items
        StdDraw.setFont(menuFont);
        StdDraw.setPenColor(menuItemColor);
        StdDraw.text(W / 2, H * 5.5 / 10, "New Game (n / N)");
        StdDraw.text(W / 2, H * 4.5 / 10, "Load Game (l / L)");
        StdDraw.text(W / 2, H * 3.5 / 10, "Quit (q / Q)");

        // Draw borders around menu items
        drawBorders();

        // Show selection
        int selectedOption = 0; // Change this value based on user input
        drawSelection(selectedOption);

        // Handle mouse clicks
        if (StdDraw.isMousePressed()) {
            double mouseX = StdDraw.mouseX();
            double mouseY = StdDraw.mouseY();
            handleMouseClick(mouseX, mouseY);
        }
    }

    private void handleMouseClick(double mouseX, double mouseY) {
        // Define the boundaries of each menu item based on the borders
        double menuItemWidth = W * 0.2;
        double menuItemHeight = H * 0.08;

        Rectangle newGameBounds = new Rectangle((int) (W / 2 - menuItemWidth / 2), (int) (H * 5.5 / 10
                -
                menuItemHeight / 2), (int) menuItemWidth, (int) menuItemHeight);
        Rectangle loadGameBounds = new Rectangle((int) (W / 2 - menuItemWidth / 2), (int) (H * 4.5 / 10
                -
                menuItemHeight / 2), (int) menuItemWidth, (int) menuItemHeight);
        Rectangle quitGameBounds = new Rectangle((int) (W / 2 - menuItemWidth / 2), (int) (H * 3.5 / 10
                -
                menuItemHeight / 2), (int) menuItemWidth, (int) menuItemHeight);

        // Check if the mouse click falls within the bounds of any menu item
        if (newGameBounds.contains(mouseX, mouseY)) {
            handleNewGameInput();
        } else if (loadGameBounds.contains(mouseX, mouseY)) {
            loadAndRunGame();
        } else if (quitGameBounds.contains(mouseX, mouseY)) {
            quitGame();
        }
    }


    private void drawBorders() {
        double width = W * 0.2;
        double height = H * 0.08;

        StdDraw.setPenColor(Color.WHITE);
        StdDraw.rectangle(W / 2, H * 5.5 / 10, width / 2, height / 2);
        StdDraw.rectangle(W / 2, H * 4.5 / 10, width / 2, height / 2);
        StdDraw.rectangle(W / 2, H * 3.5 / 10, width / 2, height / 2);
    }

    private static void drawSelection(int selectedOption) {
        double x0 = W * 0.4;
        double y0 = H * 0.55;
        double width = W * 0.2;
        double height = H * 0.08;

        double y = y0 - (selectedOption * 0.1 * H);
        StdDraw.setPenColor(new Color(100, 100, 100, 150));
        StdDraw.filledRectangle(W / 2, y, width / 2, height / 2);
    }

    //@Chat GPT was used to create the outline of the input method (and how to organize the methods)
    public String input() {
        showMainMenu();
        StdDraw.text(W / 2, H / 4, "Please enter your choice: ");
        StdDraw.show();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char key = getNextKey();
                switch (key) {
                    case 'n':
                    case 'N':
                        return handleNewGameInput();
                    case 'l':
                    case 'L':
                        loadAndRunGame();
                        break;
                    case 'q':
                    case 'Q':
                        quitGame();
                        break;
                    default:
                }
            } else if (StdDraw.isMousePressed()) {
                double mouseX = StdDraw.mouseX();
                double mouseY = StdDraw.mouseY();
                // Define the boundaries of each menu item based on the borders
                double menuItemWidth = W * 0.2;
                double menuItemHeight = H * 0.08;
                Rectangle newGameBounds = new Rectangle((int) (W / 2 - menuItemWidth / 2), (int) (H * 5.5 / 10
                        -
                        menuItemHeight / 2), (int) menuItemWidth, (int) menuItemHeight);
                Rectangle loadGameBounds = new Rectangle((int) (W / 2 - menuItemWidth / 2), (int) (H * 4.5 / 10
                        -
                        menuItemHeight / 2), (int) menuItemWidth, (int) menuItemHeight);
                Rectangle quitGameBounds = new Rectangle((int) (W / 2 - menuItemWidth / 2), (int) (H * 3.5 / 10
                        -
                        menuItemHeight / 2), (int) menuItemWidth, (int) menuItemHeight);

                // Check if the mouse click falls within the bounds of any menu item
                if (newGameBounds.contains(mouseX, mouseY)) {
                    return handleNewGameInput();
                } else if (loadGameBounds.contains(mouseX, mouseY)) {
                    loadAndRunGame();
                } else if (quitGameBounds.contains(mouseX, mouseY)) {
                    quitGame();
                }
            }
        }
    }


    private char getNextKey() {
        while (!StdDraw.hasNextKeyTyped()) {
            // user input
        }
        return StdDraw.nextKeyTyped();
    }

    private String handleNewGameInput() {
        StringBuilder seedBuilder = new StringBuilder();
        showSeedInputMessage();

        while (true) {
            char c = getNextKey();
            if (Character.isDigit(c)) {
                seedBuilder.append(c);
            }
            if (c == 's') {
                String seed = seedBuilder.toString();
                return seed;
            }
            showSeedStatus(seedBuilder.toString());
        }
    }

    private void loadAndRunGame() {
        ter.initialize(W, H);
        TETile[][] tiles = loadBoard(SAVE_FILE);
        World myWorld = new World(W, H, tiles);
        ter.renderFrame(tiles);
    }

    private void quitGame() {
        isGameOver = true;
        System.exit(0);
    }

    private void showSeedInputMessage() {
        StdDraw.clear(Color.WHITE);
        showMainMenu();
        StdDraw.text(W / 2, H / 4, "Please input a seed number, then press '#' to start the game!");
        StdDraw.show();
    }

    private void showSeedStatus(String seed) {
        StdDraw.clear(Color.WHITE);
        showMainMenu();
        StdDraw.text(W / 2, H / 4, "Your final game seed is: " + seed);
        StdDraw.show();
    }



    public TETile[][] loadBoard(String filename) {
        String contents = FileUtils.readFile(filename);
        String[] lines = contents.split("\\r?\\n");

        String[] dimensions = lines[0].split(" ");
        int width = Integer.parseInt(dimensions[0]);
        int height = Integer.parseInt(dimensions[1]);

        TETile[][] loadedBoard = new TETile[width][height];

        for (int y = height - 1; y >= 0; y--) {
            String line = lines[height - y];
            for (int x = 0; x < width; x++) {
                char cellChar = line.charAt(x);
                if (cellChar == '1') {
                    loadedBoard[x][y] = Tileset.WALL;
                } else if (cellChar == '2') {
                    loadedBoard[x][y] = Tileset.FLOOR;
                } else if (cellChar == '3') {
                    loadedBoard[x][y] = Tileset.LOCKED_DOOR;
                } else if (cellChar == '4') {
                    loadedBoard[x][y] = Tileset.AVATAR;
                } else if (cellChar == '0') {
                    loadedBoard[x][y] = Tileset.NOTHING;
                }
            }
        }

        return loadedBoard;
    }

    public static void saveBoard() {
        String dimensions = W + " " + H + "\n";

        StringBuilder boardState = new StringBuilder();
        for (int y = H - 1; y >= 0; y--) {
            for (int x = 0; x < W; x++) {
                if (World.world[x][y].equals(Tileset.WALL)) {
                    boardState.append("1");
                } else if (World.world[x][y].equals(Tileset.FLOOR)) {
                    boardState.append("2");
                } else if (World.world[x][y].equals(Tileset.LOCKED_DOOR)) {
                    boardState.append("3");
                } else if (World.world[x][y].equals(Tileset.AVATAR)) {
                    boardState.append("4");
                } else {
                    boardState.append("0");
                }
            }
            boardState.append("\n");
        }

        FileUtils.writeFile(SAVE_FILE, dimensions + boardState.toString());
    }

    public static void saveBoard(TETile[][] tiles) {
        String dimensions = W + " " + H + "\n";

        StringBuilder boardState = new StringBuilder();
        for (int y = H - 1; y >= 0; y--) {
            for (int x = 0; x < W; x++) {
                if (tiles[x][y].equals(Tileset.WALL)) {
                    boardState.append("1");
                } else if (tiles[x][y].equals(Tileset.FLOOR)) {
                    boardState.append("2");
                } else if (tiles[x][y].equals(Tileset.LOCKED_DOOR)) {
                    boardState.append("3");
                } else if (tiles[x][y].equals(Tileset.AVATAR)) {
                    boardState.append("4");
                } else {
                    boardState.append("0");
                }
            }
            boardState.append("\n");
        }

        FileUtils.writeFile(SAVE_FILE, dimensions + boardState.toString());
    }
}
