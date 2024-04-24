package core;

import tileengine.TETile;
import tileengine.Tileset;

public class Movement {

    private int WIDTH;
    private int HEIGHT;
    World world;
    Mission mission;
    TETile[][] board;

    public Movement (int WIDTH, int HEIGHT, World world) {
        this.WIDTH = WIDTH;
        this.HEIGHT = HEIGHT;
        this.world = world;
        this.board = world.getWorld();
    }

    public Movement (int WIDTH, int HEIGHT, Mission mission) {
        this.WIDTH = WIDTH;
        this.HEIGHT = HEIGHT;
        this.mission = mission;
        this.board = mission.getMission();
    }



    public void tryMove(int deltaX, int deltaY, World world) {
        if (canMove(deltaX, deltaY, world)) {
            board[world.avatarWidth][world.avatarHeight] = Tileset.FLOOR;
            world.avatarWidth += deltaX;
            world.avatarHeight += deltaY;
            board[world.avatarWidth][world.avatarHeight] = Tileset.AVATAR;
        }
    }

    public void tryMove(int deltaX, int deltaY, Mission mission) {
        if (canMove(deltaX, deltaY, mission)) {
            board[mission.avatarWidth][mission.avatarHeight] = Tileset.FLOOR;
            mission.avatarWidth += deltaX;
            mission.avatarHeight += deltaY;
            board[mission.avatarWidth][mission.avatarHeight] = Tileset.AVATAR;
        }
    }

    public boolean canMove(int deltaX, int deltaY, World world) {
        // Calculate the new position after applying the delta values
        int newAvatarWidth = world.avatarWidth + deltaX;
        int newAvatarHeight = world.avatarHeight + deltaY;

        if (isValid(newAvatarWidth, newAvatarHeight) && board[newAvatarWidth][newAvatarHeight] == Tileset.FLOOR) {
            return true;
        }
        return false;
    }

    public boolean canMove(int deltaX, int deltaY, Mission mission) {
        // Calculate the new position after applying the delta values
        int newAvatarWidth = mission.avatarWidth + deltaX;
        int newAvatarHeight = mission.avatarHeight + deltaY;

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
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}