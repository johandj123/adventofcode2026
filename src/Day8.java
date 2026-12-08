import lib.InputUtil;

import java.io.IOException;
import java.util.List;

public class Day8 {
    public static void main(String[] args) throws IOException {
        List<String> input = InputUtil.readAsLines("input8.txt").stream()
                .map(s -> s.substring(s.indexOf(':') + 1))
                .map(String::trim)
                .toList();
        String seed = input.get(0);
        int passStart = Integer.parseInt(input.get(1));
        int passLength = Integer.parseInt(input.get(2));
        first(seed, passStart, passLength);
    }

    private static void first(String seed, int passStart, int passLength) {
        String pass = seed;
        int n = 1;
        while (pass.length() < (passStart + passLength)) {
            String part = pass.substring(n - 1, n - 1 + n);
            StringBuilder sb = new StringBuilder(part);
            pass = pass + sb.reverse();
            n++;
        }
        System.out.println(pass.substring(passStart - 1, passStart + passLength - 1));
    }
}
