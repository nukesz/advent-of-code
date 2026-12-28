// --- Day 7: Lava Flows --- 
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("input.txt"));
    lines.stream().map(line -> {
        var li = LocationInstruction.from(line);
        return li;
    });
    IO.println(lines);

}

// enum Instruction {
// BETWEEN,
// AT,
// DIFF
// }

record Coordinate(int x, int y) {
    // public static Coordinate from(String val) {
    // var coordinates =
    //
    // }
}

record Diff(int x, int y) {
}

interface Instruction {
}

static class BetweenInstruction implements Instruction {
    BetweenInstruction(String locationA, String locationB) {
    }
}

static class AtInstruction implements Instruction {
    AtInstruction(Coordinate coordinate) {
    }
}

static class DiffInstruction implements Instruction {
    DiffInstruction(String fromLocation, Diff diff) {
    }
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
