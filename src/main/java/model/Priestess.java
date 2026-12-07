package model;

import java.util.Random;

public class Priestess extends Hero {

    private static final int STARTING_HP = 75;
    private static final int SPEED = 5;
    private static final int MIN_DAMAGE = 25;
    private static final int MAX_DAMAGE = 45;
    private static final int BLOCK_CHANCE = 30;
    private static final double HIT_CHANCE = 0.70;
    private static final double HEAL_DROP_CHANCE = 0.50;
    private static final int MIN_SKILL_HEAL = 15;
    private static final int SKILL_HEAL_RANGE = 16;

    public Priestess() {
        super(STARTING_HP, SPEED, MIN_DAMAGE, MAX_DAMAGE,
                "Priestess", BLOCK_CHANCE, HIT_CHANCE);
    }

    public void heal() {
        final Random healChance = new Random();
        this.heal(MIN_SKILL_HEAL + healChance.nextInt(SKILL_HEAL_RANGE));
    }

    @Override
    boolean skill(final DungeonCharacter enemy) {
        final Random healChance = new Random();
        this.heal(MIN_SKILL_HEAL + healChance.nextInt(SKILL_HEAL_RANGE));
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