import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import br.com.dio.models.Board;
import br.com.dio.models.Space;
import br.com.dio.utils.BoardTemplate;

public class App {
    private final static Scanner input = new Scanner(System.in);
    private static Board board;
    private final static int BOARD_LIMIT = 9;
    public static void main(String[] args) throws Exception {
        final var positions = Stream.of(args)
                .collect(Collectors.toMap(k -> k.split(";")[0], v -> v.split(";")[1]));
        var option = -1;
        while (true) {
            System.out.println("SELECT ONE OF THE FOLLOWING OPTIONS:");
            System.out.println("1 - START NEW GAME");
            System.out.println("2 - PUT A NUMBER");
            System.out.println("3 - REMOVE A NUMBER");
            System.out.println("4 - SHOW ACTUAL GAME");
            System.out.println("5 - SEE GAME STATUS");
            System.out.println("6 - CLEAR GAME");
            System.out.println("7 - END GAME");
            System.out.println("8 - QUIT");
            option = input.nextInt();
            switch (option) {
                case 1 -> startGame(positions);
                case 2 -> inputNumber();
                case 3 -> removeNumber();
                case 4 -> showCurrentGame();
                case 5 -> showGameStatus();
                case 6 -> clearGame();
                case 7 -> finishGame();
                case 8 -> {
                    System.out.println("EXITING GAME");
                    System.exit(1);
                }
                default -> System.out.println("ERROR: INVALID OPTION");
            }
        }
    }

    public static void startGame(final Map<String, String> positions) {
        if (Objects.nonNull(board)) {
            System.out.println("Game has already started");
            return;
        }
        List<List<Space>> spaces = new ArrayList<>();
        for (int i = 0; i < BOARD_LIMIT; i++) {
            spaces.add(new ArrayList<>());
            for (int j = 0; j < BOARD_LIMIT; j++) {
                var positionConfig = positions.get("%s,%s".formatted(i, j));
                var expected = Integer.parseInt(positionConfig.split(",")[0]);
                var fixed = Boolean.parseBoolean(positionConfig.split(",")[1]);
                var currentSpace = new Space(expected, fixed);
                spaces.get(i).add(currentSpace);
            }
        }
        board = new Board(spaces);
        System.out.println("Board successfuly created");
    }

    public static void inputNumber() {
        if (!Objects.nonNull(board)) {
            System.out.println("Game not started");
            return;
        }
        System.out.println("Insert the position[column]: ");
        var col = runUntilValidNumber(0, 8);
        System.out.println("Insert the position[row]: ");
        var row = runUntilValidNumber(0, 8);
        System.out.printf("Inform the number for this cell[%d, %d]: ", col, row);
        var value = runUntilValidNumber(1, 9);
        if (!board.changeValue(col, row, value)) {
            System.out.printf("Position [%d, %d] has a fixed value\n", col, row);
        }
    }
    public static void removeNumber() {
        if (!Objects.nonNull(board)) {
            System.out.println("Game not started");
            return;
        }
        System.out.println("Insert the position[column]: ");
        var col = runUntilValidNumber(0, 8);
        System.out.println("Insert the position[row]: ");
        var row = runUntilValidNumber(0, 8);
        if (!board.clearValue(col, row)) {
            System.out.printf("Position [%d, %d] has a fixed value\n", col, row);
        }  
    }
    private static int runUntilValidNumber(final int min, final int max) {
        var current = input.nextInt();
        while (current < min || current > max) {
            System.out.printf("Please insert a valid number[%d - %d]: ", min, max);
        }
        return current;
    }
    public static void showCurrentGame() {
        if (!Objects.nonNull(board)) {
            System.out.println("Game not started");
            return;
        }
        var args = new Object[81];
        var argPos = 0;
        for (int i = 0; i < BOARD_LIMIT; i++) {
            for (var col : board.getSpaceList()) {
                args[argPos++] = " " + ((Objects.isNull(col.get(i).getActual())) ? " " : col.get(i).getActual());
            }
        }
        System.out.println("Your game actual status is:");
        System.out.printf(BoardTemplate.BOARD_TEMPLATE + "\n", args);
    }
    public static void showGameStatus() {
        if (!Objects.nonNull(board)) {
            System.out.println("Game not started");
            return;
        }
        System.out.printf("Your game is currently in status: %s\n", board.getStatus().getLabel());
        if (board.hasErrors()) {
            System.out.println("Game has errors");
        } else {
            System.out.println("Game without errors");
        }
    }

    public static void finishGame() {
        if (!Objects.nonNull(board)) {
            System.out.println("Game not started");
            return;
        }
        if (board.gameIsFinished()) {
            System.out.println("Congratulations");
            showCurrentGame();
            board = null;
        } else if (board.hasErrors()) {
            System.out.println("Your game contains errors");
        } else {
            System.out.println("You need to fill some cells");
        }
    }

    public static void clearGame() {
        if (!Objects.nonNull(board)) {
            System.out.println("Game not started");
            return;
        }
        System.out.println("Clear game?: ");
        var confirm = input.next();
        while (!confirm.equalsIgnoreCase("yes") || !confirm.equalsIgnoreCase("no")) {
            System.out.println("Write yes/no");
            confirm = input.next();
        }
        if (confirm.equalsIgnoreCase("yes")) {
            board.reset();
        }
    }
}
