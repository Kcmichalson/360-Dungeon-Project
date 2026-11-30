package model;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Handles turn-based combat between a Hero and a Monster.
 *
 * @author Vannak Traluch
 * @author Kevin Michalson
 * @version 11/29/2026
 */
public class BattleLogic {

    private static final String CMD_ATTACK = "ATTACK";
    private static final String CMD_ITEM = "ITEM";
    private static final String CMD_SKILL = "SKILL";

    private final DungeonCharacter[] myTurnOrder;
    private final Hero myHero;
    private final Monster myOpponent;
    private int myTurnIndex;
    private boolean myRetreated;

    public BattleLogic(final Hero thePlayer, final Monster theEnemy) {
        if (thePlayer == null || theEnemy == null) {
            throw new IllegalArgumentException("Characters cannot be null.");
        }

        myHero = thePlayer;
        myOpponent = theEnemy;
        myTurnIndex = 0;
        myRetreated = false;

        if (thePlayer.getAttackSpeed() >= theEnemy.getAttackSpeed()) {
            if (theEnemy.getAttackSpeed() > 0
                    && thePlayer.getAttackSpeed() >= theEnemy.getAttackSpeed() * 2) {
                myTurnOrder = new DungeonCharacter[]{thePlayer, theEnemy, thePlayer};
            } else {
                myTurnOrder = new DungeonCharacter[]{thePlayer, theEnemy};
            }
        } else if (thePlayer.getAttackSpeed() > 0
                && theEnemy.getAttackSpeed() >= thePlayer.getAttackSpeed() * 2) {
            myTurnOrder = new DungeonCharacter[]{theEnemy, thePlayer, theEnemy};
        } else {
            myTurnOrder = new DungeonCharacter[]{theEnemy, thePlayer};
        }
    }

    public Hero getHero() {
        return myHero;
    }

    public Monster getOpponent() {
        return myOpponent;
    }

    public boolean didRetreat() {
        return myRetreated;
    }

    public boolean isBattleOver() {
        return myRetreated
                || myHero.getHitPoints() <= 0
                || myOpponent.getHitPoints() <= 0;
    }

    /**
     * Starts a non-blocking GUI battle and executes any leading enemy turns.
     *
     * @return combat log text for the start of battle
     */
    public String startBattle() {
        return "Battle started against a "
                + myOpponent.getName()
                + " (HP: "
                + myOpponent.getHitPoints()
                + ")!\n"
                + advanceEnemyTurns();
    }

    /**
     * Executes a standard player attack and resolves subsequent enemy turns.
     *
     * @return combat log text
     */
    public String performPlayerAttack() {
        if (isBattleOver()) {
            return "";
        }

        final StringBuilder log = new StringBuilder();
        final int startEnemyHp = myOpponent.getHitPoints();
        myHero.attack(myOpponent);
        final int damageDealt = startEnemyHp - myOpponent.getHitPoints();

        if (damageDealt > 0) {
            log.append("You strike the ")
                    .append(myOpponent.getName())
                    .append(" for ")
                    .append(damageDealt)
                    .append(" damage!\n");
        } else {
            log.append("Your attack missed!\n");
        }

        advanceTurnIndex(log);
        log.append(advanceEnemyTurns());
        return log.toString();
    }

    /**
     * Executes the hero's polymorphic special skill and resolves enemy turns
     * unless the hero earns an extra turn.
     *
     * @return combat log text
     */
    public String performPlayerSkill() {
        if (isBattleOver()) {
            return "";
        }

        final StringBuilder log = new StringBuilder();
        final int startHeroHp = myHero.getHitPoints();
        final int startEnemyHp = myOpponent.getHitPoints();

        boolean extraTurn;
        try {
            extraTurn = myHero.skill(myOpponent);
        } catch (final IllegalArgumentException exception) {
            log.append("Special skill encountered an error: ")
                    .append(exception.getMessage())
                    .append("\n");
            return log.toString();
        }

        final int damageDealt = startEnemyHp - myOpponent.getHitPoints();
        final int healedAmount = myHero.getHitPoints() - startHeroHp;

        if (damageDealt > 0) {
            log.append("Special skill hits the ")
                    .append(myOpponent.getName())
                    .append(" for ")
                    .append(damageDealt)
                    .append(" damage!\n");
        }
        if (healedAmount > 0) {
            log.append("Special skill restores ")
                    .append(healedAmount)
                    .append(" HP!\n");
        }
        if (damageDealt == 0 && healedAmount == 0) {
            log.append("Your special skill failed to land!\n");
        }

        if (extraTurn && !isBattleOver()) {
            log.append("Surprise Attack succeeded! You get another turn!\n");
        } else {
            advanceTurnIndex(log);
            log.append(advanceEnemyTurns());
        }

        return log.toString();
    }

    /**
     * Uses a healing potion during combat. Does not consume a turn if none exist.
     *
     * @return combat log text
     */
    public String performPlayerHeal() {
        if (isBattleOver()) {
            return "";
        }

        final List<Collectible> inventory = myHero.getInventory();
        Potion healingPotion = null;
        for (final Collectible item : inventory) {
            if (item instanceof HealingPotion
                    || (item instanceof Potion potion
                    && potion.getType() == Potion.Type.HEALING)) {
                healingPotion = (Potion) item;
                break;
            }
        }

        if (healingPotion == null) {
            return "You don't have any Healing Potions! Choose another action.\n";
        }

        final StringBuilder log = new StringBuilder();
        final int startHp = myHero.getHitPoints();
        myHero.usePotion(healingPotion);
        final int healed = myHero.getHitPoints() - startHp;

        log.append("You drank a ")
                .append(healingPotion.getName())
                .append(" and restored ")
                .append(healed)
                .append(" HP! (Current HP: ")
                .append(myHero.getHitPoints())
                .append(")\n");
        return log.toString();
    }

