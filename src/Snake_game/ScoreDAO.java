package Snake_game;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;
import java.util.List;

public class ScoreDAO {
    private static SessionFactory factory;

    static {
        try {
            factory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveScore(String playerName, int score) {
        Session session = factory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            HighScore hs = new HighScore(playerName, score);
            session.save(hs);
            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public static List<HighScore> getTop3Scores() {
        Session session = factory.openSession();
        List<HighScore> topScores = null;
        try {
            Query<HighScore> query = session.createQuery("FROM HighScore ORDER BY score DESC", HighScore.class);
            query.setMaxResults(3);
            topScores = query.list();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            session.close();
        }
        return topScores;
    }
}