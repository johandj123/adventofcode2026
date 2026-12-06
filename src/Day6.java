import lib.Graph;
import lib.InputUtil;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Day6 {
    public static void main(String[] args) throws IOException {
        Graph<Integer> graph = readInput();
        List<Integer> corners = graph.getNodes().stream().filter(node -> graph.getNeighbours(node).size() == 2).toList();
        first(corners, graph);
    }

    private static void first(List<Integer> corners, Graph<Integer> graph) {
        Set<Integer> seen = new HashSet<>();
        Set<Integer> current = new HashSet<>(corners);
        while (current.size() > 1) {
            Set<Integer> next = current.stream()
                    .flatMap(node -> graph.getNeighbours(node).stream())
                    .filter(node -> !seen.contains(node))
                    .collect(Collectors.toSet());
            seen.addAll(current);
            current = next;
        }
        System.out.println(current.iterator().next());
    }

    private static Graph<Integer> readInput() throws IOException {
        List<String> lines = InputUtil.readAsLines("input6.txt");
        Graph<Integer> graph = new Graph<>();
        for (String line : lines) {
            List<Integer> integers = InputUtil.extractPositiveIntegers(line);
            for (int i = 1; i < integers.size(); i++) {
                graph.addLinkBidirectional(integers.getFirst(), integers.get(i));
            }
        }
        return graph;
    }
}
