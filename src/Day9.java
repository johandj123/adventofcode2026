import lib.CharMatrix;
import lib.InputUtil;

import java.io.IOException;
import java.util.Map;

public class Day9 {
    private static Map<Character, Integer> PRINT_TIME = Map.of('|', 2, '-', 3, 'F', 5, '7', 7, 'L', 11, 'J', 13);

    public static void main(String[] args) throws IOException {
        CharMatrix charMatrix = new CharMatrix(InputUtil.readAsString("input9.txt"));
        deduce(charMatrix);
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

    private static void deduce(CharMatrix charMatrix) {
        boolean changed;
        do {
            changed = false;
            for (CharMatrix.Cell cell : charMatrix) {
                if (cell.get() == '.') {
                    changed |= deduceOne(cell, false);
                }
                if (cell.get() == '.') {
                    changed |= deduceOne(cell, true);
                }
            }
        } while (changed);
    }

    private static boolean deduceOne(CharMatrix.Cell cell, boolean allowEmpty) {
        boolean up = canconnect(cell, 0, -1, "|7F", allowEmpty);
        boolean down = canconnect(cell, 0, 1, "|LJ", allowEmpty);
        boolean left = canconnect(cell, -1, 0, "-LF", allowEmpty);
        boolean right = canconnect(cell, 1, 0, "-7J", allowEmpty);
        StringBuilder sb = new StringBuilder();
        if (left && right) {
            sb.append('-');
        }
        if (up && down) {
            sb.append('|');
        }
        if (right && down) {
            sb.append('F');
        }
        if (left && down) {
            sb.append('7');
        }
        if (up && right) {
            sb.append('L');
        }
        if (left && up) {
            sb.append('J');
        }
        if (sb.length() == 1) {
            cell.set(sb.charAt(0));
            return true;
        }
        return false;
    }

    private static boolean canconnect(CharMatrix.Cell cell, int dx, int dy, String s, boolean allowEmpty) {
        CharMatrix.Cell cell1 = cell.add(dx, dy);
        char c = cell1.getUnbounded();
        return (allowEmpty && c == '.') || s.contains(String.valueOf(c));
    }
}
