package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Uses predictable combatants to test battle sequencing.
 */
class BattleLogicTest {

    private static class TestHero extends Hero {

        private final int myDamage;
        private int myAttacks;
        private boolean myBlocks;
        private boolean myExtraTurn;
        private boolean mySkillFails;
        private double myRetreatChance;
        private int mySkills;

        TestHero(final int theHp,
                 final int theSpeed,
                 final int theDamage) {

            super(
                    theHp, theSpeed, 1, 2,
                    "Test Hero", 0, 1);

            myDamage = theDamage;
        }

        @Override
        public void attack(final DungeonCharacter theTarget) {
            myAttacks++;
            theTarget.takeDamage(myDamage);
        }

        @Override
        public boolean blockAttempt() {
            return myBlocks;
        }

        @Override
        boolean skill(final DungeonCharacter theEnemy) {
            mySkills++;

            if (mySkillFails) {
                throw new IllegalArgumentException(
                        "Test skill failure");
            }

            theEnemy.takeDamage(myDamage);
            return myExtraTurn;
        }

        @Override
        public double getRetreatChance() {
            return myRetreatChance;
        }
    }

    private static class TestMonster extends Monster {

        private final int myDamage;
        private final int myHealAmount;
        private int myAttacks;
        private int myHeals;

        TestMonster(final int theHp,
                    final int theSpeed,
                    final int theDamage,
                    final int theHealAmount) {

            super(
                    theHp, theSpeed, 1, 2,
                    "Test Monster", 1,
                    1, 2, 0);

            myDamage = theDamage;
            myHealAmount = theHealAmount;
        }

        @Override
        public void attack(final DungeonCharacter theTarget) {
            myAttacks++;
            theTarget.takeDamage(myDamage);
        }

        @Override
        public void heal() {
            myHeals++;
            super.heal(myHealAmount);
        }
    }

    @Test
    void nullCombatantsAreRejectedAndValidCombatantsAreRetained() {
        final TestHero hero = new TestHero(100, 4, 10);
        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> new BattleLogic(null, enemy));

