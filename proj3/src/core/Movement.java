package core;

import tileengine.TETile;
import tileengine.Tileset;

public class Movement {

    private int WIDTH;
    private int HEIGHT;
    World world;
    TETile[][] board;

    public Movement (int WIDTH, int HEIGHT, World world) {
        this.WIDTH = WIDTH;
        this.HEIGHT = HEIGHT;
        this.world = world;
        this.board = world.getWorld();
    }



    public void tryMove(int deltaX, int deltaY) {
        if (canMove(deltaX, deltaY)) {
            board[world.avatarWidth][world.avatarHeight] = Tileset.FLOOR;
            world.avatarWidth += deltaX;
            world.avatarHeight += deltaY;
            board[world.avatarWidth][world.avatarHeight] = Tileset.AVATAR;
        }
    }

    public boolean canMove(int deltaX, int deltaY) {
        // Calculate the new position after applying the delta values
        int newAvatarWidth = world.avatarWidth + deltaX;
        int newAvatarHeight = world.avatarHeight + deltaY;

        if (isValid(newAvatarWidth, newAvatarHeight) && board[newAvatarWidth][newAvatarHeight] == Tileset.FLOOR) {
            return true;
        }
        return false;
    }

    public boolean isValid(int x, int y) {
        // Implementation to check if the given position (x, y) is within the bounds of the world
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}
