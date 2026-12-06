import lib.Direction;
import lib.Graph;
import lib.InputUtil;
import lib.Position;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Day6 {
    public static void main(String[] args) throws IOException {
        Graph<Integer> graph = readInput();
        List<Integer> corners = graph.getNodes().stream().filter(node -> graph.getNeighbours(node).size() == 2).toList();
        first(corners, graph);
        second(corners, graph);
    }

    private static void second(List<Integer> corners, Graph<Integer> graph) {
        int corner = corners.getFirst();
        List<Integer> two = new ArrayList<>(graph.getNeighbours(corner));
        List<List<Integer>> axises = new ArrayList<>();
        for (Integer second : two) {
            List<Integer> axis = new ArrayList<>(List.of(corner));
            Set<Integer> seen = new HashSet<>(List.of(corner));
            int current = second;
            while (true) {
                Integer next = graph.getNeighbours(current).stream()
                        .filter(node -> !seen.contains(node))
                        .filter(node -> graph.getNeighbours(node).size() == 3)
                        .findFirst()
                        .orElse(null);
                if (next == null) {
                    break;
                }
                seen.add(current);
                axis.add(next);
                current = next;
            }
            axises.add(axis);
        }

        // For my input no rotation or mirroring was neede here.
        // Delta manually determined so that 1,2,3 show the given coordinates and the last print is the answer
        Direction delta = new Direction(47 - 26, 30 - 3);
        System.out.println(findPosition(graph, axises, 1).add(delta));
        System.out.println(findPosition(graph, axises, 2).add(delta));
        System.out.println(findPosition(graph, axises, 3).add(delta));
        System.out.println(findPosition(graph, axises, 2026).add(delta));
    }

    private static Position findPosition(Graph<Integer> graph, List<List<Integer>> axises, int startNode) {
        return new Position(findCoordinate(graph, axises.get(0), startNode), findCoordinate(graph, axises.get(1), startNode));
    }

    private static int findCoordinate(Graph<Integer> graph, List<Integer> axis, int startNode) {
        Set<Integer> seen = new HashSet<>();
        Set<Integer> current = new HashSet<>(List.of(startNode));
        while (!current.isEmpty()) {
            for (int i = 0; i < axis.size(); i++) {
                if (current.contains(axis.get(i))) {
                    return i;
                }
            }
            Set<Integer> next = current.stream()
                    .flatMap(node -> graph.getNeighbours(node).stream())
                    .filter(node -> !seen.contains(node))
                    .collect(Collectors.toSet());
            seen.addAll(current);
            current = next;
        }
        throw new IllegalStateException("Coordinate not found");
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
