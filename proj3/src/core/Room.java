package core;

import edu.princeton.cs.algs4.WeightedQuickUnionUF;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class Room {
    private int width;
    private int height;
    private TETile[][] world;
    private static int MIN_WIDTH = 3;
    private static int MAX_WIDTH = 4;
    private static int MIN_HEIGHT = 3;
    private static int MAX_HEIGHT = 8;
    private static Double MIN_AREA_PERCENT = 0.3;
    private static Double MAX_AREA_PERCENT = 0.6;

    private static final int WIDTH = 40;
    private static final int W_LOWER_BOUND = 1;
    private static final int HEIGHT = 40;
    private static final int H_LOWER_BOUND = 1;
    private static final long SEED = 28752;
    private static final Random RANDOM = new Random(SEED);

    public int generateWidth() {
        return RANDOM.nextInt(MAX_WIDTH - MIN_WIDTH + 1) + MIN_WIDTH; // Credit to ChatGPT for this logic
    }
    public int generateHeight() {
        return RANDOM.nextInt(MAX_HEIGHT - MIN_HEIGHT + 1) + MIN_HEIGHT;
    }
    public int generateStartX() {
        return RANDOM.nextInt(WIDTH - 4 - W_LOWER_BOUND) + W_LOWER_BOUND; // to fix falling rooms
    }
    public int generateStartY() {
        return RANDOM.nextInt(HEIGHT - 6 - H_LOWER_BOUND) + H_LOWER_BOUND; // to fix falling rooms
    }

    public boolean isValid(int x, int y) {
        // Implementation to check if the given position (x, y) is within the bounds of the world
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    public static int getNodeIndex(int x, int y) {
        return x * HEIGHT + y;
    }


    public void generateRoom() {
        // Generate random dimensions
        int randomWidth =  generateWidth();
        int randomHeight = generateHeight();
        int startX = generateStartX();
        int startY = generateStartY();

        int topX = startX + randomWidth;
        int topY = startY + randomHeight;

        if (world[startX][startY] == Tileset.FLOOR) {
            generateRoom();
        } else {
            // Generate room structure based on the graph from a random point (startX, startY)
            for (int x = startX; x < startX + randomWidth && x < WIDTH; x++) {
                for (int y = startY; y < startY + randomHeight && y < HEIGHT; y++) {
                    if (isValid(x, y) && world[x][y] == Tileset.NOTHING) {
                        world[x][y] = Tileset.FLOOR; // Set floor tiles for nodes in the room
                    }
                }
            }
        }
    }
}
