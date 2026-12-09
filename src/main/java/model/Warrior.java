package model;

import java.util.Random;

public class Warrior extends Hero {

    private static final double WARRIOR_RETREAT_CHANCE = 0.60;
    private static final int VICTORY_HEAL = 20;

    public Warrior() {
        super(125, 4, 35, 60, "Warrior", 20, 0.8);
    }

    @Override
    public double getRetreatChance() {
        return WARRIOR_RETREAT_CHANCE;
    }

    @Override
    boolean skill(DungeonCharacter enemy) {
        Random crushingBlowMod = new Random();

        if (crushingBlowMod.nextInt(100) < 40) {
            enemy.takeDamage(crushingBlowMod.nextInt(75, 175));
        }

        return false;
    }

    @Override
    public String applyVictoryPassive() {
        final int beforeHp = getHitPoints();
        heal(VICTORY_HEAL);
        clampToMaxHitPoints();
        final int restored = getHitPoints() - beforeHp;
        if (restored > 0) {
            return "Second Wind: You recover " + restored + " HP after the fight.";
        }
        return "";
    }
}