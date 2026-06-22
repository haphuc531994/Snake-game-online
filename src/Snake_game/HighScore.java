package Snake_game;
import javax.persistence.*;

@Entity
@Table(name = "HighScore")
public class HighScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "playerName")
    private String playerName;

    @Column(name = "score")
    private int score;

    public HighScore() {}

    public HighScore(String playerName, int score) {
        this.playerName = playerName;
        this.score = score;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlayerName() {
        return playerName;
    }
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}