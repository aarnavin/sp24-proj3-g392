package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;

import java.awt.*;
import java.io.*;

public class MainMenu {
    private static final int W = 60;
    private static final int H = 40;
    private boolean isGameOver;
    private final TERenderer ter = new TERenderer();

    private void showMainMenu() {
        //@Chat GPT was used to customize the main menu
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
        }
    }

    private char getNextKey() {
        while (!StdDraw.hasNextKeyTyped()) {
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
            if (c == '#') {
                String seed = seedBuilder.toString();
                return seed;
            }
            showSeedStatus(seedBuilder.toString());
        }
    }

    private void loadAndRunGame() {
        World w = loadWorld();
        ter.initialize(80, 30);
        ter.renderFrame(w.getWorld());
        isGameOver = false;
        w.runGame();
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



    public World loadWorld() {
        File f = new File("./World.txt");
        if (f.exists()) {
            try {
                FileInputStream fs = new FileInputStream(f);
                ObjectInputStream os = new ObjectInputStream(fs);
                return (World) os.readObject();
            } catch (FileNotFoundException e) {
                System.out.println("file not found");
                System.exit(0);
            } catch (IOException e) {
                System.out.println(e);
                System.exit(0);
            } catch (ClassNotFoundException e) {
                System.out.println("class not found");
                System.exit(0);
            }
        }
        /* In the case no World has been saved yet, we return a new one. */
        return new World(123321);
    }

    private static void saveWorld(World w) {
        File f = new File("./World.txt");
        try {
            if (!f.exists()) {
                f.createNewFile();
            }
            FileOutputStream fs = new FileOutputStream(f);
            ObjectOutputStream os = new ObjectOutputStream(fs);
            os.writeObject(w);
        }  catch (FileNotFoundException e) {
            System.out.println("file not found");
            System.exit(0);
        } catch (IOException e) {
            System.out.println(e);
            System.exit(0);
        }
    }
}