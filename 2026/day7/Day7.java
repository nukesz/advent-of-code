import java.util.HashMap;

// --- Day 7: Lava Flows --- 
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("input.txt"));
    var volcano = new HashMap<String, LocationInstruction>();
    lines.stream().map(LocationInstruction::from).forEach(li -> {
        volcano.put(li.location, li);
    });

    IO.println("Day7, part1: " + walk(volcano, volcano.get("SHOVEL").instruction)); // 10495,13511

    // Deque<LocationInstruction> stack = new ArrayDeque<>();
    // stack.push(volcano.get("SHOVEL"));
    // while (!stack.isEmpty()) {
    // var top = stack.pop();
    // switch (top.instruction) {
    // case BetweenInstruction bi -> {
    // IO.println("Between instruction, calculate A and B");
    // stack.push(volcano.get(bi.locationA));
    // stack.push(volcano.get(bi.locationB));
    // }
    // case DiffInstruction di -> {
    // IO.println("From instruction, calculate from dist");
    // stack.push(volcano.get(di.fromLocation));
    // // stack.push(volcano.get(diff.diff));
    // }
    // case AtInstruction ai -> {
    // IO.println("Reached: " + ai.coordinate + " should bubble up!");
    // }
    // }
    // }
}

private Coordinate walk(Map<String, LocationInstruction> volcano, Instruction instr) {
    switch (instr) {
        case BetweenInstruction bi -> {
            var a = walk(volcano, volcano.get(bi.locationA).instruction);
            var b = walk(volcano, volcano.get(bi.locationB).instruction);
            return new Coordinate((a.x + b.x) / 2, (a.y + b.y) / 2);
        }
        case DiffInstruction di -> {
            var from = walk(volcano, volcano.get(di.fromLocation).instruction);
            return new Coordinate(from.x + di.diff.x, from.y + di.diff.y);
        }
        case AtInstruction ai -> {
            return ai.coordinate;
        }
    }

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
