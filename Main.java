import java.util.Arrays;
import java.util.Scanner;


class TicTacToe {

    private static final int BOARD_SIZE = 5;
    private static final int LOSE_LENGTH = 3;
    private static final int WIN_LENGTH = 4;

    private static final String EMPTY = " ";

    private static final String PLAYER_X = "X";
    private static final String PLAYER_O = "O";

    private int moveCount = 0;
    private final Scanner scanner = new Scanner(System.in);

    private static class Coord {
        int row, col;

        Coord(int row, int col) {
            this.row = row;
            this.col = col;
        }
    }

    private String[][] initialiseBoard() {
        String[][] board = new String[BOARD_SIZE][BOARD_SIZE];
        for (String[] row : board) {
            Arrays.fill(row, EMPTY);
        }
        return board;
    }

    private void displayBoard(String[][] board) {
        for (String[] row : board) {
            System.out.println(String.join(" | ", row));
            int dashCount = BOARD_SIZE * 4 - 3;
            char[] dashes = new char[dashCount];
            Arrays.fill(dashes, '-');
            System.out.println(new String(dashes));
        }
    }

    private boolean isValidCoord(Coord coord) {
        boolean rowIsValid = coord.row >=0 && coord.row < BOARD_SIZE;
        boolean colIsValid = coord.col >=0 && coord.col < BOARD_SIZE;
        return rowIsValid && colIsValid;
    }

    private Coord getPlayerMove() {
        Coord move = new Coord(-1, -1);

        while (true) {
            try {
                System.out.printf("Enter the row (0 to %d): ", BOARD_SIZE - 1);
                move.row = Integer.parseInt(scanner.nextLine());
                System.out.printf("Enter the column (0 to %d): ", BOARD_SIZE - 1);
                move.col = Integer.parseInt(scanner.nextLine());

                if(isValidCoord(move)) {
                    break;
                }
                throw new NumberFormatException();
            }
            catch (NumberFormatException e) {
                System.out.println("Invalid row or column. Try again.");
            }
        }
        return move;
    }

    private boolean isCellEmpty(String[][] board, Coord coord) {
        return board[coord.row][coord.col].equals(EMPTY);
    }

    private boolean isPlayerCell(String[][] board, String player, Coord coord) {
        return board[coord.row][coord.col].equals(player);
    }

    private void makeMove(String[][] board, String player, Coord coord) {
        board[coord.row][coord.col] = player;
        moveCount++;
    }

    private boolean checkLoser(String[][] board, String player, Coord lastMove) {
        // 定义需要检查的方向：水平方向、垂直方向、对角线方向、反对角线方向
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        Coord coord = new Coord(-1,-1);

        for (int[] dir : directions) {
            int count = 1;  // 数一数当前的单元格

            // 计算从起始位置向前方向上连续匹配的次数，直至达到“LOSE_LENGTH”长度。
            for (int i = 1; i < LOSE_LENGTH; i++) {
                coord.row = lastMove.row + dir[0] * i;
                coord.col = lastMove.col + dir[1] * i;
                if (!isValidCoord(coord)) {
                    break;
                }
                if (!isPlayerCell(board, player, coord)) {
                    break;
                }
                count++;
            }

            // 统计从反向方向开始的连续匹配项，直至达到“LOSE_LENGTH”长度。
            for (int i = 1; i < LOSE_LENGTH; i++) {
                coord.row = lastMove.row - dir[0] * i;
                coord.col = lastMove.col - dir[1] * i;
                if (!isValidCoord(coord)) {
                    break;
                }
                if (!isPlayerCell(board, player, coord)) {
                    break;
                }
                count++;
            }

            // 只有当玩家连续出现恰好为“LOSE_LENGTH”个相同的标记时，他们才会失败。
            if (count == LOSE_LENGTH) {
                return true;
            }
        }
        return false;
    }

    private boolean checkWinner(String[][] board, String player, Coord lastMove) {
        // 确定需要检查的方向：水平方向、垂直方向、对角线方向、反对角线方向
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        Coord coord = new Coord(-1,-1);

        for (int[] dir : directions) {
            int count = 1;  // 数一数当前的单元格

            // 计算从前往后连续匹配的次数，直至达到 WIN_LENGTH 的长度。
            for (int i = 1; i < WIN_LENGTH; i++) {
                coord.row = lastMove.row + dir[0] * i;
                coord.col = lastMove.col + dir[1] * i;
                if (!isValidCoord(coord)) {
                    break;
                }
                if (!isPlayerCell(board, player, coord)) {
                    break;
                }
                count++;
            }

            //统计从反向方向开始的连续匹配项，直至达到 WIN_LENGTH 的长度。
            for (int i = 1; i < WIN_LENGTH; i++) {
                coord.row = lastMove.row - dir[0] * i;
                coord.col = lastMove.col - dir[1] * i;
                if (!isValidCoord(coord)) {
                    break;
                }
                if (!isPlayerCell(board, player, coord)) {
                    break;
                }
                count++;
            }

            // 只有当玩家连续拥有恰好 WIN_LENGTH 个标记时，他们才能获胜。
            if (count == WIN_LENGTH) {
                return true;
            }
        }
        return false;
    }

    private boolean isBoardFull() {
        return moveCount == BOARD_SIZE * BOARD_SIZE;
    }

    public void playTicTacToe() {
        String currentPlayer = PLAYER_X;
        String otherPlayer;      // 未参与比赛的那位选手
        String[][] board = initialiseBoard();

        System.out.println("Anti-Tic-Tac-Toe: Getting EXACTLY 3 in a row makes you LOSE, EXACTLY 4 makes you WIN!");

        while (true) {
            otherPlayer = currentPlayer.equals(PLAYER_X)? PLAYER_O : PLAYER_X;      //  确定哪些人没有参加比赛

            displayBoard(board);
            System.out.printf("Player %s's turn.%n", currentPlayer);

            Coord move = getPlayerMove();
            if(!isCellEmpty(board, move)) {
                System.out.println("Position is already taken. Try again.");
                continue;
            }
            makeMove(board, currentPlayer, move);

            if (checkLoser(board, currentPlayer, move)) {
                displayBoard(board);
                System.out.printf("Player %s got 3 in a row and LOSES!%n", currentPlayer);
                System.out.printf("Player %s WINS!%n", otherPlayer);
                break;
            }
            else if (checkWinner(board, currentPlayer, move)) {
                displayBoard(board);
                System.out.printf("Player %s got 4 in a row and WINS!%n", currentPlayer);
                break;
            }
            else if (isBoardFull()) {
                displayBoard(board);
                System.out.println("The game ends in a tie!");
                break;
            }

            // 将当前玩家变为另一名玩家
            currentPlayer = otherPlayer;
        }
    }
}

public class Main {
    public static void main(String[] args) {
        TicTacToe game = new TicTacToe();
        game.playTicTacToe();
    }
}
