package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;

import java.awt.*;
import java.io.*;

public class MainMenu {
    private long SEED;
    private static final int MENUW = 60;
    private static final int MENUH = 40;
    private String s;
    private boolean isGameOver;
    private final TERenderer ter = new TERenderer();

    private void showMenu() {
        Font title = new Font("Monaco", Font.BOLD, 25);
        Font mainMenu = new Font("Monaco", Font.PLAIN, 16);
        StdDraw.setFont(title);
        StdDraw.setPenColor(Color.white);
        StdDraw.text(MENUW / 2, MENUH * 2 / 3, "CS61B Build Your Own World");
        StdDraw.setFont(mainMenu);
        StdDraw.text(MENUW / 2, MENUH * 5.5 / 10, "New Game (n / N)");
        StdDraw.text(MENUW / 2, MENUH * 4.5 / 10, "Load Game (l / L)");
        StdDraw.text(MENUW / 2, MENUH * 3.5 / 10, "Quit (q / Q)");
    }

    private void showBlank() {
        isGameOver = false; //initialize the settings

        StdDraw.clear();
        StdDraw.enableDoubleBuffering();
        StdDraw.setCanvasSize(MENUW * 16, MENUH * 16);
        Font font = new Font("Monaco", Font.BOLD, 100);
        StdDraw.setFont(font);
        StdDraw.setXscale(0, MENUW);
        StdDraw.setYscale(0, MENUH);
        StdDraw.clear(Color.BLACK);
    }

    private long getStringtoNum(String str) {
        str = str.trim();
        String str2 = "";
        if (!"".equals(str)) {
            for (int i = 0; i < str.length(); i++) {
                if (str.charAt(i) >= 48 && str.charAt(i) <= 57) {
                    str2 = str2 + str.charAt(i);
                }
            }
        }
        return Long.parseLong(str2);
    }

    public String playWithKeyboard() {
        showBlank();
        showMenu();
        StdDraw.text(MENUW / 2, MENUH / 4, "Press your choice please: ");
        StdDraw.show();
        StdDraw.enableDoubleBuffering();
        while (true) {
            s = "";
            if (!StdDraw.hasNextKeyTyped()) {
                continue;
            }
            char key = StdDraw.nextKeyTyped();
            s += key;
            StdDraw.enableDoubleBuffering();
            StdDraw.clear(Color.BLACK);
            showMenu();
            StdDraw.text(MENUW / 2, MENUH / 4, "Press your choice please: " + s);
            StdDraw.show();
            switch (key) {
                case ('n'):
                case ('N'): {
                    String sd = "";
                    String trueSeed = "";
                    char c = 'l';
                    StdDraw.clear(Color.BLACK);
                    showMenu();
                    StdDraw.text(MENUW / 2, MENUH / 4,
                            "Now please input a seed, then press 's' to start the game.");
                    StdDraw.show();
                    do {
                        if (!StdDraw.hasNextKeyTyped()) {
                            continue;
                        }
                        c = StdDraw.nextKeyTyped();
                        if (c >= 48 && c <= 57) {
                            trueSeed += String.valueOf(c);
                        }
                        sd += String.valueOf(c);
                        if (c != 's') {
                            StdDraw.clear(Color.BLACK);
                            showMenu();
                            StdDraw.text(MENUW / 2, MENUH / 4, "Your seed is: " + sd);
                            StdDraw.show();
                        } else {
                            return sd;
                        }
                    } while (c != 's');

                    SEED = getStringtoNum(trueSeed);
                    StdDraw.pause(500);
                    System.out.println("## Game final SEED: " + SEED);
                }
//                case ('l'):
//                case ('L'): {
//                    World c = loadWorld();
//                    ter.initialize(80, 30);
//                    ter.renderFrame(world);
//                    isGameOver = false;
//                    World.runGame();
//                    break;
//                }
                case ('q'):
                case ('Q'): {
                    isGameOver = true;
                    System.exit(0);
                    break;
                }
                default:
            }
        }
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
        return new World(567);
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
