package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroCharacterTest {

    private static class TestHero extends Hero {

        TestHero(final int theBlock) {
            super(100, 4, 10, 11, "Test Hero", theBlock, 1);
        }

        @Override
        boolean skill(final DungeonCharacter theEnemy) {
            return false;
        }
    }

    @Test
    void warriorAndThiefHaveTheirStartingStats() {
        final Hero warrior = new Warrior();
        final Hero thief = new Thief();

        assertAll(
                () -> assertEquals(125, warrior.getHitPoints()),
                () -> assertEquals(4, warrior.getAttackSpeed()),
                () -> assertEquals(60, warrior.getAttackMax()),
                () -> assertEquals(75, thief.getHitPoints()),
                () -> assertEquals(6, thief.getAttackSpeed()),
                () -> assertEquals(40, thief.getAttackMax()),
                () -> assertTrue(warrior.isPlayer()),
                () -> assertTrue(thief.isPlayer()),
                () -> assertTrue(new Priestess().isPlayer())
        );
    }

    @Test
    void heroNamesAreTrimmedAndInvalidNamesAreRejected() {
        final Hero hero = new Warrior();

        assertEquals("Warrior", hero.getName());

        hero.setName("  Luke  ");
        assertEquals("Luke", hero.getName());

        assertThrows(
                IllegalArgumentException.class,
                () -> hero.setName(null));

        assertThrows(
                IllegalArgumentException.class,
                () -> hero.setName("  "));

        assertEquals("Luke", hero.getName());
    }

    @Test
    void inventoryAndPillarCountAreIndependentBetweenHeroes() {
        final Hero first = new Warrior();
        final Hero second = new Warrior();

        first.addCollectible(new Potion(Potion.Type.VISION));
        first.addCollectible(
                new Pillar(Pillar.Type.ABSTRACTION));

        assertEquals(2, first.getInventory().size());
        assertEquals(1, first.getPillarsFound());

        assertTrue(second.getInventory().isEmpty());
        assertEquals(0, second.getPillarsFound());

        assertThrows(
                IllegalArgumentException.class,
                () -> first.addCollectible(null));

        assertEquals(2, first.getInventory().size());
    }

    @Test
    void allFourDistinctPillarsAreCounted() {
        final Hero hero = new Warrior();

        for (final Pillar.Type type : Pillar.Type.values()) {
            hero.addCollectible(new Pillar(type));
        }

        assertEquals(4, hero.getPillarsFound());
        assertEquals(4, hero.getInventory().size());
    }

    @Test
    void ownedHealingPotionRestoresHealthAndIsConsumedExactlyOnce() {
        final Hero hero = new Warrior();
        final Potion potion =
                new Potion(Potion.Type.HEALING);

        hero.takeDamage(80);
        hero.addCollectible(potion);

        final int before = hero.getHitPoints();

        assertTrue(hero.usePotion(potion));

        final int healed = hero.getHitPoints() - before;

        assertTrue(healed >= 20 && healed <= 50);
        assertFalse(hero.getInventory().contains(potion));

        final int after = hero.getHitPoints();

        assertFalse(hero.usePotion(potion));
        assertEquals(after, hero.getHitPoints());
    }

    @Test
    void healingPotionSubclassUsesItsOwnHealingRange() {
        final Hero hero = new Warrior();
        final HealingPotion potion = new HealingPotion();

        hero.takeDamage(80);
        hero.addCollectible(potion);

        final int before = hero.getHitPoints();

        assertTrue(hero.usePotion(potion));

        final int healed = hero.getHitPoints() - before;

        assertTrue(healed >= 10 && healed <= 15);
        assertTrue(hero.getInventory().isEmpty());
    }

    @Test
    void unownedAndNullPotionsDoNotChangeInventoryOrHealth() {
        final Hero hero = new Warrior();

        hero.takeDamage(30);

        assertFalse(hero.usePotion(new Potion()));

        assertThrows(
                IllegalArgumentException.class,
                () -> hero.usePotion(null));

        assertEquals(95, hero.getHitPoints());
        assertTrue(hero.getInventory().isEmpty());
    }

    @Test
    void visionPotionIsConsumedWithoutHealing() {
        final Hero hero = new Warrior();
        final Potion vision =
                new Potion(Potion.Type.VISION);

        hero.addCollectible(vision);
        hero.takeDamage(30);

        assertTrue(hero.usePotion(vision));
        assertEquals(95, hero.getHitPoints());
        assertTrue(hero.getInventory().isEmpty());
    }

    @Test
    void blockProbabilityEndpointsAreDeterministic() {
        assertFalse(new TestHero(0).blockAttempt());
        assertTrue(new TestHero(100).blockAttempt());

        assertThrows(
                IllegalArgumentException.class,
                () -> new TestHero(-1));

        assertThrows(
                IllegalArgumentException.class,
                () -> new TestHero(101));
    }

    @Test
    void retreatChancesAreClassSpecific() {
        assertEquals(
                0.6, new Warrior().getRetreatChance(), 0.0001);

        assertEquals(
                0.7, new Priestess().getRetreatChance(), 0.0001);

        assertEquals(
                0.8, new Thief().getRetreatChance(), 0.0001);
    }

    @Test
    void warriorVictoryPassiveHealsTwentyAndCapsAtMaximum() {
        final Warrior warrior = new Warrior();

        warrior.takeDamage(50);

        assertFalse(warrior.applyVictoryPassive().isEmpty());
        assertEquals(95, warrior.getHitPoints());

        warrior.applyVictoryPassive();
        assertEquals(115, warrior.getHitPoints());

        warrior.applyVictoryPassive();
        assertEquals(125, warrior.getHitPoints());

        assertEquals("", warrior.applyVictoryPassive());
    }

    @Test
    void warriorSkillOnlyDamagesTargetWithinAllowedOutcomeRange() {
        final Warrior warrior = new Warrior();
        final Ogre enemy = new Ogre();

        final int before = enemy.getHitPoints();

        assertFalse(warrior.skill(enemy));

        final int damage = before - enemy.getHitPoints();

        assertTrue(
                damage == 0 || damage >= 75 && damage <= 175);

        assertEquals(125, warrior.getHitPoints());
    }

    @Test
    void thiefRejectsNullSkillTarget() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Thief().skill(null));
    }
}
