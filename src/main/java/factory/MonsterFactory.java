package factory;

import java.sql.SQLException;
import java.util.Random;

import model.Gremlin;
import model.Monster;
import model.Ogre;
import model.Skeleton;
import persistence.MonsterRepository;

public class MonsterFactory {

    private static final int OGRE_DB_ID = 1;
    private static final int SKELETON_DB_ID = 2;
    private static final int GREMLIN_DB_ID = 3;

    public Monster createOrdinaryMonster(final Random theRandom) {
        if (theRandom == null) {
            throw new IllegalArgumentException("Random generator cannot be null.");
        }

        final boolean pickGremlin = theRandom.nextBoolean();
        try (MonsterRepository repo = new MonsterRepository()) {
            return repo.getMonster(pickGremlin ? GREMLIN_DB_ID : SKELETON_DB_ID);
        } catch (final SQLException | IllegalArgumentException ex) {
            return pickGremlin ? new Gremlin() : new Skeleton();
        }
    }

    public Monster createPillarGuard() {
        try (MonsterRepository repo = new MonsterRepository()) {
            return repo.getMonster(OGRE_DB_ID);
        } catch (final SQLException | IllegalArgumentException ex) {
            return new Ogre();
        }
    }
}