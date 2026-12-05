import lib.InputUtil;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day5 {
    public static void main(String[] args) throws IOException {
        List<String> buttons = InputUtil.extract(InputUtil.readAsString("input5.txt"), "\\[[^\\]]+\\]").stream()
                .map(s -> s.substring(1, s.length() - 1))
                .toList();
        first(buttons);
        second(buttons);
    }

    private static void first(List<String> buttons) {
        Set<Integer> current = Set.of(0);
        for (int i = 0; i < 3; i++) {
            current = step(current, buttons);
        }
        System.out.println(current.stream().mapToInt(x -> x).sum());
    }

    private static void second(List<String> buttons) {
        Set<Integer> current = Set.of(0);
        while (true) {
            Set<Integer> next = step(current, buttons);
            if (next.size() == current.size()) {
                break;
            }
            current = next;
        }
        System.out.println(current.stream().mapToLong(x -> x).sum());
    }

    private static Set<Integer> step(Set<Integer> current, List<String> buttons) {
        Set<Integer> next = new HashSet<>();
        for (int current1 : current) {
            for (String button : buttons) {
                int next1 = move(current1, button);
                if (next1 <= 9999) {
                    next.add(next1);
                }
            }
        }
        return next;
    }

    private static int move(int current, String button) {
        char c1 = button.charAt(0);
        if (c1 >= '0' && c1 <= '9' && !button.contains("->")) {
            return Integer.parseInt(Integer.toString(current) + button);
        }
        if (c1 == '*') {
            return current * Integer.parseInt(button.substring(1));
        }
        if (c1 == '/') {
            return current / Integer.parseInt(button.substring(1));
        }
        if (button.contains("->")) {
            char c2 = button.charAt(button.length() - 1);
            return Integer.parseInt(Integer.toString(current).replace(c1, c2));
        }
        if ("oct".equals(button)) {
            return Integer.parseInt(Integer.toString(current, 8));
        }
        if ("bksp".equals(button)) {
            if (current >= 0 && current <= 9) {
                return 0;
            }
            String s = Integer.toString(current);
            return Integer.parseInt(s.substring(0, s.length() - 1));
        }
        throw new IllegalArgumentException();
    }
}
