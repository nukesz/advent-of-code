import java.util.List;
// --- Day 7: Lava Flows ---

void main() throws IOException {
    var lines = Files.readAllLines(Path.of("2026/day7/input.txt"));
    var volcano = new HashMap<String, List<LocationInstruction>>();
    var results = new HashMap<String, Coordinate>();
    IO.println("Number of lines: " + lines.size());
    lines.stream().map(LocationInstruction::from).forEach(li -> {
        String location = li.location;
        List<LocationInstruction> instructions = volcano.getOrDefault(location, new CopyOnWriteArrayList<>());
        instructions.add(li);
        if (li.instruction instanceof DiffInstruction di) {
            List<LocationInstruction> other = volcano.getOrDefault(di.fromLocation, new CopyOnWriteArrayList<>());
            other.add(new LocationInstruction(di.fromLocation, di.reverse(location)));
            volcano.put(di.fromLocation, other);
        }
        if (li.instruction instanceof BetweenInstruction(String locationA, String locationB)) {
            List<LocationInstruction> other = volcano.getOrDefault(locationA, new CopyOnWriteArrayList<>());
            other.add(new LocationInstruction(locationA, new DiffOfTwoUpInstruction(location, locationB)));
            volcano.put(locationA, other);

            List<LocationInstruction> otherB = volcano.getOrDefault(locationB, new CopyOnWriteArrayList<>());
            otherB.add(new LocationInstruction(locationB, new DiffOfTwoDownInstruction(location, locationA)));
            volcano.put(locationB, otherB);

            // createDiffLinks(location, locationA, locationB, volcano);
        }
        volcano.put(location, instructions);
    });

//     IO.println("Day7, part1: " + walk("SHOVEL", results, volcano, visitedInstructions)); //
    // 10495,13511

    volcano.forEach((key, value) -> {
        for (LocationInstruction locationInstruction : value) {
            if (locationInstruction.instruction instanceof AtInstruction(Coordinate coordinate)) {
                results.put(key, coordinate);
            }
        }
    });


    // Part 2 algorithm:
    // 1. Get the know locations (those are "AtInstruction" first)
    // 2. Go through all instructions starting from those
    // 3. In each round, go through all the BetweenInstruction and see if we know 2 out 3 location, so we can sort out all 3.
    // 4. Repeat from Step 1

    IO.println("Locations in volcano: " + volcano.size());
    IO.println("Locations in results: " + results.size());

    var previousSize = -1;
    var iteration = 0;

    while (previousSize != results.size()) {
        previousSize = results.size();
        Set<String> knownLocations = new HashSet<>(results.keySet());
        for (String location : knownLocations) {
            calculateNextLocation(location, volcano, results);
        }
        calculateCoordinateBasedOnBetweenInstructions(volcano, results);

        IO.println("Iteration " + iteration + ": " + results.size() + " known locations");
        iteration++;
    }
    IO.println("SHOVEL = " + results.get("SHOVEL"));
    IO.println("X = " + results.get("X"));
}

private void calculateNextLocation(String location, Map<String, List<LocationInstruction>> volcano,
                                   Map<String, Coordinate> results) {
    var instructions = volcano.get(location);
    if (instructions == null) {
        return;
    }
    var locationCoordinate = results.get(location);
    if (locationCoordinate == null) {
        throw new IllegalArgumentException("This should be known!");
    }
    for (LocationInstruction instr : instructions) {
        switch (instr.instruction) {
            case BetweenInstruction bi -> {
                String locationA = bi.locationA;
                String locationB = bi.locationB;
                Coordinate coordinateA = results.get(locationA);
                Coordinate coordinateB = results.get(locationB);
                // locationCoordinate.x = (coordinateA.x + coordinateB.x) / 2
                // locationCoordinate.y = (coordinateA.y + coordinateB.y) / 2
                if (coordinateA == null && coordinateB != null) {
                    var cA = new Coordinate(locationCoordinate.x * 2 - coordinateB.x, locationCoordinate.y * 2 - coordinateB.y);
                    results.put(locationA, cA);
                }
                if (coordinateA != null && coordinateB == null) {
                    var cB = new Coordinate(locationCoordinate.x * 2 - coordinateA.x, locationCoordinate.y * 2 - coordinateA.y);
                    results.put(locationB, cB);
                }
                // tryToSolveBetween(results, location, locationA, locationB, volcano);
            }
            case DiffInstruction di -> {
                // It's - instead of + because we are going revers
                results.put(di.fromLocation, new Coordinate(locationCoordinate.x - di.diff.x, locationCoordinate.y - di.diff.y));
            }
            case AtInstruction ai -> {
                // Nothing to calculate
            }
            case DiffOfTwoUpInstruction(String between, String locationB) -> {
                tryToSolveBetween(results, between, location, locationB, volcano);
            }
            case DiffOfTwoDownInstruction(String between, String locationA) -> {
                tryToSolveBetween(results, between, locationA, location, volcano);
            }
        }
    }

}

