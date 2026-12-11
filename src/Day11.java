import lib.InputUtil;
import lib.Interval;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Day11 {
    public static void main(String[] args) throws IOException {
        List<String> input = InputUtil.readAsLines("input11.txt");
        first(input);
        second(input);
    }

    private static void first(List<String> input) {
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

    private static void second(List<String> input) {
        List<Interval> acc = new ArrayList<>(List.of(Interval.ofValue(2026L)));
        for (String s : input.reversed()) {
            List<Interval> next = new ArrayList<>();

            Interval conditionInterval = null;
            if (s.contains("if")) {
                String[] parts = s.split(" if ");
                s = parts[0];
                Interval conditionNotInterval = null;
                int index = parts[1].lastIndexOf(' ');
                long conditionValue = Long.parseLong(parts[1].substring(index).trim());
                if (parts[1].contains("<")) {
                    conditionInterval = new Interval(Long.MIN_VALUE, conditionValue);
                    conditionNotInterval = new Interval(conditionValue, Long.MAX_VALUE);
                } else if (parts[1].contains(">")) {
                    conditionInterval = new Interval(conditionValue + 1, Long.MAX_VALUE);
                    conditionNotInterval = new Interval(Long.MIN_VALUE, conditionValue + 1);
                }
                for (Interval interval : acc) {
                    Interval andInterval = Interval.and(interval, conditionNotInterval);
                    if (!andInterval.isEmpty()) {
                        next.add(andInterval);
                    }
                }
            }

            if (s.startsWith("acc = acc + ")) {
                long n = Long.parseLong(s.substring(12));
                for (Interval interval : acc) {
                    Interval beforeInterval = new Interval(interval.getStart() - n, interval.getLimit() - n);
                    Interval andInterval = conditionInterval == null ? beforeInterval : Interval.and(beforeInterval, conditionInterval);
                    if (!andInterval.isEmpty()) {
                        next.add(andInterval);
                    }
                }
            } else {
                String[] parts = s.split(" ");
                long n = Long.parseLong(parts[2]);
                for (Interval interval : acc) {
                    Interval beforeInterval = Interval.ofStartAndLength(n - (interval.getLimit() - 1), interval.getLength());
                    Interval andInterval = conditionInterval == null ? beforeInterval : Interval.and(beforeInterval, conditionInterval);
                    if (!andInterval.isEmpty()) {
                        next.add(andInterval);
                    }
                }
            }

            acc = Interval.simplifyDisjunction(next);
        }

        long count = acc.stream().mapToLong(Interval::getLength).sum();
        System.out.println(count);
    }
}
