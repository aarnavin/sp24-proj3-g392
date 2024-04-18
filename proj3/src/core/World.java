package core;

import edu.princeton.cs.algs4.WeightedQuickUnionUF;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.awt.*;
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
    private static Double MIN_AREA_PERCENT = 0.3;
    private static Double MAX_AREA_PERCENT = 0.6;

    private static final int WIDTH = 40;
    private static final int W_LOWER_BOUND = 1;
    private static final int HEIGHT = 40;
    private static final int H_LOWER_BOUND = 1;
    private static final long SEED = 5228;
    private static final Random RANDOM = new Random(SEED);
    private ArrayList<Integer> myRooms;
    private WeightedQuickUnionUF tracker;


    public World() {
        world = new TETile[WIDTH][HEIGHT];
        myRooms = new ArrayList<>();
        initialize();
        generateRooms();
        tracker = new WeightedQuickUnionUF(WIDTH * HEIGHT);
        generateHallways();
        replaceFlower();
        addWalls();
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
        return RANDOM.nextInt(HEIGHT - 7 - H_LOWER_BOUND) + H_LOWER_BOUND; // to fix falling rooms
    }

    public boolean isValid(int x, int y) {
        // Implementation to check if the given position (x, y) is within the bounds of the world
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    public static int getNodeIndex(int x, int y) {
        return x * HEIGHT + y;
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

        int topX = startX + randomWidth - 1;
        int topY = startY + randomHeight - 1;

        if (world[startX][startY] == Tileset.FLOOR || hasNeighbors(startX, startY)) {
            generateRoom();
        } else if (world[topX][topY] == Tileset.FLOOR || hasNeighbors(topX, topY)) {
            generateRoom();
        }
        else {
            // Generate room structure based on the graph from a random point (startX, startY)
            for (int x = startX; x < startX + randomWidth && x < WIDTH; x++) {
                for (int y = startY; y < startY + randomHeight && y < HEIGHT; y++) {
                    if (isValid(x, y) && world[x][y] == Tileset.NOTHING) {
                        world[x][y] = Tileset.FLOOR; // Set floor tiles for nodes in the room
                        myRooms.add(getNodeIndex(x, y));
                    }
                }
            }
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

    public void generateHallway(int nodeIndex1, int nodeIndex2) {
        int x1 = nodeIndex1 / HEIGHT; // x-coordinate of node 1
        int y1 = nodeIndex1 % HEIGHT; // y-coordinate of node 1
        int x2 = nodeIndex2 / HEIGHT; // x-coordinate of node 2
        int y2 = nodeIndex2 % HEIGHT; // y-coordinate of node 2

        // Randomly choose the first type of hallway
        boolean horizontalFirst = RANDOM.nextDouble() < 0.5;

            if (!horizontalFirst) {
                generateVHallway(x1, y1, y2);
                generateHHallway(x1, x2, y1);
            } else {
                generateHHallway(x1, x2, y2);
                generateVHallway(x1, y1, y2);
            }
            System.out.println(tracker.count());
            tracker.union(nodeIndex1, nodeIndex2);
            System.out.println(tracker.count());

    }

    public void generateHallwaysHelper() {
        int numRooms = myRooms.size();
        System.out.println(numRooms);

        int roomIndex1 = RANDOM.nextInt(numRooms);
        int roomIndex2 = RANDOM.nextInt(numRooms);
        while (roomIndex1 == roomIndex2) {
            // Ensure that roomIndex1 and roomIndex2 are different
            roomIndex2 = RANDOM.nextInt(numRooms);
        }

        // Connect the randomly chosen rooms with a hallway
        generateHallway(myRooms.get(roomIndex1), myRooms.get(roomIndex2));

        myRooms.remove(roomIndex1);
        myRooms.remove(roomIndex2);
    }

    public void generateHallways() {
        int numRooms = myRooms.size();
        int boardSize = HEIGHT * WIDTH;
        while (tracker.count() >= boardSize - numRooms + 350) {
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


/**
    private void generateHHallways() {
        double totalAreaPercent = calculateTotalArea() / (double) (WIDTH * HEIGHT);
        ;


        // Generate horizontal hallways
        for (int y = 1; y < HEIGHT - 1; y += 2) {
            for (int x = 0; x < WIDTH - 1; x++) {
                // Generate hallways until the total area percentage meets the specified criteria
                while (totalAreaPercent < 0.31) {
                    // Check that hallway starts from the edge of a room
                    if (world[x][y] == Tileset.FLOOR && world[x + 1][y] == Tileset.NOTHING) {
                        for (int i = x; i <= x + 1; i++) {
                            world[i][y] = Tileset.FLOOR;
                        }
                    }
                    // Calculate the total area percentage
                    totalAreaPercent = calculateTotalArea() / (double) (WIDTH * HEIGHT);
                }
            }
            // Generate vertical hallways
            for (int x = 1; x < WIDTH - 1; x += 2) {
                for (int y1 = 0; y1 < HEIGHT - 1; y1++) {
                    while (totalAreaPercent < 0.32) {
                        if (world[x][y1] == Tileset.FLOOR && world[x][y1 + 1] == Tileset.NOTHING) {
                            for (int i = y1; i <= y1 + 1; i++) {
                                world[x][i] = Tileset.FLOOR;
                            }
                        }
                        // Calculate the total area percentage
                        totalAreaPercent = calculateTotalArea() / (double) (WIDTH * HEIGHT);
                    }
                }
            }
        }
    }

    private void generateVHallways() {
        double totalAreaPercent = calculateTotalArea() / (double) (WIDTH * HEIGHT);;

        // Generate hallways until the total area percentage meets the specified criteria
        while (totalAreaPercent < 0.32) {
            // Generate vertical hallways
            for (int x = 1; x < WIDTH - 1; x += 2) {
                for (int y = 0; y < HEIGHT - 1; y++) {
                    if (world[x][y] == Tileset.FLOOR && world[x][y + 1] == Tileset.NOTHING) {
                        for (int i = y; i <= y + 1; i++) {
                            world[x][i] = Tileset.FLOOR;
                        }
                    }
                    // Calculate the total area percentage
                    totalAreaPercent = calculateTotalArea() / (double) (WIDTH * HEIGHT);
                }
            }
        }
    }
*/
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

    public static void main(String[] args) {
        World world = new World();
        world.draw();
    }
/**
    public static int getRoomStartX(int roomIndex, TETile[][] tiles) {
        // Get the starting x-coordinate of the room based on its index
        int roomStartX = roomIndex * (Graph.getHeight() + 1); // Initial starting x-coordinate of the room

        // Randomly choose an x-coordinate within the room that corresponds to a floor tile
        int randomX = roomStartX + RANDOM.nextInt(Graph.getWidth());

        // Check if the chosen x-coordinate corresponds to a floor tile
        // If not, find the nearest floor tile to the left
        while (randomX >= 0 && tiles[randomX][0] != Tileset.FLOOR) {
            randomX--;
        }

        // Return the final x-coordinate within the room
        return randomX;
    }

    public static int getRoomStartY(int roomIndex, TETile[][] tiles) {
        // Get the starting y-coordinate of the room based on its index
        int roomStartY = 0; // Initial starting y-coordinate of the room (aligned along the bottom)

        // Randomly choose a y-coordinate within the room that corresponds to a floor tile
        int randomY = roomStartY + RANDOM.nextInt(Graph.getHeight());

        // Check if the chosen y-coordinate corresponds to a floor tile
        // If not, find the nearest floor tile to the bottom
        while (randomY >= 0 && tiles[0][randomY] != Tileset.FLOOR) {
            randomY--;
        }

        // Return the final y-coordinate within the room
        return randomY;
    }

    public static void generateHallways(TETile[][] tiles) {
        int NUM_ROOMS = RANDOM.nextInt(20);
        // Initialize disjoint sets for each room
        WeightedQuickUnionUF disjointSet = new WeightedQuickUnionUF(NUM_ROOMS); // Adjust NUM_ROOMS as needed

        // Generate hallways to connect rooms
        for (int roomIndex = 0; roomIndex < NUM_ROOMS; roomIndex++) {
            // Get coordinates of the starting room
            int startX = getRoomStartX(roomIndex, tiles);
            int startY = getRoomStartY(roomIndex, tiles);

            // Generate hallway from the starting room
            generateHallway(tiles, disjointSet, startX, startY);
        }
    }

    private static void generateHallway(TETile[][] tiles, WeightedQuickUnionUF disjointSet, int startX, int startY) {
        int currentX = startX;
        int currentY = startY;

        // Continue generating hallway until reaching another room
        while (true) {
            // Randomly choose a direction to extend the hallway
            int direction = RANDOM.nextInt(4); // Adjust based on your directions (e.g., 0: up, 1: right, 2: down, 3: left)

            // Update current position based on the chosen direction
            switch (direction) {
                case 0: // Up
                    currentY++;
                    break;
                case 1: // Right
                    currentX++;
                    break;
                case 2: // Down
                    currentY--;
                    break;
                case 3: // Left
                    currentX--;
                    break;
            }

            // Check if the new position is within the bounds of the world
            if (isValid(currentX, currentY)) {
                // Check if the new position is a room
                int adjacentRoomIndex = Graph.getNodeIndex(currentX, currentY); // Implement method to get adjacent room index
                if (adjacentRoomIndex != -1) {
                    // If the new position is a room, connect it to the starting room
                    disjointSet.union(startX, adjacentRoomIndex); // Adjust startRoomIndex as needed
                    break; // Exit the loop
                }

                // Update the tile at the new position to represent the hallway
                tiles[currentX][currentY] = Tileset.FLOOR;
            }
        }
    }
 */




    /** public static void generateAdjacentRoom(TETile[][] tiles, int x, int y, int width, int height) {
     // Calculate the position and dimensions of the new room
     int newX, newY, newWidth, newHeight;

     // Determine the side of the given room to place the new room
     Random random = new Random();
     int side = random.nextInt(4); // Randomly choose a side (0: top, 1: right, 2: bottom, 3: left)

     // Calculate the position and dimensions of the new room based on the side
     switch (side) {
     case 0: // Top side
     newX = x;
     newY = y + height + 1; // Place the new room below the given room
     newWidth = random.nextInt(width) + 1; // Random width (at most the width of the given room)
     newHeight = random.nextInt(5) + 3; // Random height (at least 3 tiles)
     break;
     case 1: // Right side
     newX = x + width + 1; // Place the new room to the right of the given room
     newY = y;
     newWidth = random.nextInt(5) + 3; // Random width (at least 3 tiles)
     newHeight = random.nextInt(height) + 1; // Random height (at most the height of the given room)
     break;
     case 2: // Bottom side
     newX = x;
     newY = y - random.nextInt(5) - 3; // Place the new room above the given room
     newWidth = random.nextInt(width) + 1; // Random width (at most the width of the given room)
     newHeight = random.nextInt(5) + 3; // Random height (at least 3 tiles)
     break;
     case 3: // Left side
     newX = x - random.nextInt(5) - 3; // Place the new room to the left of the given room
     newY = y;
     newWidth = random.nextInt(5) + 3; // Random width (at least 3 tiles)
     newHeight = random.nextInt(height) + 1; // Random height (at most the height of the given room)
     break;
     default:
     throw new IllegalArgumentException("Invalid side");
     }

     // Ensure that the new room fits within the bounds of the world
     newWidth = Math.min(newWidth, tiles.length - newX);
     newHeight = Math.min(newHeight, tiles[0].length - newY);

     // Generate the new room
     generateRoom(tiles, newX, newY, newWidth, newHeight);
     }

     */
    /**
     * public static void generateHallway(TETile[][] tiles) {
     * int randomLength = RANDOM.nextInt(WIDTH); // Random length for the hallway
     * Graph hallwayGraph = new Graph(randomLength, 3); // Create a graph for the hallway (width of 3)
     * <p>
     * int height = tiles[0].length;
     * int width = tiles.length;
     * <p>
     * // Initialize all tiles with a default tile (e.g., Tileset.NOTHING)
     * for (int x = 0; x < width; x++) {
     * for (int y = 0; y < height; y++) {
     * tiles[x][y] = Tileset.NOTHING;
     * }
     * }
     * <p>
     * // Generate hallway structure based on the graph
     * for (int x = 0; x < randomLength; x++) {
     * for (int y = 0; y < 3; y++) { // Set floor tiles for the hallway width of 3
     * if (hallwayGraph.isNode(x, y)) {
     * tiles[x][y] = Tileset.FLOOR;
     * }
     * }
     * }
     * <p>
     * // Set walls along all four sides of the hallway
     * for (int x = 0; x < randomLength; x++) {
     * tiles[x][0] = Tileset.WALL; // Top wall
     * tiles[x][2] = Tileset.WALL; // Bottom wall
     * }
     * for (int y = 0; y < 3; y++) {
     * tiles[0][y] = Tileset.WALL; // Left wall
     * tiles[randomLength - 1][y] = Tileset.WALL; // Right wall
     * }
     * }
     */

    /**

    public static void connectRooms(TETile[][] tiles, Graph g1, Graph g2) {
        // Identify the adjacent walls between the two rooms or hallways
        int width1 = g1.getWidth();
        int width2 = g2.getWidth();
        int height1 = g1.getHeight();
        int height2 = g2.getHeight();
        ArrayList<Integer> adjacentWalls = findAdjacentWalls(tiles, width1, height1, width2, height2);

        // Randomly choose one of the adjacent walls
        if (!adjacentWalls.isEmpty()) {
            Random random = new Random();
            int index = random.nextInt(adjacentWalls.size());
            Point chosenWall = adjacentWalls.get(index);

            // Change the chosen wall cell to Tileset.FLOOR
            tiles[chosenWall.x][chosenWall.y] = Tileset.FLOOR;
        }
    }


    private static ArrayList<Integer> findAdjacentWalls(TETile[][] tiles, int width1, int height1, int width2, int height2) {
        ArrayList<Integer> adjacentWalls = new ArrayList<>();

        // Iterate over the boundary cells of both rooms/hallways
        for (int i = 0; i < width1; i++) {
            for (int j = 0; j < height1; j++) {
                // Check if the cell is a wall and has an adjacent floor cell from the other room/hallway
                if (tiles[i][j] == Tileset.WALL && hasAdjacentFloorCell(tiles, i, j, width2, height2)) {
                    adjacentWalls.add();
                }
            }
        }

        return adjacentWalls;
    }

    private static boolean hasAdjacentFloorCell(TETile[][] tiles, int x, int y, int width2, int height2) {
        // Check if any adjacent cell of (x, y) is a floor cell in the other room/hallway
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int nx = x + dx;
                int ny = y + dy;
                if (nx >= x2 && nx < x2 + width2 && ny >= y2 && ny < y2 + height2 && tiles[nx][ny] == Tileset.FLOOR) {
                    return true;
                }
            }
        }
        return false;
    }

    */




}

