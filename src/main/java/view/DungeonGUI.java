package view;

import controller.DungeonController;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;

import model.BattleLogic;
import model.Collectible;
import model.Dungeon;
import model.HealingPotion;
import model.Hero;
import model.Monster;
import model.Pillar;
import model.Potion;
import model.Priestess;
import model.Room;
import model.Thief;
import model.Warrior;

/**
 * Java Swing graphical interface for Dungeon Adventure.
 *
 * @author Kevin Michalson
 * @version 11/29/2026
 */
public final class DungeonGUI extends JFrame {

    private static final int WINDOW_WIDTH = 960;
    private static final int WINDOW_HEIGHT = 680;
    private static final int PIT_DAMAGE = 10;
    private static final int REQUIRED_PILLARS = 4;

    // this seems kinda unnecessary but the magic number gods must be appeased.
    private static final Color BG_DARK = new Color(26, 29, 36);
    private static final Color PANEL_DARK = new Color(36, 40, 50);
    private static final Color FLOOR_COLOR = new Color(56, 61, 74);
    private static final Color WALL_COLOR = new Color(96, 102, 118);
    private static final Color DOOR_COLOR = new Color(196, 146, 74);
    private static final Color HERO_COLOR = new Color(76, 154, 240);
    private static final Color MONSTER_COLOR = new Color(214, 78, 78);
    private static final Color TEXT_LIGHT = new Color(235, 238, 244);

    private final DungeonController myController;
    private BattleLogic myActiveBattle;
    private int myHeroMaxHp;
    private boolean myGameOver;

    private final JLabel myHeroLabel;
    private final JProgressBar myHpBar;
    private final JLabel myPillarLabel;
    private final JLabel myPotionLabel;
    private final JLabel myLocationLabel;

    private final RoomPanel myRoomPanel;
    private final JTextArea myEventLog;

    private final JButton myNorthButton;
    private final JButton mySouthButton;
    private final JButton myEastButton;
    private final JButton myWestButton;

    private final JButton myAttackButton;
    private final JButton myRetreatButton;
    private final JButton mySkillButton;
    private final JButton myCombatHealButton;

    private final JButton myHealButton;
    private final JButton myVisionButton;
    private final JButton myInventoryButton;
    private final JButton myMapButton;
    private final JButton mySaveButton;
    private final JButton myLoadButton;
    private final JButton myNewGameButton;

    /**
     * Launches hero setup dialog and opens the main GUI window.
     */
    public static void launch() {
        final Hero hero = showHeroSetupDialog(null);
        if (hero == null) {
            return;
        }
        final Dungeon dungeon = new Dungeon();
        final DungeonView consoleView = new DungeonView();
        final DungeonController controller =
                new DungeonController(dungeon, consoleView, hero);

        final DungeonGUI gui = new DungeonGUI(controller);
        gui.setVisible(true);
    }

