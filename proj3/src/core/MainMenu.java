//package core;
//
//import edu.princeton.cs.algs4.StdDraw;
//import tileengine.TERenderer;
//
//import java.awt.*;
//import java.io.*;
//
//public class MainMenu {
//    public static void showMainMenu() {
//        while (true) {
//            if (StdDraw.hasNextKeyTyped()) {
//                char key = Character.toLowerCase(StdDraw.nextKeyTyped());
//                switch (key) {
//                    case 'n':
//                    case 'N':
//                        startNewGame();
//                        return;
//                    case 'l':
//                    case 'L':
//                        loadSavedGame();
//                        return;
//                    case ':':
//                        handleColonCommand();
//                        return;
//                    case 'q':
//                    case 'Q':
//                        quitGame();
//                        return;
//                    default:
//                        // Handle other keys if needed
//                        break;
//                }
//            }
//        }
//    }
//
//    private static void startNewGame() {
//        // Implement logic to start a new game
//        // For example:
//        System.out.println("Starting a new game...");
//    }
//
//    private static void loadSavedGame() {
//        // Implement logic to load a saved game
//        // For example:
//        System.out.println("Loading saved game...");
//    }
//
//    private static void handleColonCommand() {
//        if (StdDraw.hasNextKeyTyped()) {
//            char command = Character.toUpperCase(StdDraw.nextKeyTyped());
//            if (command == 'Q') {
//                saveAndQuit();
//    private long SEED;
//    private static final int MENUW = 60;
//    private static final int MENUH = 40;
//    private String s;
//    private boolean isGameOver;
//    private final TERenderer ter = new TERenderer();
//
//    private void showMenu() {
//        Font title = new Font("Monaco", Font.BOLD, 25);
//        Font mainMenu = new Font("Monaco", Font.PLAIN, 16);
//        StdDraw.setFont(title);
//        StdDraw.setPenColor(Color.white);
//        StdDraw.text(MENUW / 2, MENUH * 2 / 3, "CS61B Build Your Own World");
//        StdDraw.setFont(mainMenu);
//        StdDraw.text(MENUW / 2, MENUH * 5.5 / 10, "New Game (n / N)");
//        StdDraw.text(MENUW / 2, MENUH * 4.5 / 10, "Load Game (l / L)");
//        StdDraw.text(MENUW / 2, MENUH * 3.5 / 10, "Quit (q / Q)");
//    }
//
//    private void showBlank() {
//        isGameOver = false; //initialize the settings
//
//        StdDraw.clear();
//        StdDraw.enableDoubleBuffering();
//        StdDraw.setCanvasSize(MENUW * 16, MENUH * 16);
//        Font font = new Font("Monaco", Font.BOLD, 100);
//        StdDraw.setFont(font);
//        StdDraw.setXscale(0, MENUW);
//        StdDraw.setYscale(0, MENUH);
//        StdDraw.clear(Color.BLACK);
//    }
//
//    private long getStringtoNum(String str) {
//        str = str.trim();
//        String str2 = "";
//        if (!"".equals(str)) {
//            for (int i = 0; i < str.length(); i++) {
//                if (str.charAt(i) >= 48 && str.charAt(i) <= 57) {
//                    str2 = str2 + str.charAt(i);
//                }
//            }
//        }
//        return Long.parseLong(str2);
//    }
//
//    public String playWithKeyboard() {
//        showBlank();
//        showMenu();
//        StdDraw.text(MENUW / 2, MENUH / 4, "Press your choice please: ");
//        StdDraw.show();
//        StdDraw.enableDoubleBuffering();
//        while (true) {
//            s = "";
//            if (!StdDraw.hasNextKeyTyped()) {
//                continue;
//            }
//            char key = StdDraw.nextKeyTyped();
//            s += key;
//            StdDraw.enableDoubleBuffering();
//            StdDraw.clear(Color.BLACK);
//            showMenu();
//            StdDraw.text(MENUW / 2, MENUH / 4, "Press your choice please: " + s);
//            StdDraw.show();
//            switch (key) {
//                case ('n'):
//                case ('N'): {
//                    String sd = "";
//                    String trueSeed = "";
//                    char c = 'l';
//                    StdDraw.clear(Color.BLACK);
//                    showMenu();
//                    StdDraw.text(MENUW / 2, MENUH / 4,
//                            "Now please input a seed, then press 's' to start the game.");
//                    StdDraw.show();
//                    do {
//                        if (!StdDraw.hasNextKeyTyped()) {
//                            continue;
//                        }
//                        c = StdDraw.nextKeyTyped();
//                        if (c >= 48 && c <= 57) {
//                            trueSeed += String.valueOf(c);
//                        }
//                        sd += String.valueOf(c);
//                        if (c != 's') {
//                            StdDraw.clear(Color.BLACK);
//                            showMenu();
//                            StdDraw.text(MENUW / 2, MENUH / 4, "Your seed is: " + sd);
//                            StdDraw.show();
//                        } else {
//                            return sd;
//                        }
//                    } while (c != 's');
//
//                    SEED = getStringtoNum(trueSeed);
//                    StdDraw.pause(500);
//                    System.out.println("## Game final SEED: " + SEED);
//                }
////                case ('l'):
////                case ('L'): {
////                    World c = loadWorld();
////                    ter.initialize(80, 30);
////                    ter.renderFrame(world);
////                    isGameOver = false;
////                    World.runGame();
////                    break;
////                }
//                case ('q'):
//                case ('Q'): {
//                    isGameOver = true;
//                    System.exit(0);
//                    break;
//                }
//                default:
//            }
//        }
//    }
//
//    private static void saveAndQuit() {
//        // Implement logic to save the game state and quit
//        // For example:
//        System.out.println("Saving and quitting...");
//        // Save game state
//        // Quit the program
//        System.exit(0);
//    }
//
//    private static void quitGame() {
//        // Implement logic to quit the game without saving
//        // For example:
//        System.out.println("Quitting without saving...");
//        // Quit the program
//        System.exit(0);
//    public World loadWorld() {
//        File f = new File("./World.txt");
//        if (f.exists()) {
//            try {
//                FileInputStream fs = new FileInputStream(f);
//                ObjectInputStream os = new ObjectInputStream(fs);
//                return (World) os.readObject();
//            } catch (FileNotFoundException e) {
//                System.out.println("file not found");
//                System.exit(0);
//            } catch (IOException e) {
//                System.out.println(e);
//                System.exit(0);
//            } catch (ClassNotFoundException e) {
//                System.out.println("class not found");
//                System.exit(0);
//            }
//        }
//        /* In the case no World has been saved yet, we return a new one. */
//        return new World(567);
//    }
//}
