package model;

import java.util.Random;

public class Priestess extends Hero {
    public Priestess() {
        super(74, 5, 25, 45, "Priestess", 30, 0.7);
    }

    private static final double HEAL_DROP_CHANCE = 0.50;

    public void heal() {
        Random healChance = new Random();
        this.takeDamage(-1 * (healChance.nextInt()));
    }

    @Override
    boolean skill(DungeonCharacter enemy) {
        Random healChance = new Random();
        this.takeDamage(-1 * (healChance.nextInt()));
        return false;
    }

    @Override
    public String applyVictoryPassive() {
        final Random roll = new Random();
        if (roll.nextDouble() < HEAL_DROP_CHANCE) {
            addCollectible(new Potion(Potion.Type.HEALING));
            return "Divine Favor: You gained a Healing Potion after the fight!";
        }
        return "";
    }
}