    /**
     * Attempts to flee combat using the hero's class-based retreat chance.
     * On failure, the hero loses their turn and the monster acts.
     *
     * @return combat log text
     */
    public String performPlayerRetreat() {
        if (isBattleOver()) {
            return "";
        }

        final StringBuilder log = new StringBuilder();
        final Random roll = new Random();
        if (roll.nextDouble() < myHero.getRetreatChance()) {
            myRetreated = true;
            log.append("You successfully retreated from the ")
                    .append(myOpponent.getName())
                    .append("!\n");
            return log.toString();
        }

        log.append("Retreat failed! The ")
                .append(myOpponent.getName())
                .append(" blocks your escape!\n");
        advanceTurnIndex(log);
        log.append(advanceEnemyTurns());
        return log.toString();
    }

    private String advanceEnemyTurns() {
        final StringBuilder log = new StringBuilder();
        while (!isBattleOver() && !myTurnOrder[myTurnIndex].isPlayer()) {
            log.append(executeEnemyAction());
            advanceTurnIndex(log);
        }
        return log.toString();
    }

    private String executeEnemyAction() {
        if (!myHero.blockAttempt()) {
            final int startHeroHp = myHero.getHitPoints();
            myOpponent.attack(myHero);
            final int damageTaken = startHeroHp - myHero.getHitPoints();

            if (damageTaken > 0) {
                return "The " + myOpponent.getName() + " hits you for "
                        + damageTaken + " damage!\n";
            }
            return "The " + myOpponent.getName() + "'s attack missed you!\n";
        }
        return "You successfully blocked the "
                + myOpponent.getName() + "'s attack!\n";
    }

    private void attemptMonsterPassiveHeal(final StringBuilder theLog) {
        final int startHp = myOpponent.getHitPoints();
        if (startHp < myOpponent.getMaxHitPoints()) {
            myOpponent.heal();
            myOpponent.clampToMaxHitPoints();
            if (myOpponent.getHitPoints() > startHp) {
                theLog.append("The ")
                        .append(myOpponent.getName())
                        .append(" passively healed for ")
                        .append(myOpponent.getHitPoints() - startHp)
                        .append(" HP!\n");
            }
        }
    }

    private void advanceTurnIndex(final StringBuilder theLog) {
        myTurnIndex++;
        if (myTurnIndex >= myTurnOrder.length) {
            myTurnIndex = 0;
            if (!isBattleOver()) {
                attemptMonsterPassiveHeal(theLog);
            }
        }
    }

    /**
     * Console fallback combat loop.
     */
    public void battleLoop() {
        final Scanner input = new Scanner(System.in);
        System.out.println("Battle Started against a " + myOpponent.getName() + "!");

        while (!isBattleOver()) {
            for (final DungeonCharacter character : myTurnOrder) {
                if (isBattleOver()) {
                    break;
                }

                if (character.isPlayer()) {
                    actionSelector(input, myHero, myOpponent);
                } else {
                    System.out.println("\n--- Enemy Turn ---");
                    System.out.print(executeEnemyAction());
                }
            }

            if (isBattleOver()) {
                break;
            }

            final StringBuilder healLog = new StringBuilder();
            attemptMonsterPassiveHeal(healLog);
            if (!healLog.isEmpty()) {
                System.out.print(healLog);
            }
        }
    }

    private void actionSelector(final Scanner theInput,
                                final Hero thePlayer,
                                final Monster theMonster) {
        if (theInput == null || thePlayer == null || theMonster == null) {
            throw new IllegalArgumentException("Parameters cannot be null.");
        }

        boolean validTurn = false;
        while (!validTurn) {
            System.out.println("\n--- Your Turn ---");
            System.out.println("Your HP: " + thePlayer.getHitPoints()
                    + " | " + theMonster.getName() + " HP: "
                    + theMonster.getHitPoints());
            System.out.println("Options: ATTACK, ITEM, SKILL");
            System.out.print("> ");

            final String command = theInput.nextLine().trim().toUpperCase();
            switch (command) {
                case CMD_ATTACK -> {
                    final int startEnemyHp = theMonster.getHitPoints();
                    thePlayer.attack(theMonster);
                    final int damageDealt = startEnemyHp - theMonster.getHitPoints();

                    if (damageDealt > 0) {
                        System.out.println("You strike the " + theMonster.getName()
                                + " for " + damageDealt + " damage!");
                    } else {
                        System.out.println("Your attack missed!");
                    }
                    validTurn = true;
                }
                case CMD_ITEM -> {
                    final String result = performPlayerHeal();
                    System.out.print(result);
                    if (!result.startsWith("You don't have")) {
                        validTurn = true;
                    }
                }
                case CMD_SKILL -> {
                    final boolean extraTurn = thePlayer.skill(theMonster);
                    if (!extraTurn || theMonster.getHitPoints() == 0) {
                        validTurn = true;
                    } else {
                        System.out.println("Surprise attack succeeded! You get another turn!");
                    }
                }
                default -> System.out.println("Invalid command. Please type ATTACK, ITEM, or SKILL.");
            }
        }
    }
}