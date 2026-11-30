package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MonsterCharacterTest {

    private static class TestMonster extends Monster {

        TestMonster(final double theHealChance) {
            super(
                    100, 2, 10, 11,
                    "Test Monster", 1,
                    5, 6, theHealChance);
        }
    }

    @Test
    void monsterTypesHaveExpectedHealthSpeedAndMaximumDamage() {
        final Monster[] monsters = {
            new Ogre(),
            new Gremlin(),
            new Skeleton()
        };

        final int[] health = {200, 70, 100};
        final int[] speed = {2, 5, 3};
        final int[] damage = {60, 30, 50};

        final String[] names = {
            "Ogre", "Gremlin", "Skeleton"
        };

        for (int index = 0; index < monsters.length; index++) {
            assertEquals(
                    health[index],
                    monsters[index].getHitPoints());

            assertEquals(
                    health[index],
                    monsters[index].getMaxHitPoints());

            assertEquals(
                    speed[index],
                    monsters[index].getAttackSpeed());

            assertEquals(
                    damage[index],
                    monsters[index].getAttackMax());

            assertEquals(
                    names[index],
                    monsters[index].getName());

            assertFalse(monsters[index].isPlayer());
        }
    }

    @Test
    void guaranteedPassiveHealRestoresKnownAmount() {
        final Monster monster = new TestMonster(1);

        monster.takeDamage(20);
        monster.heal();

        assertEquals(85, monster.getHitPoints());
    }

    @Test
    void zeroHealChanceLeavesDamagedMonsterUnchanged() {
        final Monster monster = new TestMonster(0);

        monster.takeDamage(20);
        monster.heal();

        assertEquals(80, monster.getHitPoints());
    }

    @Test
    void explicitClampPreventsPassiveHealingAboveMaximum() {
        final Monster monster = new TestMonster(1);

        monster.takeDamage(1);
        monster.heal();
        monster.clampToMaxHitPoints();

        assertEquals(100, monster.getHitPoints());
    }
}
