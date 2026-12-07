package persistence;

import model.Gremlin;
import model.Monster;
import model.Ogre;
import model.Skeleton;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class MonsterRepository {

    private Connection connection;

    public MonsterRepository() throws SQLException {
        connection = DriverManager.getConnection(
                "jdbc:sqlite:monsters.db"
        );

        String sql = """
            CREATE TABLE IF NOT EXISTS Monsters (
                id INTEGER PRIMARY KEY,
                monsterType TEXT NOT NULL,
                myCharacterName TEXT NOT NULL,
                myHitPoints INTEGER,
                myMaxHitPoints INTEGER,
                myAttackSpeed INTEGER,
                myAttackMin INTEGER,
                myAttackMax INTEGER,
                myChanceToHit REAL
            );
            """;

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void addMonster(
            String monsterType,
            String name,
            int maxHP,
            int attackSpeed,
            int attackMin,
            int attackMax,
            double chanceToHit) {

        String sql = """
            INSERT INTO Monsters (
                monsterType,
                myCharacterName,
                myHitPoints,
                myMaxHitPoints,
                myAttackSpeed,
                myAttackMin,
                myAttackMax,
                myChanceToHit
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, monsterType);
            statement.setString(2, name);
            statement.setInt(3, maxHP);
            statement.setInt(4, maxHP);
            statement.setInt(5, attackSpeed);
            statement.setInt(6, attackMin);
            statement.setInt(7, attackMax);
            statement.setDouble(8, chanceToHit);

            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Monster getMonster(int id) {

        String sql = "SELECT * FROM Monsters WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String monsterType =
                            result.getString("monsterType");
                    String name =
                            result.getString("myCharacterName");
                    int maxHP =
                            result.getInt("myMaxHitPoints");
                    int speed =
                            result.getInt("myAttackSpeed");
                    int minAttack =
                            result.getInt("myAttackMin");
                    int maxAttack =
                            result.getInt("myAttackMax");
                    double chanceToHit =
                            result.getDouble("myChanceToHit");

                    switch (monsterType) {
                        case "Skeleton":
                            return new Skeleton();

                        case "Ogre":
                            return new Ogre();

                        case "Gremlin":
                            return new Gremlin();

                        default:
                            throw new IllegalArgumentException(
                                    "Unknown monster type: " + monsterType);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void close() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }
}