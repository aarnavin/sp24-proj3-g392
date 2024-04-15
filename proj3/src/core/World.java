package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class World {

    private int width;
    private int height;
    private TETile[][] world;
    private Graph graph;

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        world = new TETile[width][height];
        World.fillWithRandomTiles(world); // Fill the world with random tiles
        graph = new Graph(width, height); // Create a graph for connectivity
    }

    // build your own world!

    private static final int WIDTH = 40;
    private static final int HEIGHT = 40;
    private static final long SEED = 2873123;
    private static final Random RANDOM = new Random(SEED);

    /**
     * Fills the given 2D array of tiles with RANDOM tiles.
     * @param tiles
     */
    public static void fillWithRandomTiles(TETile[][] tiles) {
        int height = tiles[0].length;
        int width = tiles.length;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = randomTile();
            }
        }
    }

    /** Picks a RANDOM tile with a 33% change of being
     *  a wall, 33% chance of being a flower, and 33%
     *  chance of being empty space.
     */
    private static TETile randomTile() {
        // The following call to nextInt() uses a bound of 3 (this is not a seed!) so
        // the result is bounded between 0, inclusive, and 3, exclusive. (0, 1, or 2)
        int tileNum = RANDOM.nextInt(3);
        return switch (tileNum) {
            case 0 -> Tileset.WALL;
            case 1 -> Tileset.FLOOR;
            default -> Tileset.NOTHING;
        };
    }



    public static void generateRoom(TETile[][] tiles) {
        int randomWidth = RANDOM.nextInt(WIDTH);
        int randomHeight = RANDOM.nextInt(HEIGHT);
        Graph roomGraph = new Graph(randomWidth, randomHeight);

        // Initialize all tiles with a default tile (e.g., Tileset.NOTHING)
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                tiles[x][y] = Tileset.NOTHING;
            }
        }

        // Generate room structure based on the graph
        for (int x = 0; x < randomWidth; x++) {
            for (int y = 0; y < randomHeight; y++) {
                if (roomGraph.isNode(x, y)) {
                    if (x == 0 || x == randomWidth - 1 || y == 0 || y == randomHeight - 1) {
                        tiles[x][y] = Tileset.WALL; // Set wall tiles for edges of the room
                    } else {
                        tiles[x][y] = Tileset.FLOOR; // Set floor tiles for nodes in the room
                    }
                } else {
                    tiles[x][y] = Tileset.NOTHING; // Set nothing tiles for non-node positions
                }
            }
        }
    }
    

    public static void generateAdjacentRoom(TETile[][] tiles, int x, int y, int width, int height) {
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


    public static void generateHallway(TETile[][] tiles) {
        int randomLength = RANDOM.nextInt(WIDTH); // Random length for the hallway
        Graph hallwayGraph = new Graph(randomLength, 3); // Create a graph for the hallway (width of 3)

        int height = tiles[0].length;
        int width = tiles.length;

        // Initialize all tiles with a default tile (e.g., Tileset.NOTHING)
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = Tileset.NOTHING;
            }
        }

        // Generate hallway structure based on the graph
        for (int x = 0; x < randomLength; x++) {
            for (int y = 0; y < 3; y++) { // Set floor tiles for the hallway width of 3
                if (hallwayGraph.isNode(x, y)) {
                    tiles[x][y] = Tileset.FLOOR;
                }
            }
        }

        // Set walls along all four sides of the hallway
        for (int x = 0; x < randomLength; x++) {
            tiles[x][0] = Tileset.WALL; // Top wall
            tiles[x][2] = Tileset.WALL; // Bottom wall
        }
        for (int y = 0; y < 3; y++) {
            tiles[0][y] = Tileset.WALL; // Left wall
            tiles[randomLength - 1][y] = Tileset.WALL; // Right wall
        }
    }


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

}
