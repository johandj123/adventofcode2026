import lib.InputUtil;
import lib.Position;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day7 {
    public static void main(String[] args) throws IOException {
        List<String> lines = InputUtil.readAsLines("input7.txt");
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
