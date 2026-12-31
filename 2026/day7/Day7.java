import java.util.List;
// --- Day 7: Lava Flows ---

void main() throws IOException {
    var lines = Files.readAllLines(Path.of("2026/day7/input.txt"));
    IO.println("Number of lines: " + lines.size());

    var system = new LinearSystem();
    var equations = new ArrayList<LocationInstruction>();
    var variables = new HashSet<String>();

    lines.stream().map(LocationInstruction::from).forEach(li -> {
        String location = li.location;
        variables.add(location + "x");
        variables.add(location + "y");
        switch (li.instruction) {
            case AtInstruction(Coordinate(int x, int y)) -> {
            }
            case BetweenInstruction(String a, String b) -> {
                variables.add(a + "x");
                variables.add(a + "y");
                variables.add(b + "x");
                variables.add(b + "y");
            }
            case DiffInstruction diffInstruction -> {
                variables.add(diffInstruction.fromLocation + "x");
                variables.add(diffInstruction.fromLocation + "y");
            }
        }
        equations.add(li);
    });
    system.addVariables(variables.stream().toList());

    // AtInstruction:   Ax = x
    //                  Ay = y
    // Diff:       Ax - Bx = Diff.x
    // Diff:       Ay - By = Diff.y
    // Between:   (Ax + Bx) / 2 - Between.x = 0
    // Between:   (Ay + By) / 2 - Between.y = 0
    for (LocationInstruction equation : equations) {
        var location = equation.location;
        switch (equation.instruction) {
            case AtInstruction(Coordinate(int x, int y)) -> {
                system.equation().term(location + "x", 1).equals(x);
                system.equation().term(location + "y", 1).equals(y);
            }
            case BetweenInstruction(String a, String b) -> {
                system.equation().term(a + "x", 0.5).term(b + "x", 0.5).term(location + "x", -1).equals(0);
                system.equation().term(a + "y", 0.5).term(b + "y", 0.5).term(location + "y", -1).equals(0);
            }
            case DiffInstruction diffInstruction -> {
                system.equation().term(location + "x", 1).term(diffInstruction.fromLocation + "x", -1).equals(diffInstruction.diff.x);
                system.equation().term(location + "y", 1).term(diffInstruction.fromLocation + "y", -1).equals(diffInstruction.diff.y);
            }
        }
    }

    var solution = system.solveRref();
    System.out.printf(
            "consistent=%s, rank=%d/%d, freeVars=%d%n",
            solution.consistent(),
            solution.rank(),
            system.variableCount(),
            solution.freeVariables().size()
    );
    solution.values().forEach((name, value) -> System.out.printf("%s = %.6f%n", name, value));

    IO.println("Day7, Part1: " + solution.values().get("SHOVELx")); // 10495
    IO.println("Day7, Part1: " + solution.values().get("SHOVELy")); // 13511

    IO.println("Day7, Part2: " + solution.values().get("Xx")); // 14259
    IO.println("Day7, Part2: " + solution.values().get("Xy")); // 14236
}

record Coordinate(int x, int y) {
}

record Diff(int x, int y) {
}

sealed interface Instruction permits AtInstruction, BetweenInstruction, DiffInstruction {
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
