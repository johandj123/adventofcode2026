import lib.Counter;
import lib.InputUtil;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class Day2 {
    public static final String WAYPOINTS = "roygbv";

    private record CharacterAndPosition(char c, int pos) {}

    public static void main(String[] args) throws IOException {
        String program = InputUtil.readAsString("input2.txt");
        first(program);
        second(program);
    }

    private static void second(String program) {
        Counter<Character> counter = new Counter<>();
        for (int i = 0; i < program.length(); i++) {
            counter.inc(program.charAt(i));
        }
        int pos = 0;
        while (true) {
            List<Character> options = counter.entrySet().stream()
                    .filter(e -> e.getValue() > 0)
                    .map(Map.Entry::getKey)
                    .toList();
            if (options.isEmpty()) break;
            int currentPos = pos;
            CharacterAndPosition next = options.stream()
                    .map(c -> new CharacterAndPosition(c, moveAhead(c, currentPos)))
                    .max(Comparator.comparing(cp -> cp.pos)).orElseThrow();
            pos = next.pos();
            counter.dec(next.c());
        }
        System.out.println(pos);
    }

    private static void first(String program) {
        int pos = 0;
        for (int i = 0; i < program.length(); i++) {
            char c = program.charAt(i);
            pos = moveAhead(c, pos);
        }
        System.out.println(pos);
    }

    private static int moveAhead(char c, int pos) {
        pos++;
        while (waypoint(pos) != c) pos++;
        return pos;
    }

    private static char waypoint(int pos) {
        return WAYPOINTS.charAt(pos % WAYPOINTS.length());
    }
}