private void tryToSolveBetween(Map<String, Coordinate> results, String betweenLocation, String locationA, String locationB,
                               Map<String, List<LocationInstruction>> volcano) {
    Coordinate between = results.get(betweenLocation);
    Coordinate a = results.get(locationA);
    Coordinate b = results.get(locationB);
    if (between == null && a != null && b != null) {
        IO.println("Coordinate Between can be calculated");
        results.put(betweenLocation, new Coordinate((a.x + b.x) / 2, (a.y + b.y) / 2));
    }
    if (between != null && a == null && b != null) {
        IO.println("Coordinate A can be calculated");
        results.put(locationA, new Coordinate(between.x * 2 - b.x, between.y * 2 - b.y));
    }
    if (between != null && a != null && b == null) {
        IO.println("Coordinate B can be calculated");
        results.put(locationB, new Coordinate(between.x * 2 - a.x, between.y * 2 - a.y));
    }
    createDiffLinks(betweenLocation, locationA, locationB, volcano, results);
}

private void calculateCoordinateBasedOnBetweenInstructions(Map<String, List<LocationInstruction>> volcano, Map<String, Coordinate> results) {
    volcano.forEach((location, value) -> {
        for (LocationInstruction locationInstruction : value) {
            if (locationInstruction.instruction instanceof BetweenInstruction(
                    String locationA, String locationB
            )) {
                tryToSolveBetween(results, location, locationA, locationB, volcano);
            }
            if (locationInstruction.instruction instanceof DiffOfTwoUpInstruction(
                    String between, String locationB
            )) {
                tryToSolveBetween(results, between, location, locationB, volcano);
            }
            if (locationInstruction.instruction instanceof DiffOfTwoDownInstruction(
                    String between, String locationA
            )) {
                tryToSolveBetween(results, between, locationA, location, volcano);
            }
        }
    });
}

private void createDiffLinks(
        String between,
        String locationA,
        String locationB,
        Map<String, List<LocationInstruction>> volcano,
        Map<String, Coordinate> results) {

    Coordinate mid = results.get(between);
    Coordinate a = results.get(locationA);
    Coordinate b = results.get(locationB);

    Diff diff;

    if (mid != null && a != null) {
        diff = new Diff(a.x() - mid.x(), a.y() - mid.y());
    } else if (mid != null && b != null) {
        diff = new Diff(mid.x() - b.x(), mid.y() - b.y());
    } else {
        return;
    }

    // A <-> mid
    addDiffPair(volcano, locationA, between, diff);

    // B <-> mid (opposite direction)
    addDiffPair(volcano, locationB, between,
            new Diff(-diff.x(), -diff.y()));
}

private void addDiffPair(
        Map<String, List<LocationInstruction>> volcano,
        String from,
        String to,
        Diff diff) {

    addDiffIfMissing(volcano, from, to, diff);
    addDiffIfMissing(volcano, to, from,
            new Diff(-diff.x(), -diff.y()));
}

private void addDiffIfMissing(
        Map<String, List<LocationInstruction>> volcano,
        String from,
        String to,
        Diff diff) {

    List<LocationInstruction> instructions =
            volcano.computeIfAbsent(from, k -> new CopyOnWriteArrayList<>());

    var instruction = new LocationInstruction(
            from, new DiffInstruction(to, diff));

    if (!instructions.contains(instruction)) {
        instructions.add(instruction);
    }
}

record Coordinate(int x, int y) {
}

record Diff(int x, int y) {
}

sealed interface Instruction permits AtInstruction, BetweenInstruction, DiffInstruction, DiffOfTwoDownInstruction, DiffOfTwoUpInstruction {
}

record BetweenInstruction(String locationA, String locationB) implements Instruction {
}

record DiffOfTwoUpInstruction(String between, String locationB) implements Instruction {
}

record DiffOfTwoDownInstruction(String between, String locationA) implements Instruction {
}

record AtInstruction(Coordinate coordinate) implements Instruction {
}

record DiffInstruction(String fromLocation, Diff diff) implements Instruction {
    public DiffInstruction reverse(String fromLocation) {
        return new DiffInstruction(fromLocation, new Diff(-diff.x, -diff.y));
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
