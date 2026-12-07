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

public class MonsterRepository implements AutoCloseable {

    private final Connection connection;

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
                    myAttackSpeed INTEGER,
                    myAttackMin INTEGER,
                    myAttackMax INTEGER,
                    myChanceToHit REAL,
                    myHealMin INTEGER,
                    myHealMax INTEGER,
                    myHealChance REAL
                );
                """;

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }

        addDefaultMonstersIfEmpty();
    }

    // Inserts the default monsters only if the table is empty.
    private void addDefaultMonstersIfEmpty() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Monsters";

        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            if (result.next() && result.getInt(1) == 0) {
                addMonster("Ogre", "Ogre", 200, 2,
                        30, 60, 0.60, 30, 60, 0.1);

                addMonster("Skeleton", "Skeleton", 100, 3,
                        10, 30, 0.50, 5, 10, 0.05);

                addMonster("Gremlin", "Gremlin", 80, 4,
                        5, 20, 0.40, 10, 20, 0.2);
            }
        }
    }

    public void addMonster(
            String monsterType,
            String name,
            int maxHP,
            int attackSpeed,
            int attackMin,
            int attackMax,
            double chanceToHit,
            int healMin,
            int healMax,
            double healChance) throws SQLException {

        String sql = """
                INSERT INTO Monsters (
                    monsterType,
                    myCharacterName,
                    myHitPoints,
                    myAttackSpeed,
                    myAttackMin,
                    myAttackMax,
                    myChanceToHit,
                    myHealMin,
                    myHealMax,
                    myHealChance
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, monsterType);
            statement.setString(2, name);
            statement.setInt(3, maxHP);
            statement.setInt(4, attackSpeed);
            statement.setInt(5, attackMin);
            statement.setInt(6, attackMax);
            statement.setDouble(7, chanceToHit);
            statement.setInt(8, healMin);
            statement.setInt(9, healMax);
            statement.setDouble(10, healChance);

            statement.executeUpdate();
        }
    }

    public Monster getMonster(int id) throws SQLException {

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

                    int hp =
                            result.getInt("myHitPoints");

                    int speed =
                            result.getInt("myAttackSpeed");

                    int minAttack =
                            result.getInt("myAttackMin");

                    int maxAttack =
                            result.getInt("myAttackMax");

                    double chanceToHit =
                            result.getDouble("myChanceToHit");

                    int healMin =
                            result.getInt("myHealMin");

                    int healMax =
                            result.getInt("myHealMax");

                    double healChance =
                            result.getDouble("myHealChance");

                    switch (monsterType) {
                        case "Ogre":
                            return new Ogre(hp, speed, minAttack,
                                    maxAttack, name, chanceToHit,
                                    healMin, healMax, healChance);

                        case "Skeleton":
                            return new Skeleton(hp, speed, minAttack,
                                    maxAttack, name, chanceToHit,
                                    healMin, healMax, healChance);

                        case "Gremlin":
                            return new Gremlin(hp, speed, minAttack,
                                    maxAttack, name, chanceToHit,
                                    healMin, healMax, healChance);

                        default:
                            throw new IllegalArgumentException(
                                    "Unknown monster type: " + monsterType);
                    }
                }
            }
        }

        throw new IllegalArgumentException(
                "No monster found with ID: " + id);
    }

    @Override
    public void close() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }
}