import lib.CharMatrix;
import lib.Direction;
import lib.GraphUtil;
import lib.InputUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Day10 {
	static void main() throws IOException {
		List<String> strings = InputUtil.readAsStringGroups("input10.txt");

		first(strings);
		second(strings);
	}

	private static void first(List<String> strings) {
		long result = 1L;
		for (String s : strings) {
			int steps = 0;
			CharMatrix charMatrix = new CharMatrix(s);
			List<CharMatrix.Cell> starts = charMatrix.stream().filter(c -> c.get() == '@').toList();
			for (CharMatrix.Cell start : starts) {
				steps += GraphUtil.breadthFirstSearch(start, n -> n.getNeighbours().stream().filter(c -> c.get() != '#').toList(), c -> c.get() == 'S');
			}
			result *= steps;
		}

		System.out.println(result);
	}

	private static void second(List<String> strings) {
		long result = 1L;
		for (String s : strings) {
			CharMatrix charMatrix = new CharMatrix(s);
			Map<CharMatrix.Cell, Integer> distanceMap = calculateDistanceMap(charMatrix.stream().filter(c -> c.get() == 'S').toList());
			List<CharMatrix.Cell> starts = charMatrix.stream().filter(c -> c.get() == '@').toList();
			Node startNode = new Node(starts);
			int steps = GraphUtil.astar(startNode, Node::getNeighbours, node -> node.heuristic(distanceMap), Node::isEnd);
			result *= steps;
		}

		System.out.println(result);
	}

	private static Map<CharMatrix.Cell, Integer> calculateDistanceMap(List<CharMatrix.Cell> shelters) {
		Map<CharMatrix.Cell, Integer> result = new HashMap<>();
		for (CharMatrix.Cell shelter : shelters) {
			result.putAll(GraphUtil.breadthFirstSearchDistances(shelter, n -> n.getNeighbours().stream().filter(c -> c.get() != '#').toList()));
		}
		return result;
	}

	static class Node implements Comparable<Node> {
		private final List<CharMatrix.Cell> cells;

		Node(List<CharMatrix.Cell> cells) {
			this.cells = cells;
		}

		public List<Node> getNeighbours() {
			List<Node> result = new ArrayList<>();
			for (Direction direction : Direction.DIRECTIONS) {
				List<CharMatrix.Cell> nextCells = new ArrayList<>();
				for (CharMatrix.Cell cell : cells) {
					CharMatrix.Cell nextCell = cell.add(direction);
					if (nextCell.get() == '#') {
						nextCells.add(cell);
					} else {
						nextCells.add(nextCell);
					}
				}
				if (!cells.equals(nextCells)) {
					result.add(new Node(nextCells));
				}
			}
			return result;
		}

		public int heuristic(Map<CharMatrix.Cell, Integer> distanceMap) {
			return cells.stream().mapToInt(distanceMap::get).max().orElseThrow();
		}

		public boolean isEnd() {
			return cells.stream().allMatch(c -> c.get() == 'S');
		}

		@Override
		public boolean equals(Object o) {
			if (o == null || getClass() != o.getClass()) return false;
			Node node = (Node) o;
			return Objects.equals(cells, node.cells);
		}

		@Override
		public int hashCode() {
			return Objects.hashCode(cells);
		}

		@Override
		public int compareTo(Node o) {
			for (int i = 0; i < cells.size(); i++) {
				int compare = cells.get(i).compareTo(o.cells.get(i));
				if (compare != 0) {
					return compare;
				}
			}
			return 0;
		}
	}
}
