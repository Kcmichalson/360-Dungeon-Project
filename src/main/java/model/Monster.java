package model;

import java.util.Random;

public abstract class Monster extends DungeonCharacter {

    private final int myHealMin;
    private final int myHealMax;
    private final double myHealChance;

    public Monster(final int theHitPoints, final int theSpeed,
                   final int theAttackMinimum, final int theAttackMaximum,
                   final String theName, final double theHitChance,
                   final int theHealMinimum, final int theHealMaximum,
                   final double theHealChancePara) {
        super(theHitPoints, theSpeed, theAttackMinimum,
                theAttackMaximum, theName, theHitChance);
        myHealMin = theHealMinimum;
        myHealMax = theHealMaximum;
        myHealChance = theHealChancePara;
        setPlayer(false);
    }

    public void heal() {
        if (getHitPoints() <= 0 || myHealMax <= 0) {
            return;
        }
        final Random healMod = new Random();
        if (healMod.nextDouble(1.0) < myHealChance) {
            final int amount = (myHealMax > myHealMin)
                    ? healMod.nextInt(myHealMin, myHealMax)
                    : Math.max(0, myHealMin);
            heal(amount);
        }
    }
}