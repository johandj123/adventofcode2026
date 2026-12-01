import lib.CollectionUtil;
import lib.Counter;
import lib.InputUtil;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Day1 {
    public static void main(String[] args) throws IOException {
        List<Integer> input = InputUtil.readAsIntegers("input1.txt");
        Counter<Integer> hist = CollectionUtil.calculateHistogram(input);
        List<Integer> l1 = hist.entrySet().stream().sorted(Map.Entry.comparingByValue()).map(Map.Entry::getKey).toList();
        var l = l1.reversed();
        System.out.println(((long)l.get(0)) * ((long)l.get(1)) * ((long)l.get(2)));
        System.out.println(((long)l1.get(0)) * ((long)l1.get(1)) * ((long)l1.get(2)));
    }
}
