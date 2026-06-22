package Snake_game;
import java.awt.Point;
import java.io.Serializable;
import java.util.ArrayList;

public class Food implements Serializable {
    private static final long serialVersionUID = 1L;
    int point = 7;
    int x = (int)(Math.random()*20);
    int y = (int)(Math.random()*20);

    public int getX() {
        return x;
    }
    public void setX(int x) {
        this.x = x;
    }
    public int getY() {
        return y;
    }
    public void setY(int y) {
        this.y = y;
    }
    public int getPoint() {
        return point;
    }

    public void update(ArrayList<Point> bodyPart) {
        boolean valid = false;
        while(!valid) {
            x = (int)(Math.random()*20);
            y = (int)(Math.random()*20);
            valid = true;
            for(Point part: bodyPart) {
                if(part.x == x*30 && part.y == y*30) {
                    valid = false;
                    break;
                }
            }
        }
    }
}