        assertThrows(
                IllegalArgumentException.class,
                () -> new BattleLogic(hero, null));

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        assertSame(hero, battle.getHero());
        assertSame(enemy, battle.getOpponent());
        assertFalse(battle.isBattleOver());
        assertFalse(battle.didRetreat());
    }

    @Test
    void fasterHeroStartsWithoutEnemyAction() {
        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(
                        new TestHero(100, 4, 10),
                        enemy);

        assertTrue(
                battle.startBattle().contains("Battle started"));

        assertEquals(0, enemy.myAttacks);
    }

    @Test
    void equalSpeedLetsHeroActFirst() {
        final TestMonster enemy =
                new TestMonster(100, 4, 5, 0);

        final BattleLogic battle =
                new BattleLogic(
                        new TestHero(100, 4, 10),
                        enemy);

        battle.startBattle();

        assertEquals(0, enemy.myAttacks);
    }

    @Test
    void fasterEnemyActsAtBattleStart() {
        final TestHero hero = new TestHero(100, 3, 10);
        final TestMonster enemy =
                new TestMonster(100, 4, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertEquals(1, enemy.myAttacks);
        assertEquals(95, hero.getHitPoints());
        assertEquals(0, hero.myAttacks);
    }

    @Test
    void ordinaryAttackDamagesEnemyThenEnemyResponds() {
        final TestHero hero = new TestHero(100, 4, 10);
        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        final String log = battle.performPlayerAttack();

        assertEquals(90, enemy.getHitPoints());
        assertEquals(95, hero.getHitPoints());
        assertEquals(1, hero.myAttacks);
        assertEquals(1, enemy.myAttacks);

        assertTrue(log.contains("10 damage"));
        assertTrue(log.contains("5 damage"));
    }

    @Test
    void missedAttackStillAllowsEnemyResponse() {
        final TestHero hero = new TestHero(100, 4, 0);
        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertTrue(
                battle.performPlayerAttack().contains("missed"));

        assertEquals(100, enemy.getHitPoints());
        assertEquals(95, hero.getHitPoints());
    }

    @Test
    void successfulBlockPreventsEnemyAttackAndDamage() {
        final TestHero hero = new TestHero(100, 4, 10);
        hero.myBlocks = true;

        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertTrue(
                battle.performPlayerAttack().contains("blocked"));

        assertEquals(100, hero.getHitPoints());
        assertEquals(0, enemy.myAttacks);
    }

    @Test
    void twiceAsFastHeroGetsTwoAttacksBeforeNextEnemyAttack() {
        final TestHero hero = new TestHero(100, 4, 10);
        final TestMonster enemy =
                new TestMonster(100, 2, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();
        battle.performPlayerAttack();
        battle.performPlayerAttack();

        assertEquals(2, hero.myAttacks);
        assertEquals(1, enemy.myAttacks);
        assertEquals(80, enemy.getHitPoints());
    }

    @Test
    void lethalPlayerAttackEndsCombatWithoutCounterattackOrHealing() {
        final TestHero hero = new TestHero(100, 4, 100);
        final TestMonster enemy =
                new TestMonster(20, 3, 5, 10);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();
        battle.performPlayerAttack();

        assertTrue(battle.isBattleOver());
        assertEquals(0, enemy.getHitPoints());
        assertEquals(0, enemy.myAttacks);
        assertEquals(0, enemy.myHeals);
    }

    @Test
    void lethalEnemyAttackEndsCombat() {
        final TestHero hero = new TestHero(10, 3, 5);
        final TestMonster enemy =
                new TestMonster(100, 4, 20, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertTrue(battle.isBattleOver());
        assertEquals(0, hero.getHitPoints());
        assertEquals(0, hero.myAttacks);
    }

    @Test
    void completedBattleRejectsAllFurtherPlayerActions() {
        final TestHero hero = new TestHero(100, 4, 100);
        final TestMonster enemy =
                new TestMonster(20, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.performPlayerAttack();

        assertEquals("", battle.performPlayerAttack());
        assertEquals("", battle.performPlayerSkill());
        assertEquals("", battle.performPlayerHeal());
        assertEquals("", battle.performPlayerRetreat());

        assertEquals(1, hero.myAttacks);
        assertEquals(0, hero.mySkills);
        assertEquals(0, enemy.myAttacks);
    }

    @Test
    void skillWithoutExtraTurnAllowsEnemyResponse() {
        final TestHero hero = new TestHero(100, 4, 10);
        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();
        battle.performPlayerSkill();

        assertEquals(1, hero.mySkills);
        assertEquals(90, enemy.getHitPoints());
        assertEquals(1, enemy.myAttacks);
    }

    @Test
    void extraTurnSkillDelaysEnemyUntilFollowingAttack() {
        final TestHero hero = new TestHero(100, 4, 10);
        hero.myExtraTurn = true;

        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertTrue(
                battle.performPlayerSkill()
                        .contains("another turn"));

        assertEquals(0, enemy.myAttacks);

        battle.performPlayerAttack();

        assertEquals(1, enemy.myAttacks);
        assertEquals(80, enemy.getHitPoints());
    }

    @Test
    void skillErrorReportsFailureWithoutAdvancingTurn() {
        final TestHero hero = new TestHero(100, 4, 10);
        hero.mySkillFails = true;

        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertTrue(
                battle.performPlayerSkill()
                        .contains("Test skill failure"));

        assertEquals(0, enemy.myAttacks);
        assertEquals(100, enemy.getHitPoints());
    }

    @Test
    void missingHealingPotionLeavesTurnHealthAndVisionPotionUnchanged() {
        final TestHero hero = new TestHero(100, 4, 10);
        hero.takeDamage(40);

        final Potion vision =
                new Potion(Potion.Type.VISION);

        hero.addCollectible(vision);

        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertTrue(
                battle.performPlayerHeal().contains("don't have"));

        assertEquals(60, hero.getHitPoints());
        assertEquals(1, hero.getInventory().size());
        assertSame(vision, hero.getInventory().get(0));
        assertEquals(0, enemy.myAttacks);

        battle.performPlayerAttack();

        assertEquals(1, enemy.myAttacks);
    }

    @Test
    void healingPotionRestoresHealthAndIsRemovedFromInventory() {
        final TestHero hero = new TestHero(100, 4, 10);
        hero.takeDamage(70);

        final Potion potion =
                new Potion(Potion.Type.HEALING);

        hero.addCollectible(potion);

        final BattleLogic battle =
                new BattleLogic(
                        hero,
                        new TestMonster(100, 3, 5, 0));

        battle.startBattle();

        assertTrue(
                battle.performPlayerHeal().contains("restored"));

        assertTrue(
                hero.getHitPoints() >= 50
                        && hero.getHitPoints() <= 80);

        assertFalse(hero.getInventory().contains(potion));
    }

    @Test
    void successfulRetreatEndsCombatWithoutEnemyResponse() {
        final TestHero hero = new TestHero(100, 4, 10);
        hero.myRetreatChance = 1;

        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertTrue(
                battle.performPlayerRetreat()
                        .contains("successfully retreated"));

        assertTrue(battle.didRetreat());
        assertTrue(battle.isBattleOver());
        assertEquals(0, enemy.myAttacks);
        assertEquals("", battle.performPlayerAttack());
    }

    @Test
    void failedRetreatCostsTurnAndAllowsEnemyAttack() {
        final TestHero hero = new TestHero(100, 4, 10);
        final TestMonster enemy =
                new TestMonster(100, 3, 5, 0);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertTrue(
                battle.performPlayerRetreat()
                        .contains("Retreat failed"));

        assertFalse(battle.didRetreat());
        assertFalse(battle.isBattleOver());
        assertEquals(95, hero.getHitPoints());
        assertEquals(1, enemy.myAttacks);
    }

    @Test
    void survivingMonsterHealsAtRoundBoundaryAndIsCapped() {
        final TestHero hero = new TestHero(100, 4, 5);
        final TestMonster enemy =
                new TestMonster(100, 3, 0, 20);

        final BattleLogic battle =
                new BattleLogic(hero, enemy);

        battle.startBattle();

        assertTrue(
                battle.performPlayerAttack()
                        .contains("passively healed"));

        assertEquals(1, enemy.myHeals);
        assertEquals(100, enemy.getHitPoints());
    }
}