    public DungeonGUI(final DungeonController theController) {
        if (theController == null) {
            throw new IllegalArgumentException("Controller cannot be null.");
        }

        // i promise I'll comment this out properly later but I just want to get this done.
        myController = theController;
        myActiveBattle = null;
        myGameOver = false;
        final Hero initialHero = myController.getHero();
        myHeroMaxHp = Math.max(1,
                Math.max(initialHero.getMaxHitPoints(), initialHero.getHitPoints()));

        setTitle("Dungeon Adventure");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setMinimumSize(new Dimension(820, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(10, 10));

        myHeroLabel = createHudLabel("", Font.BOLD, 15);
        myHpBar = new JProgressBar(0, myHeroMaxHp);
        myHpBar.setStringPainted(true);
        myHpBar.setForeground(new Color(62, 168, 92));
        myHpBar.setBackground(new Color(55, 58, 66));
        myHpBar.setPreferredSize(new Dimension(170, 22));

        myPillarLabel = createHudLabel("", Font.BOLD, 14);
        myPotionLabel = createHudLabel("", Font.PLAIN, 13);
        myLocationLabel = createHudLabel("", Font.PLAIN, 13);

        myRoomPanel = new RoomPanel();

        // Bottom event log (5 rows so the full sidebar fits at 960x680)
        myEventLog = new JTextArea(5, 50);
        myEventLog.setEditable(false);
        myEventLog.setLineWrap(true);
        myEventLog.setWrapStyleWord(true);
        myEventLog.setBackground(new Color(18, 20, 25));
        myEventLog.setForeground(TEXT_LIGHT);
        myEventLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        myEventLog.setBorder(new EmptyBorder(8, 10, 8, 10));

        // Navigation buttons
        myNorthButton = createDirectionButton("^", "Move North (W / Up)");
        mySouthButton = createDirectionButton("\\/", "Move South (S / Down)");
        myEastButton = createDirectionButton(">", "Move East (D / Right)");
        myWestButton = createDirectionButton("<", "Move West (A / Left)");

        // Combat buttons
        myAttackButton = createButton("Attack");
        myRetreatButton = createButton("Retreat");
        mySkillButton = createButton("Special Skill");
        myCombatHealButton = createButton("Use Heal Potion");

        // Utility buttons
        myHealButton = createButton("Use Heal Potion");
        myVisionButton = createButton("Use Vision Potion");
        myInventoryButton = createButton("Inventory");
        myMapButton = createButton("Full Map");
        mySaveButton = createButton("Save Game");
        myLoadButton = createButton("Load Game");
        myNewGameButton = createButton("New Game");

        add(buildHudPanel(), BorderLayout.NORTH);
        add(myRoomPanel, BorderLayout.CENTER);
        add(buildControlPanel(), BorderLayout.EAST);
        add(buildLogPanel(), BorderLayout.SOUTH);

        wireActions();
        bindKeys();

        appendLog("Welcome to the Dungeon, "
                + myController.getHero().getName() + "!");
        appendLog("Collect all 4 Pillars of OO and reach the Exit to win.");
        appendLog("You start with 1 Healing Potion and 1 Vision Potion. "
                + "Use the movement buttons or W/A/S/D to explore.");
        refreshUi();
    }

    private JPanel buildHudPanel() {
        final JPanel hud = new JPanel();
        hud.setBackground(PANEL_DARK);
        hud.setBorder(new EmptyBorder(10, 14, 10, 14));
        hud.setLayout(new BoxLayout(hud, BoxLayout.X_AXIS));

        hud.add(myHeroLabel);
        hud.add(Box.createHorizontalStrut(14));
        hud.add(myHpBar);
        hud.add(Box.createHorizontalStrut(18));
        hud.add(myPillarLabel);
        hud.add(Box.createHorizontalStrut(18));
        hud.add(myPotionLabel);
        hud.add(Box.createHorizontalGlue());
        hud.add(myLocationLabel);
        return hud;
    }

    private JPanel buildControlPanel() {
        final JPanel sidebar = new JPanel();
        sidebar.setBackground(PANEL_DARK);
        sidebar.setBorder(new EmptyBorder(10, 12, 10, 12));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(260, 0));

        sidebar.add(createSectionTitle("MOVEMENT"));
        final JPanel navGrid = new JPanel(new GridLayout(3, 3, 5, 5));
        navGrid.setBackground(PANEL_DARK);
        navGrid.setAlignmentX(CENTER_ALIGNMENT);
        navGrid.setPreferredSize(new Dimension(186, 108));
        navGrid.setMaximumSize(new Dimension(186, 108));
        navGrid.add(new JLabel(""));
        navGrid.add(myNorthButton);
        navGrid.add(new JLabel(""));
        navGrid.add(myWestButton);
        navGrid.add(new CompassPanel());
        navGrid.add(myEastButton);
        navGrid.add(new JLabel(""));
        navGrid.add(mySouthButton);
        navGrid.add(new JLabel(""));
        sidebar.add(navGrid);

        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createSectionTitle("COMBAT"));
        final JPanel combatPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        combatPanel.setBackground(PANEL_DARK);
        combatPanel.setAlignmentX(CENTER_ALIGNMENT);
        combatPanel.setPreferredSize(new Dimension(236, 88));
        combatPanel.setMaximumSize(new Dimension(236, 88));
        combatPanel.add(createButtonRow(myAttackButton, myRetreatButton));
        combatPanel.add(mySkillButton);
        combatPanel.add(myCombatHealButton);
        sidebar.add(combatPanel);

        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createSectionTitle("ACTIONS & SYSTEM"));
        final JPanel actionPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        actionPanel.setBackground(PANEL_DARK);
        actionPanel.setAlignmentX(CENTER_ALIGNMENT);
        actionPanel.setPreferredSize(new Dimension(236, 148));
        actionPanel.setMaximumSize(new Dimension(236, 148));
        actionPanel.add(myHealButton);
        actionPanel.add(myVisionButton);
        actionPanel.add(createButtonRow(myInventoryButton, myMapButton));
        actionPanel.add(createButtonRow(mySaveButton, myLoadButton));
        actionPanel.add(myNewGameButton);
        sidebar.add(actionPanel);

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JPanel createButtonRow(final JButton theLeft,
                                   final JButton theRight) {
        final JPanel row = new JPanel(new GridLayout(1, 2, 5, 0));
        row.setBackground(PANEL_DARK);
        row.add(theLeft);
        row.add(theRight);
        return row;
    }

    private JButton createDirectionButton(final String theSymbol,
                                          final String theTooltip) {
        final JButton button = createButton(theSymbol);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        button.setToolTipText(theTooltip);
        return button;
    }

    private JPanel buildLogPanel() {
        final JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(new EmptyBorder(0, 10, 10, 10));
        final JScrollPane scrollPane = new JScrollPane(myEventLog);
        scrollPane.setBorder(BorderFactory.createLineBorder(WALL_COLOR));
        wrapper.add(scrollPane, BorderLayout.CENTER);
        return wrapper;
    }

    private void wireActions() {
        myNorthButton.addActionListener(e -> handleMove("NORTH"));
        mySouthButton.addActionListener(e -> handleMove("SOUTH"));
        myEastButton.addActionListener(e -> handleMove("EAST"));
        myWestButton.addActionListener(e -> handleMove("WEST"));

        myAttackButton.addActionListener(e -> handleCombatAction("ATTACK"));
        myRetreatButton.addActionListener(e -> handleCombatAction("RETREAT"));
        mySkillButton.addActionListener(e -> handleCombatAction("SKILL"));
        myCombatHealButton.addActionListener(e -> handleCombatAction("HEAL"));

        myHealButton.addActionListener(e -> handleExplorationHeal());
        myVisionButton.addActionListener(e -> handleVisionPotion());
        myInventoryButton.addActionListener(e -> showInventoryDialog());
        myMapButton.addActionListener(e -> showFullMapDialog());
        mySaveButton.addActionListener(e -> handleSaveGame());
        myLoadButton.addActionListener(e -> handleLoadGame());
        myNewGameButton.addActionListener(e -> handleNewGame(false));
    }

    private void bindKeys() {
        final JComponent root = getRootPane();
        bindKey(root, "W", "moveNorth", () -> handleMove("NORTH"));
        bindKey(root, "UP", "moveNorthArrow", () -> handleMove("NORTH"));
        bindKey(root, "S", "moveSouth", () -> handleMove("SOUTH"));
        bindKey(root, "DOWN", "moveSouthArrow", () -> handleMove("SOUTH"));
        bindKey(root, "A", "moveWest", () -> handleMove("WEST"));
        bindKey(root, "LEFT", "moveWestArrow", () -> handleMove("WEST"));
        bindKey(root, "D", "moveEast", () -> handleMove("EAST"));
        bindKey(root, "RIGHT", "moveEastArrow", () -> handleMove("EAST"));
        bindKey(root, "V", "viewMap", this::showFullMapDialog);
    }

    private void bindKey(final JComponent theComponent,
                         final String theKey,
                         final String theActionKey,
                         final Runnable theAction) {
        theComponent.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(theKey), theActionKey);
        theComponent.getActionMap().put(theActionKey, new AbstractAction() {
            @Override
            public void actionPerformed(final ActionEvent theEvent) {
                theAction.run();
            }
        });
    }

    private void handleMove(final String theDirection) {
        if (myGameOver) {
            return;
        }
        // I copied over a bunch of the comments from the existing combat/movement code -- kc
        if (myActiveBattle != null) {
            appendLog("Cannot move during combat! Defeat the "
                    + myActiveBattle.getOpponent().getName() + " first.");
            return;
        }

        final Dungeon dungeon = myController.getDungeon();
        final Hero hero = myController.getHero();

        if (!dungeon.isValidDoor(theDirection)) {
            appendLog("Invalid move: No door to the " + theDirection + ".");
            return;
        }

        dungeon.move(theDirection);
        appendLog("Moved " + theDirection + " to room ("
                + dungeon.getHeroRow() + ", " + dungeon.getHeroCol() + ").");

        final Room currentRoom = dungeon.getHeroCurrentRoom();
        processRoomContents(currentRoom, hero);

        if (hero.getHitPoints() <= 0) {
            triggerGameOver(false);
            return;
        }

        final Monster enemy = currentRoom.getMonster();
        if (enemy != null && enemy.getHitPoints() > 0) {
            myActiveBattle = new BattleLogic(hero, enemy);
            appendLog("\n*** ENCOUNTER! A " + enemy.getName()
                    + " blocks your path! ***");
            appendLog(myActiveBattle.startBattle().trim());
            checkPostCombatState();
        } else if (currentRoom.isExit()) {
            if (hero.getPillarsFound() >= REQUIRED_PILLARS) {
                triggerGameOver(true);
                return;
            }
            appendLog("You found the Exit, but you need all 4 Pillars to escape! ("
                    + hero.getPillarsFound() + "/" + REQUIRED_PILLARS + ")");
        }


        refreshUi();
    }

    private void processRoomContents(final Room theRoom, final Hero theHero) {
        if (theRoom.hasPotions()) {
            for (final Potion potion : theRoom.takePotions()) {
                theHero.addCollectible(potion);
                appendLog("You picked up a " + potion.getName() + "!");
            }
        }

        final boolean monsterAlive = theRoom.getMonster() != null
                && theRoom.getMonster().getHitPoints() > 0;
        if (theRoom.hasPillar()) {
            if (monsterAlive) {
                appendLog("A " + theRoom.getMonster().getName()
                        + " is guarding the "
                        + theRoom.getPillar().getName() + "!");
            } else {
                final Pillar pillar = theRoom.takePillar();
                theHero.addCollectible(pillar);
                appendLog("You found a Pillar: " + pillar.getName() + "!");
            }
        }

        if (theRoom.hasPit()) {
            theHero.takeDamage(PIT_DAMAGE);
            appendLog("Watch out! You fell into a pit and took "
                    + PIT_DAMAGE + " damage!");
        }
    }

    private void handleCombatAction(final String theAction) {
        if (myActiveBattle == null || myGameOver) {
            return;
        }

        final String result = switch (theAction) {
            case "ATTACK" -> myActiveBattle.performPlayerAttack();
            case "RETREAT" -> myActiveBattle.performPlayerRetreat();
            case "SKILL" -> myActiveBattle.performPlayerSkill();
            case "HEAL" -> myActiveBattle.performPlayerHeal();
            default -> "";
        };

        if (!result.isEmpty()) {
            appendLog(result.trim());
        }

        checkPostCombatState();
        refreshUi();
    }

    private void checkPostCombatState() {
        if (myActiveBattle == null || !myActiveBattle.isBattleOver()) {
            return;
        }

        final Hero hero = myController.getHero();
        final Monster enemy = myActiveBattle.getOpponent();
        final boolean retreated = myActiveBattle.didRetreat();
        myActiveBattle = null;

        if (retreated) {
            myController.getDungeon().retreat();
            appendLog("Fled back to room ("
                    + myController.getDungeon().getHeroRow() + ", "
                    + myController.getDungeon().getHeroCol() + ").");
        } else if (hero.getHitPoints() <= 0) {
            triggerGameOver(false);
        } else {
            appendLog("You defeated the " + enemy.getName() + "!");
            final Room currentRoom =
                    myController.getDungeon().getHeroCurrentRoom();
            currentRoom.setMonster(null);
            final String passiveMsg = hero.applyVictoryPassive();
            if (!passiveMsg.isEmpty()) {
                appendLog(passiveMsg);
            }
            if (currentRoom.hasPillar()) {
                final Pillar pillar = currentRoom.takePillar();
                hero.addCollectible(pillar);
                hero.heal(hero.getMaxHitPoints());
                hero.clampToMaxHitPoints();
                appendLog("You claimed the Pillar: " + pillar.getName()
                        + "! Its power fully restores your HP!");
            }
        }
    }

    private void handleExplorationHeal() {
        if (myGameOver) {
            return;
        }
        if (myActiveBattle != null) {
            handleCombatAction("HEAL");
            return;
        }

        final Hero hero = myController.getHero();
        final Potion healingPotion = findPotion(hero, Potion.Type.HEALING);
        if (healingPotion == null) {
            showWarning("No Healing Potions",
                    "You don't have any Healing Potions in your inventory!");
            return;
        }

        final int beforeHp = hero.getHitPoints();
        hero.usePotion(healingPotion);
        final int restored = hero.getHitPoints() - beforeHp;
        appendLog("You drank a " + healingPotion.getName()
                + " and restored " + restored + " HP! (Current HP: "
                + hero.getHitPoints() + ")");
        refreshUi();
    }

    private void handleVisionPotion() {
        if (myGameOver) {
            return;
        }
        if (myActiveBattle != null) {
            showWarning("In Combat",
                    "Vision Potions can only be used outside of combat.");
            return;
        }

        final Hero hero = myController.getHero();
        final Potion visionPotion = findPotion(hero, Potion.Type.VISION);
        if (visionPotion == null) {
            showWarning("No Vision Potions",
                    "You don't have any Vision Potions in your inventory!");
            return;
        }

        hero.usePotion(visionPotion);
        appendLog("You used a Vision Potion to reveal the surrounding rooms!");
        refreshUi();

        final String visionMap = buildVisionAreaMap(myController.getDungeon());
        showMonospacedDialog("Vision Potion - Surrounding Area", visionMap);
    }

    private String buildVisionAreaMap(final Dungeon theDungeon) {
        final int heroRow = theDungeon.getHeroRow();
        final int heroCol = theDungeon.getHeroCol();
        final StringBuilder sb = new StringBuilder();
        sb.append("Legend: @ = You, i = Entrance, O = Exit, P = Pillar,\n");
        sb.append("        M = Monster, X = Pit, + = Potion, # = Out of Bounds\n\n");
        // keep this here for the map gen even though I think it's kinda unusable.

        for (int r = heroRow - 1; r <= heroRow + 1; r++) {
            for (int c = heroCol - 1; c <= heroCol + 1; c++) {
                if (r < 0 || r >= theDungeon.getRows()
                        || c < 0 || c >= theDungeon.getCols()) {
                    sb.append("[  #  ] ");
                } else {
                    final Room room = theDungeon.getRoom(r, c);
                    final StringBuilder cell = new StringBuilder();
                    if (r == heroRow && c == heroCol) {
                        cell.append('@');
                    } else if (room.isEntrance()) {
                        cell.append('i');
                    } else if (room.isExit()) {
                        cell.append('O');
                    }
                    if (room.hasPillar()) {
                        cell.append('P');
                    }
                    if (room.getMonster() != null
                            && room.getMonster().getHitPoints() > 0) {
                        cell.append('M');
                    }
                    if (room.hasPit()) {
                        cell.append('X');
                    }
                    if (room.hasPotions()) {
                        cell.append('+');
                    }
                    final String content = cell.isEmpty() ? "." : cell.toString();
                    sb.append(String.format("[%-5s] ", content));
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private void showInventoryDialog() {
        final Hero hero = myController.getHero();
        int healingCount = 0;
        int visionCount = 0;
        final StringBuilder pillars = new StringBuilder();

        for (final Collectible item : hero.getInventory()) {
            if (item instanceof Potion potion) {
                if (potion.getType() == Potion.Type.HEALING) {
                    healingCount++;
                } else if (potion.getType() == Potion.Type.VISION) {
                    visionCount++;
                }
            } else if (item instanceof Pillar pillar) {
                pillars.append("\n  - ");
                pillars.append(pillar.getName());
            }
        }

        // build the inventory
        final String summary = "Hero: " + hero.getName()
                + "\nHP: " + hero.getHitPoints()
                + "\nHealing Potions: " + healingCount
                + "\nVision Potions: " + visionCount
                + "\nPillars (" + hero.getPillarsFound() + "/"
                + REQUIRED_PILLARS + "):"
                + (pillars.isEmpty() ? " None" : pillars);

        JOptionPane.showMessageDialog(this, summary,
                "Hero Status & Inventory", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showFullMapDialog() {
        showMonospacedDialog("Full Dungeon Map",
                myController.getDungeon().toString());
    }

    private void handleSaveGame() {
        if (myGameOver) {
            return;
        }
        if (myActiveBattle != null) {
            showWarning("Cannot Save",
                    "Finish the current battle before saving your game.");
            return;
        }

        final String name = JOptionPane.showInputDialog(
                this, "Enter a new save name:", "Save Game",
                JOptionPane.PLAIN_MESSAGE);
        if (name == null) {
            return;
        }

        if (myController.saveGame(name.trim())) {
            appendLog("Saved game as '" + name.trim() + "'.");
        } else {
            showWarning("Save Failed",
                    "Could not save game. Use letters/numbers and a new save name.");
        }
    }

    private void handleLoadGame() {
        if (myActiveBattle != null) {
            showWarning("Cannot Load",
                    "Finish the current battle before loading a game.");
            return;
        }

        try {
            final List<String> saves = myController.getSaveNames();
            if (saves.isEmpty()) {
                showWarning("No Saves Found",
                        "There are no saved games available to load.");
                return;
            }

            final Object selection = JOptionPane.showInputDialog(
                    this, "Choose a saved game to load:", "Load Game",
                    JOptionPane.PLAIN_MESSAGE, null,
                    saves.toArray(new String[0]), saves.getFirst());
            if (selection == null) {
                return;
            }

            if (myController.loadGame(selection.toString())) {
                myActiveBattle = null;
                myGameOver = false;
                final Hero loadedHero = myController.getHero();
                myHeroMaxHp = Math.max(1,
                        Math.max(loadedHero.getMaxHitPoints(),
                                loadedHero.getHitPoints()));
                appendLog("Loaded saved game '" + selection + "'.");
                refreshUi();
            } else {
                showWarning("Load Failed",
                        "Could not load save file '" + selection + "'.");
            }
        } catch (final IOException exception) {
            showWarning("Load Error",
                    "Could not read saves directory: " + exception.getMessage());
        }
    }

    private void triggerGameOver(final boolean theWon) {
        myGameOver = true;
        refreshUi();

        final String headline = theWon
                ? "Victory! You found all 4 Pillars and escaped the Dungeon!"
                : "Defeat! " + myController.getHero().getName()
                + " has fallen in the Dungeon.";

        final String message = headline + "\n\nFinal Dungeon Map:\n"
                + myController.getDungeon().toString()
                + "\n\nWould you like to play again?";

        final JTextArea area = new JTextArea(message);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        final int choice = JOptionPane.showConfirmDialog(
                this, new JScrollPane(area),
                theWon ? "You Win!" : "Game Over",
                JOptionPane.YES_NO_OPTION,
                theWon ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            handleNewGame(true);
        }
    }

    private void handleNewGame(final boolean theFromGameOver) {
        final Hero newHero = showHeroSetupDialog(this);
        if (newHero == null) {
            if (theFromGameOver) {
                dispose();
            }
            return;
        }

        myController.resetGame(new Dungeon(), newHero);
        myActiveBattle = null;
        myGameOver = false;
        myHeroMaxHp = Math.max(1,
                Math.max(newHero.getMaxHitPoints(), newHero.getHitPoints()));
        myEventLog.setText("");
        appendLog("New adventure started! Go forth, " + newHero.getName() + ".");
        refreshUi();
    }

    private static Hero showHeroSetupDialog(final JFrame theParent) {
        final JTextField nameField = new JTextField("Adventurer", 16);
        final String[] classes = {
                "Warrior (125 HP, Crushing Blow, 60% Retreat)",
                "Priestess (75 HP, Self-Heal, 70% Retreat)",
                "Thief (75 HP, Fast, Surprise Attack, 80% Retreat)"
        };
        final JComboBox<String> classBox = new JComboBox<>(classes);

        final JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel("Hero Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Choose Class:"));
        panel.add(classBox);

        final int result = JOptionPane.showConfirmDialog(
                theParent, panel, "Create Your Hero",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        final Hero hero = switch (classBox.getSelectedIndex()) {
            case 1 -> new Priestess();
            case 2 -> new Thief();
            default -> new Warrior();
        };

        final String enteredName = nameField.getText().trim();
        if (!enteredName.isEmpty()) {
            hero.setName(enteredName);
        }

        hero.addCollectible(new Potion(Potion.Type.HEALING));
        hero.addCollectible(new Potion(Potion.Type.VISION));
        return hero;
    }

    private Potion findPotion(final Hero theHero, final Potion.Type theType) {
        for (final Collectible item : theHero.getInventory()) {
            if (theType == Potion.Type.HEALING && item instanceof HealingPotion) {
                return (Potion) item;
            }
            if (item instanceof Potion potion && potion.getType() == theType) {
                return potion;
            }
        }
        return null;
    }

    private void refreshUi() {
        final Hero hero = myController.getHero();
        final Dungeon dungeon = myController.getDungeon();
        final int hp = hero.getHitPoints();
        if (hp > myHeroMaxHp) {
            myHeroMaxHp = hp;
        }

        myHeroLabel.setText(hero.getName() + " ("
                + hero.getClass().getSimpleName() + ")");
        myHpBar.setMaximum(myHeroMaxHp);
        myHpBar.setValue(hp);
        myHpBar.setString("HP: " + hp + " / " + myHeroMaxHp);

        myPillarLabel.setText("Pillars: " + hero.getPillarsFound()
                + " / " + REQUIRED_PILLARS);

        int healCount = 0;
        int visionCount = 0;
        for (final Collectible item : hero.getInventory()) {
            if (item instanceof Potion potion) {
                if (potion.getType() == Potion.Type.HEALING) {
                    healCount++;
                } else if (potion.getType() == Potion.Type.VISION) {
                    visionCount++;
                }
            }
        }
        myPotionLabel.setText("Heal: " + healCount + " | Vision: " + visionCount);
        myLocationLabel.setText("Room (" + dungeon.getHeroRow() + ", "
                + dungeon.getHeroCol() + ")");

        final boolean inCombat = myActiveBattle != null && !myGameOver;
        final boolean canExplore = !inCombat && !myGameOver;

        myNorthButton.setEnabled(canExplore);
        mySouthButton.setEnabled(canExplore);
        myEastButton.setEnabled(canExplore);
        myWestButton.setEnabled(canExplore);

        myAttackButton.setEnabled(inCombat);
        myRetreatButton.setEnabled(inCombat);
        myRetreatButton.setToolTipText("Attempt to flee ("
                + Math.round(hero.getRetreatChance() * 100) + "% chance)");
        mySkillButton.setEnabled(inCombat);
        myCombatHealButton.setEnabled(inCombat);

        myHealButton.setEnabled(!myGameOver);
        myVisionButton.setEnabled(canExplore);
        mySaveButton.setEnabled(canExplore);
        myLoadButton.setEnabled(!inCombat);

        myRoomPanel.repaint();
    }

    private void appendLog(final String theMessage) {
        myEventLog.append(theMessage + "\n");
        myEventLog.setCaretPosition(myEventLog.getDocument().getLength());
    }

    private void showWarning(final String theTitle, final String theMessage) {
        appendLog("[!] " + theMessage);
        JOptionPane.showMessageDialog(this, theMessage,
                theTitle, JOptionPane.WARNING_MESSAGE);
    }

    private void showMonospacedDialog(final String theTitle,
                                      final String theContent) {
        final JTextArea area = new JTextArea(theContent);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                theTitle, JOptionPane.PLAIN_MESSAGE);
    }

    private JLabel createHudLabel(final String theText,
                                  final int theStyle,
                                  final int theSize) {
        final JLabel label = new JLabel(theText);
        label.setForeground(TEXT_LIGHT);
        label.setFont(new Font(Font.SANS_SERIF, theStyle, theSize));
        return label;
    }

    private JLabel createSectionTitle(final String theTitle) {
        final JLabel label = new JLabel(theTitle);
        label.setForeground(new Color(165, 175, 196));
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        label.setAlignmentX(CENTER_ALIGNMENT);
        label.setBorder(new EmptyBorder(0, 0, 6, 0));
        return label;
    }

    private JButton createButton(final String theText) {
        final JButton button = new JButton(theText);
        button.setFocusPainted(false);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        return button;
    }

    /**
     * Panel to show the room
     */
    private final class RoomPanel extends JPanel {

        RoomPanel() {
            setBackground(BG_DARK);
            setBorder(new EmptyBorder(10, 10, 10, 0));
        }

        @Override
        protected void paintComponent(final Graphics theGraphics) {
            super.paintComponent(theGraphics);
            final Graphics2D g2 = (Graphics2D) theGraphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            final Dungeon dungeon = myController.getDungeon();
            final Room room = dungeon.getHeroCurrentRoom();
            final Hero hero = myController.getHero();

            final int pad = 36;
            final int wall = 18;
            final int roomW = Math.max(200, getWidth() - pad * 2);
            final int roomH = Math.max(200, getHeight() - pad * 2);
            final int x = (getWidth() - roomW) / 2;
            final int y = (getHeight() - roomH) / 2;

            // Outer stone walls and floor
            g2.setColor(WALL_COLOR);
            g2.fillRoundRect(x, y, roomW, roomH, 16, 16);
            g2.setColor(FLOOR_COLOR);
            g2.fillRect(x + wall, y + wall, roomW - wall * 2, roomH - wall * 2);

            // Doors
            final int doorLen = 96;
            if (room.hasDoor("NORTH")) {
                g2.setColor(DOOR_COLOR);
                g2.fillRect(x + (roomW - doorLen) / 2, y, doorLen, wall);
                drawCenteredText(g2, "N", x + roomW / 2, y + wall - 4, BG_DARK, 12);
            }
            if (room.hasDoor("SOUTH")) {
                g2.setColor(DOOR_COLOR);
                g2.fillRect(x + (roomW - doorLen) / 2, y + roomH - wall, doorLen, wall);
                drawCenteredText(g2, "S", x + roomW / 2, y + roomH - 4, BG_DARK, 12);
            }
            if (room.hasDoor("WEST")) {
                g2.setColor(DOOR_COLOR);
                g2.fillRect(x, y + (roomH - doorLen) / 2, wall, doorLen);
                drawCenteredText(g2, "W", x + wall / 2, y + roomH / 2 + 4, BG_DARK, 12);
            }
            if (room.hasDoor("EAST")) {
                g2.setColor(DOOR_COLOR);
                g2.fillRect(x + roomW - wall, y + (roomH - doorLen) / 2, wall, doorLen);
                drawCenteredText(g2, "E", x + roomW - wall / 2, y + roomH / 2 + 4, BG_DARK, 12);
            }

            // Room banner
            final String banner;
            if (room.isEntrance()) {
                banner = "DUNGEON ENTRANCE";
            } else if (room.isExit()) {
                banner = "DUNGEON EXIT";
            } else if (room.hasPit()) {
                banner = "PIT TRAP ROOM";
            } else {
                banner = "DUNGEON CHAMBER";
            }
            drawCenteredText(g2, banner, x + roomW / 2, y + wall + 28,
                    new Color(200, 208, 224), 15);

            // Hero / Monster tokens
            final Monster monster = myActiveBattle != null
                    ? myActiveBattle.getOpponent() : room.getMonster();
            final boolean showMonster = monster != null && monster.getHitPoints() > 0;

            final int centerY = y + roomH / 2;
            final int heroX = showMonster ? x + roomW / 3 : x + roomW / 2;
            drawCharacterToken(g2, heroX, centerY, HERO_COLOR,
                    hero.getName(), "HP: " + hero.getHitPoints());

            if (showMonster) {
                final int monsterX = x + (roomW * 2) / 3;
                drawCharacterToken(g2, monsterX, centerY, MONSTER_COLOR,
                        monster.getName(), "HP: " + monster.getHitPoints());
            }

            g2.dispose();
        }

        private void drawCharacterToken(final Graphics2D theG2,
                                        final int theCenterX,
                                        final int theCenterY,
                                        final Color theColor,
                                        final String theName,
                                        final String theSubtext) {
            final int radius = 38;
            theG2.setColor(theColor);
            theG2.fillOval(theCenterX - radius, theCenterY - radius,
                    radius * 2, radius * 2);
            theG2.setColor(TEXT_LIGHT);
            theG2.drawOval(theCenterX - radius, theCenterY - radius,
                    radius * 2, radius * 2);

            final String initial = theName.isEmpty()
                    ? "?" : theName.substring(0, 1).toUpperCase();
            drawCenteredText(theG2, initial, theCenterX, theCenterY + 10,
                    TEXT_LIGHT, 28);
            drawCenteredText(theG2, theName, theCenterX, theCenterY + radius + 20,
                    TEXT_LIGHT, 14);
            drawCenteredText(theG2, theSubtext, theCenterX, theCenterY + radius + 38,
                    new Color(185, 195, 210), 12);
        }

        private void drawCenteredText(final Graphics2D theG2,
                                      final String theText,
                                      final int theCenterX,
                                      final int theBaselineY,
                                      final Color theColor,
                                      final int theFontSize) {
            theG2.setColor(theColor);
            theG2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, theFontSize));
            final FontMetrics metrics = theG2.getFontMetrics();
            final int textX = theCenterX - metrics.stringWidth(theText) / 2;
            theG2.drawString(theText, textX, theBaselineY);
        }
    }

    /**
     * compass rose icon
     */
    private static final class CompassPanel extends JPanel {

        CompassPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(final Graphics theGraphics) {
            super.paintComponent(theGraphics);
            final Graphics2D g2 = (Graphics2D) theGraphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            final int size = Math.min(getWidth(), getHeight()) - 4;
            final int cx = getWidth() / 2;
            final int cy = getHeight() / 2;
            final int r = size / 2;

            g2.setColor(BG_DARK);
            g2.fillOval(cx - r, cy - r, size, size);
            g2.setColor(WALL_COLOR);
            g2.drawOval(cx - r, cy - r, size, size);

            g2.setColor(new Color(165, 175, 196));
            g2.drawLine(cx - r + 2, cy, cx - r + 5, cy);
            g2.drawLine(cx + r - 5, cy, cx + r - 2, cy);

            // Red North needle and light South needle
            final int needleLen = Math.max(6, r - 4);
            final int halfW = Math.max(3, r / 4);
            g2.setColor(MONSTER_COLOR);
            g2.fillPolygon(
                    new int[]{cx, cx - halfW, cx + halfW},
                    new int[]{cy - needleLen, cy, cy}, 3);

            g2.setColor(TEXT_LIGHT);
            g2.fillPolygon(
                    new int[]{cx, cx - halfW, cx + halfW},
                    new int[]{cy + needleLen, cy, cy}, 3);

            // Center pin
            g2.setColor(DOOR_COLOR);
            g2.fillOval(cx - 2, cy - 2, 4, 4);

            g2.dispose();
        }
    }
}