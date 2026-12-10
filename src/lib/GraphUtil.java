package lib;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class GraphUtil {
    private GraphUtil() {
    }

    public static <T> Set<T> reachable(T start, Function<T, Iterable<T>> neighbours) {
        List<T> startList = List.of(start);
        Set<T> seen = new HashSet<>(startList);
        Deque<T> todo = new ArrayDeque<>(startList);
        while (!todo.isEmpty()) {
            T node = todo.remove();
            for (T nextNode : neighbours.apply(node)) {
                if (seen.add(nextNode)) {
                    todo.add(nextNode);
                }
            }
        }
        return seen;
    }

    public static <T> void visitReachable(T start, Function<T, Iterable<T>> neighbours, Consumer<T> callback) {
        List<T> startList = List.of(start);
        Set<T> seen = new HashSet<>(startList);
        Deque<T> todo = new ArrayDeque<>(startList);
        callback.accept(start);
        while (!todo.isEmpty()) {
            T node = todo.remove();
            for (T nextNode : neighbours.apply(node)) {
                if (seen.add(nextNode)) {
                    callback.accept(nextNode);
                    todo.add(nextNode);
                }
            }
        }
    }

    public static <T> int breadthFirstSearch(T start, Function<T, Iterable<T>> neighbours, Predicate<T> endPredicate) {
        Set<T> explored = new HashSet<>();
        Set<T> current = new HashSet<>(List.of(start));
        int counter = 0;
        while (!current.isEmpty()) {
            if (current.stream().anyMatch(endPredicate)) {
                return counter;
            }
            explored.addAll(current);
            Set<T> next = new HashSet<>();
            for (T node : current) {
                for (T nextNode : neighbours.apply(node)) {
                    if (!explored.contains(nextNode)) {
                        next.add(nextNode);
                    }
                }
            }
            counter++;
            current = next;
        }
        throw new IllegalStateException("End not found");
    }

    public static <T> int breadthFirstSearch(T start, Function<T, Iterable<T>> neighbours) {
        Set<T> explored = new HashSet<>();
        Set<T> current = new HashSet<>(List.of(start));
        int counter = 0;
        while (!current.isEmpty()) {
            explored.addAll(current);
            Set<T> next = new HashSet<>();
            for (T node : current) {
                for (T nextNode : neighbours.apply(node)) {
                    if (!explored.contains(nextNode)) {
                        next.add(nextNode);
                    }
                }
            }
            counter++;
            current = next;
        }
        return counter - 1;
    }

    public static <T> Set<T> breadthFirstSearch(T start, Function<T, Iterable<T>> neighbours, int steps) {
        Set<T> explored = new HashSet<>();
        Set<T> current = new HashSet<>(List.of(start));
        int counter = 0;
        while (counter < steps) {
            explored.addAll(current);
            Set<T> next = new HashSet<>();
            for (T node : current) {
                for (T nextNode : neighbours.apply(node)) {
                    if (!explored.contains(nextNode)) {
                        next.add(nextNode);
                    }
                }
            }
            counter++;
            current = next;
        }
        explored.addAll(current);
        return explored;
    }

    public static <T> Map<T, Integer> breadthFirstSearchDistances(T start, Function<T, Iterable<T>> neighbours) {
        Set<T> current = new HashSet<>(List.of(start));
        Map<T, Integer> distances = new HashMap<>();
        int counter = 0;
        while (!current.isEmpty()) {
            for (T t : current) {
                distances.put(t, counter);
            }
            Set<T> next = new HashSet<>();
            for (T node : current) {
                for (T nextNode : neighbours.apply(node)) {
                    if (!distances.containsKey(nextNode)) {
                        next.add(nextNode);
                    }
                }
            }
            counter++;
            current = next;
        }
        return distances;
    }

    public static <T extends Comparable<T>> int astar(T start, Function<T, Iterable<T>> neighbours, Function<T, Integer> heuristic, Predicate<T> endPredicate) {
        Map<T, Integer> gScore = new HashMap<>();
        gScore.put(start, 0);
        Map<T, Integer> fScore = new HashMap<>();
        fScore.put(start, heuristic.apply(start));
        Comparator<T> comparator = new Comparator<T>() {
            @Override
            public int compare(T o1, T o2) {
                int f1 = fScore.getOrDefault(o1, Integer.MAX_VALUE);
                int f2 = fScore.getOrDefault(o2, Integer.MAX_VALUE);
                int compare = Integer.compare(f1, f2);
                if (compare != 0) {
                    return compare;
                }
                return o1.compareTo(o2);
            }
        };
        Set<T> openSet = new TreeSet<>(comparator);
        openSet.add(start);
        while (!openSet.isEmpty()) {
            T current = openSet.iterator().next();
            if (endPredicate.test(current)) {
                return gScore.get(current);
            }
            openSet.remove(current);
            for (T next : neighbours.apply(current)) {
                int tentativeGScore = gScore.getOrDefault(current, Integer.MAX_VALUE - 1) + 1;
                if (tentativeGScore < gScore.getOrDefault(next, Integer.MAX_VALUE)) {
                    gScore.put(next, tentativeGScore);
                    openSet.remove(next);
                    fScore.put(next, tentativeGScore + heuristic.apply(next));
                    openSet.add(next);
                }
            }
        }
        throw new IllegalStateException("End node not found");
    }

    public static <T> List<Set<T>> components(Collection<T> nodes, Function<T, Iterable<T>> neighbours) {
        Set<T> todo = new HashSet<>(nodes);
        List<Set<T>> result = new ArrayList<>();
        while (!todo.isEmpty()) {
            T node = todo.iterator().next();
            Set<T> component = reachable(node, neighbours);
            result.add(component);
            todo.removeAll(component);
        }
        return result;
    }

    public static <T extends Comparable<T>> int dijkstra(T start, Function<T, Map<T, Integer>> neighbours, Predicate<T> endPredicate) {
        Map<T, Integer> distances = new HashMap<>();
        SortedSet<DijkstraNodeDistance<T>> queue = new TreeSet<>(List.of(new DijkstraNodeDistance<T>(0, start)));
        while (!queue.isEmpty()) {
            DijkstraNodeDistance<T> current = queue.first();
            queue.remove(current);
            if (endPredicate.test(current.getNode())) {
                return current.getDistance();
            }
            for (Map.Entry<T, Integer> entry : neighbours.apply(current.getNode()).entrySet()) {
                T next = entry.getKey();
                int distance = current.getDistance() + entry.getValue();
                Integer oldDistance = distances.get(next);
                if (oldDistance == null || distance < oldDistance) {
                    if (oldDistance != null) {
                        queue.remove(new DijkstraNodeDistance<>(oldDistance, next));
                    }
                    queue.add(new DijkstraNodeDistance<>(distance, next));
                    distances.put(next, distance);
                }
            }
        }
        throw new IllegalStateException("End node not found");
    }

    private static class DijkstraNodeDistance<T extends Comparable<T>> implements Comparable<DijkstraNodeDistance<T>> {
        private final int distance;
        private final T node;

        public DijkstraNodeDistance(int distance, T node) {
            Objects.requireNonNull(node);
            this.distance = distance;
            this.node = node;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            DijkstraNodeDistance<?> that = (DijkstraNodeDistance<?>) o;
            return distance == that.distance && node.equals(that.node);
        }

        @Override
        public int hashCode() {
            return Objects.hash(distance, node);
        }

        @Override
        public int compareTo(DijkstraNodeDistance<T> o) {
            if (distance < o.distance) {
                return -1;
            }
            if (distance > o.distance) {
                return 1;
            }
            return node.compareTo(o.node);
        }

        public int getDistance() {
            return distance;
        }

        public T getNode() {
            return node;
        }
    }

}
