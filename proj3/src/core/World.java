package core;

import edu.princeton.cs.algs4.WeightedQuickUnionUF;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.ArrayList;
import java.util.Random;

public class World {

    private int width;
    private int height;
    private TETile[][] world;
    private static int MIN_WIDTH = 3;
    private static int MAX_WIDTH = 4;
    private static int MIN_HEIGHT = 3;
    private static int MAX_HEIGHT = 8;
    private static final Double MIN_AREA_PERCENT = 0.3;
    private static final int WIDTH = 40;
    private static final int W_LOWER_BOUND = 1;
    private static final int HEIGHT = 40;
    private static final int H_LOWER_BOUND = 1;
    private static final int MINE = 350;
    private static final long SEED = 12321;
    private Random RANDOM;
    private ArrayList<Room> myRooms;
    private WeightedQuickUnionUF tracker;


    public World(long seed) {
        RANDOM = new Random(seed);

        world = new TETile[WIDTH][HEIGHT];
        myRooms = new ArrayList<>();
        initialize();
        generateRooms();
        tracker = new WeightedQuickUnionUF(myRooms.size());
        generateHallways();
        replaceFlower();
        addWalls();
    }

    public TETile[][] getWorld() {
        return world;
    }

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
        return RANDOM.nextInt(HEIGHT - 8 - H_LOWER_BOUND) + H_LOWER_BOUND; // to fix falling rooms
    }

    public boolean isValid(int x, int y) {
        // Implementation to check if the given position (x, y) is within the bounds of the world
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    public static int getNodeIndex(int x, int y) {
        return x * HEIGHT + y;
    }

    public static int getRoomId(Room myRoom) {
        return myRoom.getId();
    }

    public void initialize() {
        // Initialize all tiles with a default tile
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                world[x][y] = Tileset.NOTHING;
            }
        }
    }

    public void generateRoom() {
        // Generate random dimensions
        int randomWidth =  generateWidth();
        int randomHeight = generateHeight();
        int startX = generateStartX();
        int startY = generateStartY();

        int roomId = myRooms.size();

        Room thisRoom = new Room(roomId, startX, startY, width, height);

        int topX = startX + randomWidth - 1;
        int topY = startY + randomHeight - 1;

        if (world[startX][startY] == Tileset.FLOOR || hasNeighbors(startX, startY)) {
            generateRoom();
        } else if (world[topX][topY] == Tileset.FLOOR || hasNeighbors(topX, topY)) {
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
            myRooms.add(thisRoom);
        }
    }

    public void generateRooms() {
        double totalAreaPercent = 0.0;

        // Generate rooms until the total area percentage meets the specified criteria
        while (totalAreaPercent < MIN_AREA_PERCENT) {
            // Generate a new room
            generateRoom();

            // Calculate the total area percentage
            totalAreaPercent = calculateTotalArea() / (double) (WIDTH * HEIGHT);
        }
    }

    private int calculateTotalArea() {
        int totalArea = 0;

        // Iterate through all tiles to count the number of floor tiles
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (world[x][y] == Tileset.FLOOR) {
                    totalArea++;
                }
            }
        }

        return totalArea;
    }

    private void generateVHallway(int x, int startY, int endY) {
        if (startY < endY) {
            for (int y = startY; y <= endY; y++) {
                if (world[x][y] == Tileset.NOTHING || world[x][y] == Tileset.FLOWER) {
                    world[x][y] = Tileset.FLOWER;
                } else {
                    if (y != startY && world[x][y] == Tileset.FLOOR) {
                        break; // Hallway already exists in this column, consider the hallway complete
                    }
                }
            }
        } else {
            for (int y = startY; y >= endY; y--) {
                if (world[x][y] == Tileset.NOTHING || world[x][y] == Tileset.FLOWER) {
                    world[x][y] = Tileset.FLOWER;
                } else {
                    if (y != startY && world[x][y] == Tileset.FLOOR) {
                        break; // Hallway already exists in this column, consider the hallway complete
                    }
                }
            }
        }
    }

    private void generateHHallway(int startX, int endX, int y) {
        if (startX < endX) {
            for (int x = startX; x <= endX; x++) {
                if (world[x][y] == Tileset.NOTHING || world[x][y] == Tileset.FLOWER) {
                    world[x][y] = Tileset.FLOWER;
                } else if (world[x][y] == Tileset.FLOOR) {
                    break; // Hallway already exists in this row, consider the hallway complete
                }
            }
        } else {
            for (int x = startX; x >= endX; x--) {
                if (world[x][y] == Tileset.NOTHING || world[x][y] == Tileset.FLOWER) {
                    world[x][y] = Tileset.FLOWER;
                } else if (world[x][y] == Tileset.FLOOR) {
                    break; // Hallway already exists in this row, consider the hallway complete
                }
            }
        }
    }

    public void generateHallway(Room room1, Room room2) {
        int x1 = room1.getStartX(); // x-coordinate of node 1
        int y1 = room1.getStartY(); // y-coordinate of node 1
        int x2 = room2.getStartX(); // x-coordinate of node 2
        int y2 = room2.getStartY(); // y-coordinate of node 2

        // Randomly choose the first type of hallway
        boolean horizontalFirst = RANDOM.nextDouble() < 0.5;
        if (!horizontalFirst) {
            generateVHallway(x1, y1, y2);
            generateHHallway(x1, x2, y1);
        } else {
            generateHHallway(x1, x2, y2);
            generateVHallway(x1, y1, y2);
        }

        tracker.union(room1.getId(), room2.getId());
    }

    public void generateHallwaysHelper() {
        int numRooms = myRooms.size();

        int roomIndex1 = RANDOM.nextInt(numRooms);
        int roomIndex2 = RANDOM.nextInt(numRooms);
        while (roomIndex1 == roomIndex2) {
            // Ensure that roomIndex1 and roomIndex2 are different
            roomIndex2 = RANDOM.nextInt(numRooms);
        }

        // Connect the randomly chosen rooms with a hallway
        generateHallway(myRooms.get(roomIndex1), myRooms.get(roomIndex2));

    }

    public void generateHallways() {
        int numRooms = myRooms.size();
        int boardSize = HEIGHT * WIDTH;
        while (tracker.count() != 1) {
            generateHallwaysHelper();
        }
    }

    public void replaceFlower() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (world[x][y] == Tileset.FLOWER) {
                    world[x][y] = Tileset.FLOOR;
                }
            }
        }
    }

    // adds walls at the end
    public void addWalls() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                // Check if the current tile is NOTHING
                if (world[x][y] == Tileset.NOTHING) {
                    // Check if the current tile has a neighboring tile that is FLOOR
                    if (hasNeighbors(x, y)) {
                        // Set the current tile to WALL
                        world[x][y] = Tileset.WALL;
                    }
                }
            }
        }
    }

    // Helper method that checks for neighbors, ie FLOOR tiles
    public boolean hasNeighbors(int x, int y) {
        // @Source ChatGPT for the use of a nested array to check for offsets
        int[][] offsets = {
                {-1, 0}, {1, 0}, // Left and right
                {0, -1}, {0, 1}, // Up and down
                {-1, -1}, {-1, 1}, // Diagonals
                {1, -1}, {1, 1}
        };

        // Check all adjacent tiles
        for (int[] offset : offsets) {
            int newX = x + offset[0];
            int newY = y + offset[1];

            // Check if the adjacent tile is within bounds
            if (newX >= 0 && newX < WIDTH && newY >= 0 && newY < HEIGHT) {
                // If any adjacent tile is not NOTHING, it has a neighbor
                if (world[newX][newY] == Tileset.FLOOR) {
                    return true;
                }
            }
        }
        return false;
    }

    public void draw() {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);
        ter.renderFrame(world); // Render the world
    }

    /**public static void main(String[] args) {
        World world = new World();
        world.draw();
    }*/
}
