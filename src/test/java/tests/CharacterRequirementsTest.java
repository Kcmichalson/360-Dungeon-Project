package model;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression tests for requirements the current code violates.
 */
@Tag("known-defect")
class CharacterRequirementsTest {

    @Test
    void priestessStartsWithSeventyFiveHitPoints() {
        assertEquals(
                75,
                new Priestess().getHitPoints(),
                "SRS REQ-11 specifies 75 starting HP");
    }

    @Test
    void fixedDamageRangeAllowsAttackWithoutRandomRangeException() {
        final DungeonCharacter attacker =
                new DungeonCharacter(
                        100, 4, 10, 10, "Fixed", 1) {
                };

        final DungeonCharacter target =
                new DungeonCharacter(100) {
                };

        assertDoesNotThrow(() -> attacker.attack(target));

        assertEquals(90, target.getHitPoints());
    }

    @Test
    void minimumDamageCannotExceedMaximumDamage() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DungeonCharacter(
                        100, 4, 20, 10, "Invalid", 1) {
                });
    }

    @Test
    void defeatedMonsterCannotHealBackToLife() {
        final Monster enemy =
                new Monster(
                        100, 2, 10, 11,
                        "Test", 1,
                        5, 6, 1) {
                };

        enemy.takeDamage(100);
        enemy.heal();

        assertEquals(
                0,
                enemy.getHitPoints(),
                "SRS REQ-25 says a monster reduced "
                        + "to zero HP shall not heal");
    }
}
