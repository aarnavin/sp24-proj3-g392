package core;

import java.io.*;
import edu.princeton.cs.algs4.StdDraw;
import edu.princeton.cs.algs4.WeightedQuickUnionUF;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class World {
    static TETile[][] world;
    private int MIN_WIDTH = 3;
    private int MAX_WIDTH = 4;
    private int MIN_HEIGHT = 3;
    private int MAX_HEIGHT = 8;
    private final Double MIN_AREA_PERCENT = 0.16;
    private final int WIDTH = 60;
    private final int W_LOWER_BOUND = 1;
    private final int HEIGHT = 40;
    private final int H_LOWER_BOUND = 1;
    private Random RANDOM;
    private ArrayList<Room> myRooms;
    private WeightedQuickUnionUF tracker;
    // avatar width
    int avatarWidth;
    // avatar height
    int avatarHeight;
    // mission width
    int missionWidth;
    // mission height
    private int missionHeight;
    // Checks for if the game is over
    private Movement movement;
    private boolean isGameOver;
    private boolean hasMission;
    private final TERenderer ter = new TERenderer();
    static long SEED;
    private static int score = 0;


    public World(long seed) {
        RANDOM = new Random(seed);
        SEED = seed;
        world = new TETile[WIDTH][HEIGHT];
        myRooms = new ArrayList<>();
        initialize();
        generateRooms();
        tracker = new WeightedQuickUnionUF(myRooms.size());
        generateHallways();
        replaceFlower();
        addWalls();

        generateMission();

        movement = new Movement(WIDTH, HEIGHT, this);
        runGame();
    }

    public World(int W, int H, TETile[][] tiles) {
        world = new TETile[W][H];
        ter.renderFrame(tiles);

        runGame(tiles);
    }

    public TETile[][] getWorld() {
        return world;
    }

    public int generateWidth() {
        return RANDOM.nextInt(MAX_WIDTH - MIN_WIDTH + 1) + MIN_WIDTH; // Credit to ChatGPT for this logic
    }

    public int generateInBounds(int min, int max) {
        return RANDOM.nextInt(max - min + 1) + min; // Credit to ChatGPT for this logic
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

    public int generateRoomId() {
        return RANDOM.nextInt(myRooms.size());
    }


    public boolean isValid(int x, int y) {
        // Implementation to check if the given position (x, y) is within the bounds of the world
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
    // Checks if the game is over
    private boolean isGameOver() {
        return isGameOver;
    }
    public int getRoomId(int x, int y) {
        for (Room room : myRooms) {
            int roomStartX = room.getStartX();
            int roomStartY = room.getStartY();
            int roomEndX = roomStartX + room.getWidth() - 1;
            int roomEndY = roomStartY + room.getHeight() - 1;

            if (x >= roomStartX && x <= roomEndX && y >= roomStartY && y <= roomEndY) {
                return room.getId();
            }
        }
        // If the coordinates don't belong to any room, return -1 or any other appropriate value
        return -1;
    }

    public void initialize() {
        // Initialize all tiles with a default tile
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                world[x][y] = Tileset.NOTHING;
            }
        }
    }

    // Spawn an avatar and set its position to a random floor tile
    // generate a random index, and choose that room and place the avatar within that room
    private void spawnAvatar() {
        int randomRoomId = generateRoomId();
        Room avatarRoom = myRooms.get(randomRoomId);

        int startX = avatarRoom.getStartX();
        int startY = avatarRoom.getStartY();
        int roomX = avatarRoom.getWidth();
        int roomY = avatarRoom.getHeight();

        int randomWidth = generateInBounds(startX, startX + roomX - 1);
        int randomHeight = generateInBounds(startY, startY + roomY - 1);

        world[randomWidth][randomHeight] = Tileset.AVATAR;
        avatarHeight = randomHeight;
        avatarWidth = randomWidth;
    }

    // Method to find the nearest floor tile and place the avatar
    // Credits to Chat GPT for the logic on how to avoid stack overflow error from recursion
    private void findNearestFloorTileAndPlaceAvatar() {
        for (int radius = 1; radius < Math.max(WIDTH, HEIGHT); radius++) {
            for (int x = -radius; x <= radius; x++) {
                for (int y = -radius; y <= radius; y++) {
                    int targetX = WIDTH / 2 + x;
                    int targetY = HEIGHT / 2 + y;

                    if (isValid(targetX, targetY) && world[targetX][targetY] == Tileset.FLOOR) {
                        world[targetX][targetY] = Tileset.AVATAR;
                        avatarHeight = targetX;
                        avatarWidth = targetY;
                        return;
                    }
                }
            }
        }
    }

    // Spawn an avatar and set its position to a random floor tile
    private void generateMission() {
        int randomWidth = generateWidth();
        int randomHeight = generateHeight();
        if (world[randomWidth][randomHeight] != Tileset.FLOOR) {
            findNearestFloorTileAndPlaceMission();
        } else {
            world[randomWidth][randomHeight] = Tileset.LOCKED_DOOR;
            missionHeight = randomHeight;
            missionWidth = randomWidth;
        }
    }

    // Check for mission
    private void checkMission() {
        if (hasMission(avatarWidth, avatarHeight)) {
            hasMission = true;
        }
    }

    private void findNearestFloorTileAndPlaceMission() {
        for (int radius = 1; radius < Math.max(WIDTH, HEIGHT); radius++) {
            for (int x = -radius; x <= radius; x++) {
                for (int y = -radius; y <= radius; y++) {
                    int targetX = WIDTH / 2 + x;
                    int targetY = HEIGHT / 2 + y;

                    if (isValid(targetX, targetY) && world[targetX][targetY] == Tileset.FLOOR) {
                        world[targetX][targetY] = Tileset.LOCKED_DOOR;
                        missionHeight = targetY;
                        missionWidth = targetX;
                        return;
                    }
                }
            }
        }
    }
    // Define lastKey as a class member so its value persists between method calls
    private char lastKey = 'a';

    private void updateBoard() {
        if (StdDraw.hasNextKeyTyped()) {
            char key = StdDraw.nextKeyTyped();
            // move left
            if (key == 'a') {
                movement.tryMove(-1, 0, this);
            } else if (key == 's') {
                movement.tryMove(0, -1, this);
            } else if (key == 'd') {
                movement.tryMove(1, 0, this);
            } else if (key == 'w') {
                movement.tryMove(0, 1, this);
            } else if (lastKey == ':') {
                // If the previous input was ':', check if the current input is 'q'
                if (key == 'q' || key == 'Q') {
                    isGameOver = true;
                    MainMenu.saveBoard();
                    System.exit(0); // Exit the method
                }
            }
            // Update lastKey
            lastKey = key;
        }
    }

    private void updateBoard(TETile[][] tiles, int avaX, int avaY) {
        if (StdDraw.hasNextKeyTyped()) {
            char key = StdDraw.nextKeyTyped();
            // move left
            if (key == 'a') {
                movement.tryMove(-1, 0, tiles);
            } else if (key == 's') {
                movement.tryMove(0, -1, tiles);
            } else if (key == 'd') {
                movement.tryMove(1, 0, tiles);
            } else if (key == 'w') {
                movement.tryMove(0, 1, tiles);
            } else if (lastKey == ':') {
                // If the previous input was ':', check if the current input is 'q'
                if (key == 'q' || key == 'Q') {
                    isGameOver = true;
                    MainMenu.saveBoard(tiles);
                    System.exit(0); // Exit the method
                }
            }
            // Update lastKey
            lastKey = key;
        }
    }


    public void generateRoom() {
        // Generate random dimensions
        int randomWidth =  generateWidth();
        int randomHeight = generateHeight();
        int startX = generateStartX();
        int startY = generateStartY();

        int roomId = myRooms.size();

        Room thisRoom = new Room(roomId, startX, startY, randomWidth, randomHeight);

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

    private void generateVHallway(int x, int startY, int endY, boolean horizontalFirst) {
        int startX = x;
        if (startY < endY) {
            for (int y = startY; y <= endY; y++) {
                if (world[x][y] == Tileset.NOTHING || world[x][y] == Tileset.FLOWER) {
                    world[x][y] = Tileset.FLOWER;
                } else {
                    if (y != startY && world[x][y] == Tileset.FLOOR) {
                        // Ran into another room while trying to reach destination
                        if (horizontalFirst) {
                            tracker.union(getRoomId(x, y), getRoomId(startX, endY));
                        } else {
                            tracker.union(getRoomId(x, y), getRoomId(startX, startY));
                        }
                    }
                }
            }
        } else {
            for (int y = startY; y >= endY; y--) {
                if (world[x][y] == Tileset.NOTHING || world[x][y] == Tileset.FLOWER) {
                    world[x][y] = Tileset.FLOWER;
                } else {
                    if (y != startY && world[x][y] == Tileset.FLOOR) {
                        // Ran into another room while trying to reach destination
                        if (horizontalFirst) {
                            tracker.union(getRoomId(x, y), getRoomId(startX, endY));
                        } else {
                            tracker.union(getRoomId(x, y), getRoomId(startX, startY));
                        }
                    }
                }
            }
        }
    }

    private void generateHHallway(int startX, int endX, int y, boolean horizontalFirst) {
        int startY = y;
        if (startX < endX) {
            for (int x = startX; x <= endX; x++) {
                if (world[x][y] == Tileset.NOTHING || world[x][y] == Tileset.FLOWER) {
                    world[x][y] = Tileset.FLOWER;
                } else if (world[x][y] == Tileset.FLOOR) {
                    if (horizontalFirst) {
                        tracker.union(getRoomId(x, y), getRoomId(startX, startY));
                    } else {
                        tracker.union(getRoomId(x, y), getRoomId(endX, startY));
                    }
                }
            }
        } else {
            for (int x = startX; x >= endX; x--) {
                if (world[x][y] == Tileset.NOTHING || world[x][y] == Tileset.FLOWER) {
                    world[x][y] = Tileset.FLOWER;
                } else if (world[x][y] == Tileset.FLOOR) {
                    // Ran into another room while trying to reach destination
                    if (horizontalFirst) {
                        tracker.union(getRoomId(x, y), getRoomId(startX, startY));
                    } else {
                        tracker.union(getRoomId(x, y), getRoomId(endX, startY));
                    }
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
            generateVHallway(x1, y1, y2, horizontalFirst);
            generateHHallway(x1, x2, y2, horizontalFirst);
        } else {
            generateHHallway(x1, x2, y1, horizontalFirst);
            generateVHallway(x2, y1, y2, horizontalFirst);
        }
    }

    public void generateHallwaysHelper() {
        int numRooms = myRooms.size();

        int roomIndex1 = RANDOM.nextInt(numRooms);
        int roomIndex2 = RANDOM.nextInt(numRooms);

        // Find the root indices of the rooms in the disjoint set
        int rootIndex1 = tracker.find(roomIndex1);
        int rootIndex2 = tracker.find(roomIndex2);

        while (roomIndex1 == roomIndex2) {
            // Ensure that roomIndex1 and roomIndex2 are different
            roomIndex2 = RANDOM.nextInt(numRooms);
        }


        // Connect the randomly chosen rooms with a hallway
        generateHallway(myRooms.get(roomIndex1), myRooms.get(roomIndex2));

        tracker.union(roomIndex1, roomIndex2);
    }


    public void generateHallways() {
        while (tracker.count() > 1) {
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

    // Check for mission
    public boolean hasMission(int x, int y) {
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
                if (world[newX][newY] == Tileset.LOCKED_DOOR) {
                    return true;
                }
            }
        }
        return false;
    }

    public ArrayList<Integer> findAvatarCoordinates(TETile[][] tiles) {
        ArrayList<Integer> avatarCoordinates = new ArrayList<>();

        int width = tiles.length;
        int height = tiles[0].length;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y] == Tileset.AVATAR) {
                    avatarCoordinates.add(x);
                    avatarCoordinates.add(y);
                }
            }
        }

        return avatarCoordinates;
    }

    private void renderBoard() {
        ter.drawTiles(world);
        StdDraw.show();
    }

    private void renderBoard(TETile[][] tiles) {
        ter.drawTiles(tiles);
        StdDraw.show();
    }


    public void runGame() {
        // Spawn an avatar
        spawnAvatar();

        while (!isGameOver()) {
            displayHUD();
            checkMission();
            if (hasMission) {
                drawFrame("Drink all the water! Good Luck!");
                StdDraw.pause(5000);
                ter.resetFont();
                startMission();
                drawFrame("Congrats! Now you are hydrated!");
                StdDraw.pause(5000);
                ter.resetFont();
                world[missionWidth][missionHeight] = Tileset.FLOOR;
                score = score + 100;
                hasMission = false;
            }
            // Update the board based on user input
            updateBoard();
            renderBoard();
        }
    }

    public void runGame(TETile[][] tiles) {
        ArrayList<Integer> coords = findAvatarCoordinates(tiles);
        int avatarX = coords.get(0);
        int avatarY = coords.get(1);
        movement = new Movement(WIDTH, HEIGHT, tiles, avatarX, avatarY);
        while (!isGameOver()) {
            displayHUD(tiles);
            checkMission();
            if (hasMission) {
                drawFrame("Drink all the water! Good Luck!");
                StdDraw.pause(5000);
                ter.resetFont();
                startMission();
                drawFrame("Congrats! Now you are hydrated!");
                StdDraw.pause(5000);
                ter.resetFont();
                world[missionWidth][missionHeight] = Tileset.FLOOR;
                score = score + 100;
                hasMission = false;
            }
            // Update the board based on user input
            updateBoard(tiles, avatarX, avatarY);
            renderBoard(tiles);
        }
        ter.renderFrame(tiles);
    }

    // Credits to Chat GPT for this method
    public void drawFrame(String str) {
        int midWidth = WIDTH / 2;
        int midHeight = HEIGHT / 2;
        StdDraw.clear();
        StdDraw.clear(Color.black);
        // Draw the actual text
        Font bigFont = new Font("Monaco", Font.BOLD, 30);
        StdDraw.setFont(bigFont);
        StdDraw.setPenColor(Color.white);
        StdDraw.text(midWidth, midHeight, str);
        StdDraw.show();
    }

    private void startMission() {
        // Create an instance of the Mission class
        Mission mission = new Mission();
        // Draw the mission environment
        mission.draw();
    }


    private void displayHUD() {
        StdDraw.enableDoubleBuffering();
        double prevX = Math.floor(StdDraw.mouseX());
        double prevY = Math.floor(StdDraw.mouseY());
        boolean exitLoop = false;
        while (!exitLoop) {
            double currentX = Math.floor(StdDraw.mouseX());
            double currentY = Math.floor(StdDraw.mouseY());
            if (currentX != prevX || currentY != prevY) {
                prevX = currentX;
                prevY = currentY;
            }
            ter.drawTiles(world);
            StdDraw.setPenColor(Color.pink);
            StdDraw.text(WIDTH  * 1 / 5, HEIGHT - 1, "Right now you are pointing at: " + world[(int)
                    currentX][(int) currentY].description()); // use description from TETile class
            StdDraw.text(WIDTH / 2, HEIGHT - 1, "Score: " + Integer.toString(score));
            StdDraw.show();
            if (StdDraw.hasNextKeyTyped()) {
                exitLoop = true;
            }
        }
    }

    private void displayHUD(TETile[][] tiles) {
        StdDraw.enableDoubleBuffering(); //double buffering to prevent flickering
        double prevX = Math.floor(StdDraw.mouseX());
        double prevY = Math.floor(StdDraw.mouseY());
        boolean exitLoop = false;

        while (!exitLoop) {
            double currentX = Math.floor(StdDraw.mouseX());
            double currentY = Math.floor(StdDraw.mouseY());
            if (currentX != prevX || currentY != prevY) {
                prevX = currentX;
                prevY = currentY;
            }
            ter.drawTiles(tiles);
            StdDraw.setPenColor(Color.pink);
            StdDraw.text(WIDTH * 1 / 5, HEIGHT - 1, "Right now you are pointing at: " + tiles[(int)
                    currentX][(int) currentY].description());
            StdDraw.text(WIDTH / 2, HEIGHT - 1, "Score: " + Integer.toString(score));
            StdDraw.show();
            if (StdDraw.hasNextKeyTyped()) {
                exitLoop = true;
            }
        }
    }
}
