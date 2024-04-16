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
    private static TETile[][] world;
    private Graph graph;
    private static int MAX_WIDTH = 4;
    private static int MAX_HEIGHT = 8;
    private static Double MIN_AREA_PERCENT = 0.25;
    private static Double MAX_AREA_PERCENT = 0.5;

    private static final int WIDTH = 40;
    private static final int HEIGHT = 40;
    private static final long SEED = 2873123;
    private static final Random RANDOM = new Random(SEED);



    public World(int width, int height) {
        this.width = width;
        this.height = height;
        world = new TETile[width][height];
        graph = new Graph(width, height); // Create a graph for connectivity
    }

    public static void main(String[] args) {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        TETile[][] randomWorld = new TETile[WIDTH][HEIGHT];

        generateRoom(randomWorld);
        //generateHallways(world);
        //generateRooms(world);

        ter.renderFrame(randomWorld);
    }
    /**
     * Fills the given 2D array of tiles with RANDOM tiles.
     *
     * @param tiles public static void fillWithRandomTiles(TETile[][] tiles) {
     *              int height = tiles[0].length;
     *              int width = tiles.length;
     *              for (int x = 0; x < width; x++) {
     *              for (int y = 0; y < height; y++) {
     *              tiles[x][y] = randomTile();
     *              }
     *              }
     *              }
     *              <p>
     *              /** Picks a RANDOM tile with a 33% change of being
     *              a wall, 33% chance of being a flower, and 33%
     *              chance of being empty space.
     *              <p>
     *              private static TETile randomTile() {
     *              // The following call to nextInt() uses a bound of 3 (this is not a seed!) so
     *              // the result is bounded between 0, inclusive, and 3, exclusive. (0, 1, or 2)
     *              int tileNum = RANDOM.nextInt(3);
     *              return switch (tileNum) {
     *              case 0 -> Tileset.WALL;
     *              case 1 -> Tileset.FLOOR;
     *              default -> Tileset.NOTHING;
     *              };
     *              }
     */

    public static int generateWidth() {
        return RANDOM.nextInt(MAX_WIDTH + 1);
    }

    public static int generateHeight() {
        return RANDOM.nextInt(MAX_WIDTH + 1);
    }

    public static void generateRoom(TETile[][] tiles) {
        // Generate random dimensions
        int randomWidth =  generateWidth();
        int randomHeight = generateHeight();

        // Calculate the area of the generated room
        int area = randomWidth * randomHeight;

        // Initialize all tiles with a default tile
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                tiles[x][y] = Tileset.NOTHING;
            }
        }

        Graph roomGraph = new Graph(randomWidth, randomHeight);

        // Generate room structure based on the graph
        for (int x = 0; x < randomWidth; x++) {
            for (int y = 0; y < randomHeight; y++) {
                if (roomGraph.isNode(x, y)) {
                    tiles[x][y] = Tileset.FLOOR; // Set floor tiles for nodes in the room
                } else {
                    tiles[x][y] = Tileset.NOTHING; // Set nothing tiles for non-node positions
                }
            }
        }
    }

    public static void generateRooms(TETile[][] tiles) {
        double totalAreaPercent = 0.0;

        // Generate rooms until the total area percentage meets the specified criteria
        while (totalAreaPercent < MIN_AREA_PERCENT) {
            // Generate a new room
            generateRoom(tiles);

            // Calculate the total area of the generated rooms
            int totalArea = calculateTotalArea(tiles);

            // Calculate the total area percentage
            totalAreaPercent = (double) totalArea / (WIDTH * HEIGHT);
        }
    }

    private static int calculateTotalArea(TETile[][] tiles) {
        int totalArea = 0;

        // Iterate through all tiles to count the number of floor tiles
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (tiles[x][y] == Tileset.FLOOR) {
                    totalArea++;
                }
            }
        }

        return totalArea;
    }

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
            if (isValidPosition(currentX, currentY)) {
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

    public static boolean isValidPosition(int x, int y) {
        // Implementation to check if the given position (x, y) is within the bounds of the world
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }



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

    public void addWalls(TETile[][] world) {

    }


}
