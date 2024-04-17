package core;

import edu.princeton.cs.algs4.WeightedQuickUnionUF;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

<<<<<<< HEAD
import edu.princeton.cs.algs4.StdDraw;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

=======
>>>>>>> 8e6462d88d17bc09c90e15584fe17466d70398a0
public class World {
    private static final int WIDTH = 40;
    private static final int HEIGHT = 40;
    private static final long SEED = 2873;
    private static final Random RANDOM = new Random(SEED);
    private static final double MIN_AREA_PERCENT = 0.3;
    private static final double MAX_AREA_PERCENT = 0.6;
    private static final int MIN_ROOM_WIDTH = 2;
    private static final int MAX_ROOM_WIDTH = 4;
    private static final int MIN_ROOM_HEIGHT = 2;
    private static final int MAX_ROOM_HEIGHT = 8;

<<<<<<< HEAD
    private TETile[][] world;
    private Graph graph;

    public World() {
        world = new TETile[WIDTH][HEIGHT];
        graph = new Graph(WIDTH, HEIGHT);
        initialize();
        generateRooms();
        generateHallways();
    }

    private void initialize() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                world[x][y] = Tileset.NOTHING;
            }
        }
    }

    private int generateWidth() {
        return RANDOM.nextInt(MAX_ROOM_WIDTH - MIN_ROOM_WIDTH + 1) + MIN_ROOM_WIDTH;
    }

    private int generateHeight() {
        return RANDOM.nextInt(MAX_ROOM_HEIGHT - MIN_ROOM_HEIGHT + 1) + MIN_ROOM_HEIGHT;
    }

    private int generateStartX() {
        return RANDOM.nextInt(WIDTH);
    }

    private int generateStartY() {
        return RANDOM.nextInt(HEIGHT);
    }

    private boolean isValid(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private void generateRoom() {
        int randomWidth = generateWidth();
        int randomHeight = generateHeight();
        int startX = generateStartX();
        int startY = generateStartY();

        for (int x = startX; x < startX + randomWidth && x < WIDTH; x++) {
            for (int y = startY; y < startY + randomHeight && y < HEIGHT; y++) {
                if (isValid(x, y)) {
                    world[x][y] = Tileset.FLOOR;
                }
            }
        }
    }

    private void generateRooms() {
        double totalAreaPercent = 0.0;

        while (totalAreaPercent < MIN_AREA_PERCENT) {
            generateRoom();
            totalAreaPercent = calculateTotalArea() / (double) (WIDTH * HEIGHT);
        }
    }

    private int calculateTotalArea() {
        int totalArea = 0;

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (world[x][y] == Tileset.FLOOR) {
                    totalArea++;
                }
            }
        }

        return totalArea;
    }

    private void generateHallways() {
        // Generate horizontal hallways
        for (int y = 1; y < HEIGHT - 1; y += 2) {
            for (int x = 0; x < WIDTH - 1; x++) {
                if (world[x][y] == Tileset.FLOOR && world[x + 1][y] == Tileset.FLOOR) {
                    for (int i = x; i <= x + 1; i++) {
                        world[i][y] = Tileset.FLOOR;
                    }
                }
            }
        }

        // Generate vertical hallways
        for (int x = 1; x < WIDTH - 1; x += 2) {
            for (int y = 0; y < HEIGHT - 1; y++) {
                if (world[x][y] == Tileset.FLOOR && world[x][y + 1] == Tileset.FLOOR) {
                    for (int i = y; i <= y + 1; i++) {
                        world[x][i] = Tileset.FLOOR;
                    }
                }
            }
        }
    }


    public void draw() {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);
        ter.renderFrame(world); // Render the world
    }

    public static void main(String[] args) {
        World world = new World();
        world.draw();
    }
}