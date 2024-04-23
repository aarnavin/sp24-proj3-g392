package core;

import edu.princeton.cs.algs4.StdDraw;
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
