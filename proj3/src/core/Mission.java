package core;

import edu.princeton.cs.algs4.StdDraw;
<<<<<<< HEAD
import tileengine.TETile;
import tileengine.Tileset;

public class Mission {
    private TETile[][] missionStart;
    public final int WIDTH = 60;
    public final int HEIGHT = 40;
    public Mission() {
        missionStart = new TETile[WIDTH][HEIGHT];
        StdDraw.text(7, 19, "Score: ");


    }

    /**
     public void generateRoom() {
     // Generate random dimensions
     int randomWidth =  generateWidth();
     int randomHeight = generateHeight();
     int startX = generateStartX();
     int startY = generateStartY();

     int roomId = 0;

     Room thisRoom = new Room(roomId, startX, startY, randomWidth, randomHeight);

     int topX = startX + randomWidth - 1;
     int topY = startY + randomHeight - 1;

     if (mi[startX][startY] == Tileset.FLOOR || hasNeighbors(startX, startY)) {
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
     */
}
=======
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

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
    public long seed;
    public Random RANDOM;
    TERenderer ter = new TERenderer();

    public Mission() {
        seed = World.SEED;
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

    public int generateWidth() {
        return RANDOM.nextInt(maxWidth - minWidth + 1) + minWidth;
    }

    public int generateHeight() {
        return RANDOM.nextInt(maxHeight - minHeight + 1) + minHeight;
    }

    public void generateCoins() {
        for (int coinCount = 0; coinCount <= 10; coinCount++) {
            int randomWidth = generateWidth();
            int randomHeight = generateHeight();
            mission[randomWidth][randomHeight] = Tileset.FLOWER;
        }
    }

    public void draw() {
        ter.initialize(WIDTH, HEIGHT);
        ter.renderFrame(mission); // Render the world
    }

    public static void main(String[] args) {
        Mission my = new Mission();
        my.draw();
    }

    private void renderBoard() {
        ter.drawTiles(mission);
        StdDraw.show();
    }

    private boolean isGameOver() {
        return false;
    }

    public void runMission() {
        // Spawn an avatar
        spawnAvatar();

        while (!isGameOver()) {
            // Update the board based on user input
            updateBoard();
            renderBoard();
        }
    }
}
>>>>>>> 28dde34c2ab9fbd9f8e2eec1ce283fad73877623
