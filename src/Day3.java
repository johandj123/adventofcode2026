import lib.CharMatrix;
import lib.InputUtil;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class Day3 {
    static void main() throws IOException {
        CharMatrix input = new CharMatrix(InputUtil.readAsString("input3.txt"));
        first(input);

        Set<Set<CharMatrix.Cell>> results = new HashSet<>();
        for (int y1 = 0; y1 < input.getHeight(); y1++) {
            for (int x1 = 0; x1 < input.getWidth(); x1++) {
                for (int y2 = 0; y2 < input.getHeight(); y2++) {
                    for (int x2 = x1 + 1; x2 < input.getWidth(); x2++) {
                        int dx = x2 - x1;
                        int dy = y2 - y1;
                        int x3 = x1 - dy;
                        int y3 = y1 + dx;
                        int x4 = x3 + dx;
                        int y4 = y3 + dy;
                        if (input.getUnbounded(x1, y1) == '#' && input.getUnbounded(x2, y2) == '#' &&
                                input.getUnbounded(x3, y3) == '#' && input.getUnbounded(x4, y4) == '#') {
                            results.add(Set.of(
                                    input.new Cell(x1, y1),
                                    input.new Cell(x2, y2),
                                    input.new Cell(x3, y3),
                                    input.new Cell(x4, y4)
                            ));
                        }
                    }
                }
            }
        }
        System.out.println(results.size());
    }

    private static void first(CharMatrix input) {
        int squares = 0;
        for (int y1 = 0; y1 < input.getHeight(); y1++) {
            for (int y2 = y1 + 1; y2 < input.getHeight(); y2++) {
                for (int x1 = 0; x1 < input.getWidth(); x1++) {
                    for (int x2 = x1 + 1; x2 < input.getWidth(); x2++) {
                        if (input.get(x1, y1) == '#' && input.get(x1, y2) == '#' && input.get(x2, y1) == '#' && input.get(x2, y2) == '#' && (y2 - y1) == (x2 - x1)) {
                            squares++;
                        }
                    }
                }
            }
        }
        System.out.println(squares);
    }
}
