package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Mission {
    private TETile[][] mission;
    private Movement movement;
    public final int WIDTH = 60;
    public final int HEIGHT = 40;
    public final int roomWidth = 25;
    public final int roomHeight = 15;
    private int minWidth;
    private int maxWidth;
    private int minHeight;
    private int maxHeight;
    public int avatarWidth;
    public int avatarHeight;
    private boolean missionOver;
    public long seed;
    public Random RANDOM;
    TERenderer ter = new TERenderer();
    private int score;
    public static int waterLeft = 2;

    public Mission() {
        seed = World.SEED;
        score = World.score;
        RANDOM = new Random(seed);
        mission = new TETile[WIDTH][HEIGHT];
        initialize();
        generateRoom();
        addWalls();
        generateCoins();

        movement = new Movement(WIDTH, HEIGHT, this);
        runMission();
    }

    public TETile[][] getMission() {
        return mission;
    }
    public void initialize() {
        // Initialize all tiles with a default tile
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                mission[x][y] = Tileset.NOTHING;
            }
        }
    }

    public boolean isValid(int x, int y) {
        // Implementation to check if the given position (x, y) is within the bounds of the world
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    public int generateWidth() {
        return RANDOM.nextInt(maxWidth - minWidth + 1) + minWidth;
    }

    public int generateHeight() {
        return RANDOM.nextInt(maxHeight - minHeight + 1) + minHeight;
    }

    public void generateCoins() {
        for (int coinCount = 0; coinCount < waterLeft; coinCount++) {
            int randomWidth = generateWidth();
            int randomHeight = generateHeight();
            mission[randomWidth][randomHeight] = Tileset.WATER;
        }
    }

    private void spawnAvatar() {
        avatarWidth = generateWidth();
        avatarHeight = generateHeight();
        mission[avatarWidth][avatarHeight] = Tileset.AVATAR;
    }
    public void generateRoom() {
        // Generate random dimensions
        int width = roomWidth;
        int height = roomHeight;
        int startX = WIDTH / 2 - width/2;
        int startY = HEIGHT / 2 - height/2;

        int roomId = 0;

        Room thisRoom = new Room(roomId, startX, startY, width, height);

        minWidth = startX;
        minHeight = startY;
        maxWidth = startX + width - 1;
        maxHeight = startY + height - 1;

        // Generate room structure based on the graph from a random point (startX, startY)
        for (int x = startX; x < startX + width && x < WIDTH; x++) {
            for (int y = startY; y < startY + height && y < HEIGHT; y++) {
                if (isValid(x, y) && mission[x][y] == Tileset.NOTHING) {
                    mission[x][y] = Tileset.FLOOR; // Set floor tiles for nodes in the room
                }
            }
        }
    }

    // adds walls at the end
    public void addWalls() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                // Check if the current tile is NOTHING
                if (mission[x][y] == Tileset.NOTHING) {
                    // Check if the current tile has a neighboring tile that is FLOOR
                    if (hasNeighbors(x, y)) {
                        // Set the current tile to WALL
                        mission[x][y] = Tileset.WALL;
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
                if (mission[newX][newY] == Tileset.FLOOR) {
                    return true;
                }
            }
        }
        return false;
    }

//    public void drinkWater() {
//        ArrayList<Integer> waterCoord= hasWater(avatarWidth, avatarHeight);
//        if (!waterCoord.isEmpty()) {
//            int waterX = waterCoord.get(0);
//            int waterY = waterCoord.get(1);
//            avatarWidth = waterX;
//            avatarHeight = waterY;
//            waterCollected++;
//            score = score + 10;
//        }
//    }
//    public ArrayList<Integer> hasWater(int x, int y) {
//        ArrayList<Integer> coordinates = new ArrayList<>();
//        // @Source ChatGPT for the use of a nested array to check for offsets
//        int[][] offsets = {
//                {-1, 0}, {1, 0}, // Left and right
//                {0, -1}, {0, 1}, // Up and down
//                {-1, -1}, {-1, 1}, // Diagonals
//                {1, -1}, {1, 1}
//        };
//
//        // Check all adjacent tiles
//        for (int[] offset : offsets) {
//            int newX = x + offset[0];
//            int newY = y + offset[1];
//
//            // Check if the adjacent tile is within bounds
//            if (newX >= 0 && newX < WIDTH && newY >= 0 && newY < HEIGHT) {
//                // If any adjacent tile is not NOTHING, it has a neighbor
//                if (mission[newX][newY] == Tileset.WATER) {
//                    coordinates.add(newX);
//                    coordinates.add(newY);
//                    return coordinates;
//                }
//            }
//        }
//        return coordinates;
//    }

    private void updateBoard() {
        if (StdDraw.hasNextKeyTyped()) {
            char key = StdDraw.nextKeyTyped();
            // move left
            if (key == 'a') {
                movement.tryMove(-1, 0, this);
                // move down
            } else if (key == 's') {
                movement.tryMove(0, -1, this);
                // move right
            } else if (key == 'd') {
                movement.tryMove(1, 0, this);
                // move up
            } else if (key == 'w') {
                movement.tryMove(0, 1, this);
                // trying to quit
            }
        }
    }

    public void draw() {
        ter.initialize(WIDTH, HEIGHT);
        ter.renderFrame(mission); // Render the world
    }

    private void renderBoard() {
        ter.drawTiles(mission);
        StdDraw.show();
    }

    private boolean isMissionOver() {
        return waterLeft == 0;
    }

    public void runMission() {
        // Spawn an avatar
        spawnAvatar();
        while (!isMissionOver()) {
            //drinkWater();
            // Update the board based on user input
            updateBoard();
            renderBoard();
        }
    }
}
