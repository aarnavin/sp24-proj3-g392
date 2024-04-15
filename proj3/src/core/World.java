package core;

import tileengine.TETile;
import tileengine.Tileset;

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
}
