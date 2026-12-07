import lib.BigRational;
import lib.InputUtil;
import lib.Position;
import lib.simplex.ConstraintType;
import lib.simplex.Simplex;
import lib.simplex.Solution;
import lib.simplex.VariableType;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day7 {
    public static void main(String[] args) throws IOException {
        List<String> lines = InputUtil.readAsLines("input7.txt");
        first(lines);
        second(lines);
    }

    private static void second(List<String> lines) {
        Solver solver = new Solver(lines);
        solver.solve();
        Position x = solver.getValue("X");
        System.out.println(x.x() + "," + x.y());
    }

    private static class Solver {
        Simplex simplex = new Simplex();
        Map<String, Integer> varMap = new HashMap<>();
        Solution solution = null;

        Solver(List<String> lines) {
            for (String line : lines) {
                int index = line.indexOf(" is ");
                String key = line.substring(0, index);
                String value = line.substring(index + 4);
                if (value.startsWith("at")) {
                    List<Integer> cc = InputUtil.extractPositiveIntegers(value);
                    simplex.addConstraint(ConstraintType.EQUAL, new BigRational(cc.get(0)));
                    simplex.addConstraintTerm(BigRational.ONE, variable(key + ".x"));
                    simplex.addConstraint(ConstraintType.EQUAL, new BigRational(cc.get(1)));
                    simplex.addConstraintTerm(BigRational.ONE, variable(key + ".y"));
                } else if (value.startsWith("between")) {
                    String[] parts = value.split(" ");
                    BigRational minusOneHalf = new BigRational(-1, 2);
                    simplex.addConstraint(ConstraintType.EQUAL, BigRational.ZERO);
                    simplex.addConstraintTerm(BigRational.ONE, variable(key + ".x"));
                    simplex.addConstraintTerm(minusOneHalf, variable(parts[1] + ".x"));
                    simplex.addConstraintTerm(minusOneHalf, variable(parts[3] + ".x"));
                    simplex.addConstraint(ConstraintType.EQUAL, BigRational.ZERO);
                    simplex.addConstraintTerm(BigRational.ONE, variable(key + ".y"));
                    simplex.addConstraintTerm(minusOneHalf, variable(parts[1] + ".y"));
                    simplex.addConstraintTerm(minusOneHalf, variable(parts[3] + ".y"));
                } else {
                    String ccs = value.substring(0, value.indexOf(' '));
                    String okey = value.substring(value.lastIndexOf(' ') + 1);
                    String[] parts = ccs.split(",");
                    simplex.addConstraint(ConstraintType.EQUAL, new BigRational(Integer.parseInt(parts[0])));
                    simplex.addConstraintTerm(BigRational.ONE, variable(key + ".x"));
                    simplex.addConstraintTerm(BigRational.MINUS_ONE, variable(okey + ".x"));
                    simplex.addConstraint(ConstraintType.EQUAL, new BigRational(Integer.parseInt(parts[1])));
                    simplex.addConstraintTerm(BigRational.ONE, variable(key + ".y"));
                    simplex.addConstraintTerm(BigRational.MINUS_ONE, variable(okey + ".y"));
                }
            }
        }

        int variable(String key) {
            return varMap.computeIfAbsent(key, k -> simplex.addVariable(VariableType.REAL_NONNEGATIVE, BigRational.ZERO));
        }

        void solve() {
            solution = simplex.solve();
        }

        Position getValue(String key) {
            BigRational[] values = solution.getVars();
            return new Position((int) values[variable(key + ".x")].longValue(), (int) values[variable(key + ".y")].longValue());
        }
    }

    private static void first(List<String> lines) {
        Map<String, String> map = new HashMap<>();
        for (String line : lines) {
            int index = line.indexOf(" is ");
            String key = line.substring(0, index);
            String value = line.substring(index + 4);
            map.put(key, value);
        }

        Position shovel = determinePosition(map, "SHOVEL");
        System.out.println(shovel.x() + "," + shovel.y());
    }

    private static Position determinePosition(Map<String, String> map, String key) {
        String value = map.get(key);
        if (value.startsWith("at")) {
            List<Integer> cc = InputUtil.extractPositiveIntegers(value);
            return new Position(cc.get(0), cc.get(1));
        }
        if (value.startsWith("between")) {
            String[] parts = value.split(" ");
            Position a = determinePosition(map, parts[1]);
            Position b = determinePosition(map, parts[3]);
            return new Position((a.x() + b.x()) / 2, (a.y() + b.y()) / 2);
        }
        String ccs = value.substring(0, value.indexOf(' '));
        String okey = value.substring(value.lastIndexOf(' ') + 1);
        Position a = determinePosition(map, okey);
        String[] parts = ccs.split(",");
        return a.add(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }
}
