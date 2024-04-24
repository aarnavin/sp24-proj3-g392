package core;

import tileengine.TETile;
import tileengine.Tileset;

public class Movement {

    private int width;
    private int height;
    World theWorld;
    Mission theMission;
    TETile[][] board;
    int avatarX;
    int avatarY;

    public Movement(int width, int height, World myWorld) {
        this.width = width;
        this.height = height;
        theWorld = myWorld;
        this.board = theWorld.getWorld();
    }

    public Movement(int width, int height, Mission myMission) {
        this.width = width;
        this.height = height;
        theMission = myMission;
        this.board = theMission.getMission();
    }

    public Movement(int width, int height, TETile[][] tiles, int avX, int avY) {
        this.width = width;
        this.height = height;
        this.board = tiles;
        avatarX = avX;
        avatarY = avY;
    }



    public void tryMove(int deltaX, int deltaY, World thisWorld) {
        if (canMove(deltaX, deltaY, thisWorld)) {
            board[thisWorld.avatarWidth][thisWorld.avatarHeight] = Tileset.FLOOR;
            thisWorld.avatarWidth += deltaX;
            thisWorld.avatarHeight += deltaY;
            board[thisWorld.avatarWidth][thisWorld.avatarHeight] = Tileset.AVATAR;
        }
    }

    public void tryMove(int deltaX, int deltaY, Mission thisMission) {
        if (canMove(deltaX, deltaY, thisMission)) {
            board[thisMission.avatarWidth][thisMission.avatarHeight] = Tileset.FLOOR;
            thisMission.avatarWidth += deltaX;
            thisMission.avatarHeight += deltaY;
            board[thisMission.avatarWidth][thisMission.avatarHeight] = Tileset.AVATAR;
        }
    }

    public void tryMove(int deltaX, int deltaY, TETile[][] tiles) {
        if (canMove(deltaX, deltaY, tiles)) {
            tiles[avatarX][avatarY] = Tileset.FLOOR;
            avatarX += deltaX;
            avatarY += deltaY;
            tiles[avatarX][avatarY] = Tileset.AVATAR;
        }
    }

    public boolean canMove(int deltaX, int deltaY, World thisWorld) {
        // Calculate the new position after applying the delta values
        int newAvatarWidth = thisWorld.avatarWidth + deltaX;
        int newAvatarHeight = thisWorld.avatarHeight + deltaY;

        if (isValid(newAvatarWidth, newAvatarHeight) && board[newAvatarWidth][newAvatarHeight] == Tileset.FLOOR) {
            return true;
        }
        return false;
    }

    public boolean canMove(int deltaX, int deltaY, TETile[][] tiles) {
        // Calculate the new position after applying the delta values
        int newAvatarWidth = avatarX + deltaX;
        int newAvatarHeight = avatarY + deltaY;

        if (isValid(newAvatarWidth, newAvatarHeight) && tiles[newAvatarWidth][newAvatarHeight] == Tileset.FLOOR) {
            return true;
        }
        return false;
    }

    public boolean canMove(int deltaX, int deltaY, Mission thisMission) {
        // Calculate the new position after applying the delta values
        int newAvatarWidth = thisMission.avatarWidth + deltaX;
        int newAvatarHeight = thisMission.avatarHeight + deltaY;

        if (isValid(newAvatarWidth, newAvatarHeight)) {
            if (board[newAvatarWidth][newAvatarHeight] == Tileset.FLOOR) {
                return true;
            } else if (board[newAvatarWidth][newAvatarHeight] == Tileset.WATER) {
                Mission.waterLeft--;
                return true;
            }
        }
        return false;
    }

    public boolean isValid(int x, int y) {
        // Implementation to check if the given position (x, y) is within the bounds of the world
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
