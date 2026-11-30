package model;

import java.util.Random;

public class Thief extends Hero {

    private static final double THIEF_RETREAT_CHANCE = 0.80;
    private static final double VISION_DROP_CHANCE = 0.50;

    public Thief() {
        super(75, 6, 20, 40, "Thief", 40, 0.8);
    }

    @Override
    public double getRetreatChance() {
        return THIEF_RETREAT_CHANCE;
    }

    @Override
    boolean skill(DungeonCharacter enemy) {
        if (enemy == null) {
            throw new IllegalArgumentException("Target cannot be null.");
        }
        Random surpriseAttackMod = new Random();
        boolean turn_refresh = false;

        double surpriseChance = surpriseAttackMod.nextDouble(100.0);
        if (surpriseChance >= 60.00) {
            enemy.takeDamage(surpriseAttackMod.nextInt(20, 40));
            turn_refresh = true;
        } else if (surpriseChance >= 20.00) {
            enemy.takeDamage(surpriseAttackMod.nextInt(20, 40));
        }

        return turn_refresh;
    }

    @Override
    public String applyVictoryPassive() {
        final Random roll = new Random();
        if (roll.nextDouble() < VISION_DROP_CHANCE) {
            addCollectible(new Potion(Potion.Type.VISION));
            return "Keen Eye: You scavenged a Vision Potion from the fallen enemy!";
        }
        return "";
    }

}