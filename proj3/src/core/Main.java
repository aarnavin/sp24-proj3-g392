package core;

import tileengine.TERenderer;
import tileengine.TETile;

import static core.AutograderBuddy.getWorldFromInput;
import static core.World.*;

public class Main {
    private static final int WIDTH = 40;
    private static final int HEIGHT = 40;
    public static void main(String[] args) {

        // build your own world!
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);
        TETile[][] world = getWorldFromInput("n123s"); // Example input string
        ter.renderFrame(world);
    }
}
