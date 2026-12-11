import lib.InputUtil;

import java.io.IOException;
import java.util.List;

public class Day11 {
    public static void main(String[] args) throws IOException {
        List<String> input = InputUtil.readAsLines("input11.txt");
        long acc = 2026;
        for (String s : input) {
            if (s.contains("if")) {
                String[] parts = s.split(" if ");
                s = parts[0];
                int index = parts[1].lastIndexOf(' ');
                long n = Long.parseLong(parts[1].substring(index).trim());
                if ((parts[1].contains("<") && acc >= n) || (parts[1].contains(">") && acc <= n)) {
                    continue;
                }
            }
            if (s.startsWith("acc = acc + ")) {
                long n = Long.parseLong(s.substring(12));
                acc = acc + n;
            } else {
                String[] parts = s.split(" ");
                long n = Long.parseLong(parts[2]);
                acc = n - acc;
            }
        }
        System.out.println(acc);
    }
}
