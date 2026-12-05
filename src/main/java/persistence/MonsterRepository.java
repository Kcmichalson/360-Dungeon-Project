package persistence;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MonsterRepository {

    private Connection connection;

    public void MonsterDatabase() {
        try {
            connection = DriverManager.getConnection(
                    "jdbc:sqlite:monsters.db"
            );

            System.out.println("Database connected!");
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sql = """
        
            CREATE TABLE IF NOT EXISTS Monsters (
            myHitPoints INTEGER,
            myMaxHitPoints INTEGER,
            myAttackSpeed INTEGER,
            myAttackMin INTEGER,
            myAttackMax INTEGER,
            id INTEGER PRIMARY KEY,
            myCharacterName TEXT NOT NULL,
            myChanceToHit DOUBLE,
            myIsPlayer BOOLEAN,
        );
        """;

        try {
            connection.createStatement().execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }
}
