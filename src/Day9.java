import lib.CharMatrix;
import lib.InputUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Day9 {
    private static Map<Character, Integer> PRINT_TIME = Map.of('|', 2, '-', 3, 'F', 5, '7', 7, 'L', 11, 'J', 13);

    public static void main(String[] args) throws IOException {
        CharMatrix charMatrix = new CharMatrix(InputUtil.readAsString("input9.txt"));
        deduce(charMatrix);
        System.out.println(printTime(charMatrix));
        bruteforce(charMatrix);
        System.out.println(printTime(charMatrix));
    }

    private static long printTime(CharMatrix charMatrix) {
        long totalTime = 0;
        for (CharMatrix.Cell cell : charMatrix) {
            Integer time = PRINT_TIME.get(cell.get());
            if (time != null) {
                long time1 = time * (1L + cell.getY() + 1000L * cell.getX());
                totalTime += time1;
            }
        }
        return totalTime;
    }

    private static void bruteforce(CharMatrix charMatrix) {
        List<CharMatrix.Cell> cells = charMatrix.stream().filter(cell -> cell.get() == '.').toList();
        if (!bruteforce(charMatrix, cells)) {
            throw new IllegalStateException("bruteforce failed");
        }
    }

    private static boolean bruteforce(CharMatrix charMatrix, List<CharMatrix.Cell> cells) {
        if (cells.isEmpty()) {
            return true;
        }
        CharMatrix.Cell cell = cells.getFirst();
        StringBuilder sb = determineValidOptions(cell);
        for (int i = 0; i < sb.length(); i++) {
            cell.set(sb.charAt(i));
            if (connected(cell) && bruteforce(charMatrix, cells.subList(1, cells.size()))) {
                return true;
            }
        }
        cell.set('.');
        return false;
    }

    private static boolean connected(CharMatrix.Cell cell) {
        List<CharMatrix.Cell> path = new ArrayList<>();
        path.add(cell);
        List<CharMatrix.Cell> possibleSecond = neighbours(cell);
        if (possibleSecond.isEmpty()) {
            return true;
        }
        path.add(possibleSecond.getFirst());
        while (true) {
            List<CharMatrix.Cell> possibleNext = neighbours(path.getLast());
            CharMatrix.Cell nextCell = possibleNext.stream().filter(c -> !c.equals(path.get(path.size() - 2))).findFirst().orElse(null);
            if (nextCell == null) {
                return true;
            }
            if (nextCell.equals(path.getFirst())) {
                break;
            }
            path.add(nextCell);
        }
        CharMatrix charMatrix = cell.getCharMatrix();
        int obstacles = (int) charMatrix.stream().filter(c -> c.get() == '#').count();
        return path.size() == (charMatrix.getWidth() * charMatrix.getHeight() - obstacles);
    }

    private static List<CharMatrix.Cell> neighbours(CharMatrix.Cell cell) {
        List<CharMatrix.Cell> cells = new ArrayList<>();
        char c = cell.get();
        switch (c) {
            case '-':
                cells.add(cell.add(-1, 0));
                cells.add(cell.add(1, 0));
                break;
            case '|':
                cells.add(cell.add(0, -1));
                cells.add(cell.add(0, 1));
                break;
            case 'F':
                cells.add(cell.add(1, 0));
                cells.add(cell.add(0, 1));
                break;
            case '7':
                cells.add(cell.add(-1, 0));
                cells.add(cell.add(0, 1));
                break;
            case 'L':
                cells.add(cell.add(0, -1));
                cells.add(cell.add(1, 0));
                break;
            case 'J':
                cells.add(cell.add(0, -1));
                cells.add(cell.add(-1, 0));
                break;
        }

        return cells.stream().filter(CharMatrix.Cell::isValid).toList();
    }

    private static void deduce(CharMatrix charMatrix) {
        boolean changed;
        do {
            changed = false;
            for (CharMatrix.Cell cell : charMatrix) {
                if (cell.get() == '.') {
                    changed |= deduceOne(cell);
                }
            }
        } while (changed);
    }

    private static boolean deduceOne(CharMatrix.Cell cell) {
        StringBuilder sb = determineValidOptions(cell);
        if (sb.length() == 1) {
            cell.set(sb.charAt(0));
            return true;
        }
        return false;
    }

    private static StringBuilder determineValidOptions(CharMatrix.Cell cell) {
        ConnectionStatus up = determineStatus(cell, 0, -1, "|7F");
        ConnectionStatus down = determineStatus(cell, 0, 1, "|LJ");
        ConnectionStatus left = determineStatus(cell, -1, 0, "-LF");
        ConnectionStatus right = determineStatus(cell, 1, 0, "-7J");
        StringBuilder sb = new StringBuilder();
        if (left != ConnectionStatus.WRONG_PIECE && right != ConnectionStatus.WRONG_PIECE &&
                up != ConnectionStatus.CONNECTING_PIECE && down != ConnectionStatus.CONNECTING_PIECE) {
            sb.append('-');
        }
        if (up != ConnectionStatus.WRONG_PIECE && down != ConnectionStatus.WRONG_PIECE &&
                left != ConnectionStatus.CONNECTING_PIECE && right != ConnectionStatus.CONNECTING_PIECE) {
            sb.append('|');
        }
        if (right != ConnectionStatus.WRONG_PIECE && down != ConnectionStatus.WRONG_PIECE &&
                left != ConnectionStatus.CONNECTING_PIECE && up != ConnectionStatus.CONNECTING_PIECE) {
            sb.append('F');
        }
        if (left != ConnectionStatus.WRONG_PIECE && down != ConnectionStatus.WRONG_PIECE &&
                right != ConnectionStatus.CONNECTING_PIECE && up != ConnectionStatus.CONNECTING_PIECE) {
            sb.append('7');
        }
        if (up != ConnectionStatus.WRONG_PIECE && right != ConnectionStatus.WRONG_PIECE &&
                down != ConnectionStatus.CONNECTING_PIECE && left != ConnectionStatus.CONNECTING_PIECE) {
            sb.append('L');
        }
        if (left != ConnectionStatus.WRONG_PIECE && up != ConnectionStatus.WRONG_PIECE &&
                right != ConnectionStatus.CONNECTING_PIECE && down != ConnectionStatus.CONNECTING_PIECE) {
            sb.append('J');
        }
        return sb;
    }

    enum ConnectionStatus {
        CONNECTING_PIECE, WRONG_PIECE, EMPTY
    }

    private static ConnectionStatus determineStatus(CharMatrix.Cell cell, int dx, int dy, String connectingPieces) {
        CharMatrix.Cell cell1 = cell.add(dx, dy);
        char c = cell1.getUnbounded();
        if (c == '.') {
            return ConnectionStatus.EMPTY;
        }
        return connectingPieces.contains(String.valueOf(c)) ? ConnectionStatus.CONNECTING_PIECE : ConnectionStatus.WRONG_PIECE;
    }
}
