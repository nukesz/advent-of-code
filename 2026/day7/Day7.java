import java.util.HashMap;

// --- Day 7: Lava Flows --- 
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("input.txt"));
    var volcano = new HashMap<String, LocationInstruction>();
    var results = new HashMap<String, Coordinate>();
    lines.stream().map(LocationInstruction::from).forEach(li -> {
        volcano.put(li.location, li);
    });

    IO.println("Day7, part1: " + walk("SHOVEL", results, volcano, volcano.get("SHOVEL").instruction)); // 10495,13511

    IO.println("Day7, part2: " + walk("X", results, volcano, volcano.get("X").instruction));

    volcano.keySet().stream().forEach(location -> {
        var result = walk(location, results, volcano, volcano.get(location).instruction);
        IO.println(location + " -> " + result);
    });

}

private Optional<Coordinate> walk(String location, Map<String, Coordinate> results,
        Map<String, LocationInstruction> volcano, Instruction instr) {
    if (results.containsKey(location)) {
        return Optional.of(results.get(location));
    }
    Optional<Coordinate> coordinate = switch (instr) {
        case BetweenInstruction bi -> {
            if (!volcano.containsKey(bi.locationA) || !volcano.containsKey(bi.locationB)) {
                yield Optional.empty();
            }
            var optA = walk(location, results, volcano, volcano.get(bi.locationA).instruction);
            var optB = walk(location, results, volcano, volcano.get(bi.locationB).instruction);
            if (optA.isEmpty() || optB.isEmpty()) {
                yield Optional.empty();
            }
            var a = optA.get();
            var b = optB.get();
            yield Optional.of(new Coordinate((a.x + b.x) / 2, (a.y + b.y) / 2));
        }
        case DiffInstruction di -> {
            if (!volcano.containsKey(di.fromLocation)) {
                yield Optional.empty();
            }
            var fromOpt = walk(location, results, volcano, volcano.get(di.fromLocation).instruction);
            yield fromOpt.map(from -> new Coordinate(from.x + di.diff.x, from.y + di.diff.y));
        }
        case AtInstruction ai -> {
            yield Optional.of(ai.coordinate);
        }
    };

    coordinate.ifPresent(c -> {
        results.put(location, c);
    });

    return coordinate;

}

record Coordinate(int x, int y) {
}

record Diff(int x, int y) {
}

sealed interface Instruction permits BetweenInstruction, AtInstruction, DiffInstruction {
}

record BetweenInstruction(String locationA, String locationB) implements Instruction {
}

record AtInstruction(Coordinate coordinate) implements Instruction {
}

record DiffInstruction(String fromLocation, Diff diff) implements Instruction {
}

record LocationInstruction(String location, Instruction instruction) {

    public static LocationInstruction from(String line) {
        if (line.contains(" is between ")) {
            var split = line.split(" is between ");
            var locations = split[1].split(" and ");
            return new LocationInstruction(split[0], new BetweenInstruction(locations[0], locations[1]));
        } else if (line.contains(" is at ")) {
            var split = line.split(" is at ");
            var coordinates = split[1].split(",");
            var coordinateA = Integer.parseInt(coordinates[0]);
            var coordinateB = Integer.parseInt(coordinates[1]);
            return new LocationInstruction(split[0], new AtInstruction(new Coordinate(coordinateA, coordinateB)));
        } else {
            // is diff from coordinate
            var split = line.split(" is ");
            var diff = split[1].split(" from ");
            var vector = diff[0].split(",");
            var diffX = Integer.parseInt(vector[0]);
            var diffY = Integer.parseInt(vector[1]);
            var fromLocation = diff[1];
            return new LocationInstruction(split[0], new DiffInstruction(fromLocation, new Diff(diffX, diffY)));
        }
    }

}
