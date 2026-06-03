package Snake_game;
import java.io.Serializable;

public class SpecialFood extends Food implements Serializable {
    private static final long serialVersionUID = 1L;
    int bonusPoint = 15;

    public SpecialFood() {
        super();
    }

    public SpecialFood(int dropX, int dropY) {
        super();
        this.setX(dropX);
        this.setY(dropY);
    }

    @Override
    public int getPoint() {
        return bonusPoint;
    }
}