import controller.DungeonController;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import model.Dungeon;
import model.Hero;
import model.Priestess;
import model.Thief;
import model.Warrior;
import view.DungeonGUI;
import view.DungeonView;

public class Main {

    private static final String CLASS_WARRIOR = "1";
    private static final String CLASS_PRIESTESS = "2";
    private static final String CLASS_THIEF = "3";

    public static void main(final String[] theArgs) {
        if (theArgs.length > 0 && "--console".equalsIgnoreCase(theArgs[0])) {
            runConsoleMode();
        } else {
            SwingUtilities.invokeLater(DungeonGUI::launch);
        }
    }

    private static void runConsoleMode() {
        final Scanner input = new Scanner(System.in);
        final DungeonView view = new DungeonView();

        view.displayMessage("=== DUNGEON ADVENTURE ===");
        view.displayMessage("Enter your hero's name:");
        final String heroName = input.nextLine().trim();

        final Hero hero = selectHeroClass(input, view);
        if (!heroName.isEmpty()) {
            hero.setName(heroName);
        }

        final Dungeon dungeon = new Dungeon();
        final DungeonController controller =
                new DungeonController(dungeon, view, hero);

        controller.startGame();
    }

    private static Hero selectHeroClass(final Scanner theInput,
                                        final DungeonView theView) {
        while (true) {
            theView.displayMessage("Choose your class:");
            theView.displayMessage("1) Warrior   (High HP, Crushing Blow)");
            theView.displayMessage("2) Priestess (Balanced, Self-Heal)");
            theView.displayMessage("3) Thief     (Fast, Surprise Attack)");

            final String choice = theInput.nextLine().trim().toUpperCase();
            switch (choice) {
                case CLASS_WARRIOR, "WARRIOR" -> {
                    return new Warrior();
                }
                case CLASS_PRIESTESS, "PRIESTESS" -> {
                    return new Priestess();
                }
                case CLASS_THIEF, "THIEF" -> {
                    return new Thief();
                }
                default -> theView.displayError(
                        "Invalid choice. Enter 1, 2, or 3.");
            }
        }
    }
}