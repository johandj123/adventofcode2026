import lib.InputUtil;

import java.io.IOException;
import java.util.List;

public class Day4 {
    public static void main(String[] args) throws IOException {
        List<String> input = InputUtil.readAsLines("input4.txt");
        first(input);
        second(input);
    }

    private static void first(List<String> input) {
        int sum = input.stream().mapToInt(Day4::reprintable).sum();
        System.out.println(sum);
    }

    private static void second(List<String> input) {
        String all = String.join("", input);
        System.out.println(reprintable(all));
    }

    private static boolean reprintable(String s, int count) {
        char[] ins = new char[count];
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '?') {
                continue;
            }
            if (ins[i % ins.length] == 0) {
                ins[i % ins.length] = c;
            } else if (ins[i % ins.length] != c) {
                return false;
            }
        }
        return true;
    }

    private static int reprintable(String s) {
        for (int i = 1; i <= s.length(); i++) {
            if (reprintable(s, i)) {
                return i;
            }
        }
        throw new RuntimeException();
    }
}
