package core;
import java.io.Serializable;

public class Player implements Serializable {
    private int xPos;
    private int yPos;

    public Player(int xP, int yP) {
        this.xPos = xP;
        this.yPos = yP;
    }

    public int xPos() {
        return this.xPos;
    }

    public int yPos() {
        return this.yPos;
    }

    public static Player smallerX(Player p1, Player p2) {
        if (p1.xPos < p2.xPos) {
            return p1;
        } else {
            return p2;
        }
    }

    public static Player largerX(Player p1, Player p2) {
        if (p1.xPos < p2.xPos) {
            return p2;
        } else {
            return p1;
        }
    }

    public static Player smallerY(Player p1, Player p2) {
        if (p1.yPos < p2.yPos) {
            return p1;
        } else {
            return p2;
        }
    }

    public static Player largerY(Player p1, Player p2) {
        if (p1.yPos < p2.yPos) {
            return p2;
        } else {
            return p1;
        }
    }
}
