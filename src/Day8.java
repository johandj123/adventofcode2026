import lib.InputUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Day8 {

    public static final long BIG_NUMBER = 100000000000000L;

    public static void main(String[] args) throws IOException {
        List<String> input = InputUtil.readAsLines("input8.txt").stream()
                .map(s -> s.substring(s.indexOf(':') + 1))
                .map(String::trim)
                .toList();
        String seed = input.get(0);
        int passStart = Integer.parseInt(input.get(1));
        int passLength = Integer.parseInt(input.get(2));
        first(seed, passStart, passLength);
        second(seed, passStart, passLength);
    }

    private static void second(String seed, int passStart, int passLength) {
        List<Range> ranges = new ArrayList<>();
        long passSize = seed.length();
        long n = 1;
        while (passSize < passStart + passLength + BIG_NUMBER) {
            ranges.add(new Range(n - 1, passSize, n));
            passSize += n;
            n++;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = passStart; i < passStart + passLength; i++) {
            sb.append(charAt(i - 1 + BIG_NUMBER, seed, ranges));
        }
        System.out.println(sb);
    }

    private static char charAt(long index, String seed, List<Range> ranges) {
        while (index >= seed.length()) {
            Range range = findRange(index, ranges);
            index = range.mapToSource(index);
        }
        return seed.charAt((int) index);
    }

    private static Range findRange(long target, List<Range> ranges) {
        int left = 0;
        int right = ranges.size() - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            Range range = ranges.get(mid);
            if (range.inRange(target)) {
                return range;
            } else if (range.targetStart < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        throw new IllegalStateException("Range not found");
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

    static record Range(long sourceStart,long targetStart,long size) {
        boolean inRange(long index) {
            return targetStart <= index && index < targetStart + size;
        }

        long mapToSource(long target) {
            long index = target - targetStart;
            long reversedIndex = size - 1L - index;
            return sourceStart + reversedIndex;
        }
    }
}
