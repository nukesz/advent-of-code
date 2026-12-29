import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;

import java.util.Map.Entry;

// --- Day 7: Lava Flows --- 
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("input.txt"));
    var volcano = new HashMap<String, LocationInstruction>();
    var results = new HashMap<String, Coordinate>();
    HashMap<String, List<String>> references = new HashMap<String, List<String>>();
    lines.stream().map(LocationInstruction::from).forEach(li -> {
        volcano.put(li.location, li);
    });

    // IO.println("Day7, part1: " + walk("SHOVEL", results, volcano)); //
    // 10495,13511

    // IO.println("Day7, part2: " + walk("X", results, volcano));

    volcano.keySet().stream().forEach(location -> {
        // var result = walk(location, results, volcano);
        // IO.println(location + " -> " + result);
    });

    volcano.forEach((location, li) -> extracted(references, location, li));

    walkUp(results, references, volcano);

    // Part 2 algorith:
    // 1. Start from the locations "at", let's paint those
    // 2. Find all the instructions that references the #1
    // 3. Try to calculate the instruction (by calling walk), we might have optional
    // branches,
    // 4. When done, repeat from #2
    // 5. Repeat until there are no parent or we managed to find the coordinate for
    // X
    //

}

private void walkUp(Map<String, Coordinate> results,
        Map<String, List<String>> references,
        Map<String, LocationInstruction> volcano) {
    Set<String> toVisit = new HashSet<>();
    Set<String> alreadyVisited = new HashSet<>();
    volcano.entrySet()
            .stream()
            .filter(t -> t.getValue().instruction instanceof AtInstruction)
            .forEach(i -> toVisit.add(i.getKey()));

    // This does not work, because I'm still bubbling up the coordinates,
    // I need a solution where I am passing down..
    IO.println("Number of locations: " + volcano.keySet().size());
    int max = 0;
    while (!toVisit.isEmpty() && !results.containsKey("X") && max < 100) {
        max++;
        // toVisit.removeAll(alreadyVisited);
        IO.println(max + "; Number to visit: " + toVisit.size() + " already visited " + alreadyVisited.size()
                + " results " + results.size());
        // IO.println(toVisit);
        Set<String> toAdd = new HashSet<>();
        Set<String> toRemove = new HashSet<>();
        for (String location : toVisit) {
            // if (!alreadyVisited.contains(location)) {

            var result = walk(location, results, volcano);
            // IO.println("Result for " + location + " " + result);
            toRemove.remove(location);
            var refs = references.getOrDefault(location, new ArrayList<>());
            if (!refs.isEmpty() && result.isPresent()) { // Not much to do if the value is optional at the branch
                toAdd.addAll(refs);
            }

            if (result.isPresent()) {
                alreadyVisited.add(location);
            } else {
                IO.println("Result is empty!");
            }

            // }
        }
        toVisit.removeAll(toRemove);
        toVisit.addAll(toAdd);
    }

    for (Entry<String, Coordinate> entrySet : results.entrySet()) {
        var location = entrySet.getKey();
        var coordinate = entrySet.getValue();
        bubbleDown(results, references, volcano, location, coordinate);
    }

    IO.println("Day7, part 2 = Done " + results.get("X"));
    IO.println("Day7, part2: " + walk("X", results, volcano));

    // .forEach(i -> references.getOrDefault(i.getKey(), new
    // ArrayList<>()).forEach(parent -> {
    // var result = walk(parent, results, volcano);
    // var p2 = parent;
    // while (references.containsKey(p2)) {
    // var refs = references.getOrDefault(p2, new ArrayList<>());
    // }
    // }));
}

private void bubbleDown(Map<String, Coordinate> results, Map<String, List<String>> references,
        Map<String, LocationInstruction> volcano, String location, Coordinate coordinate) {
    IO.println("Bubble down: " + location + " results " + results.size());
    var i = volcano.get(location);

    switch (i.instruction) {
        case BetweenInstruction bi -> {
            var a = bi.locationA;
            var b = bi.locationB;

            // Parent is between A and B
            if (!results.containsKey(a) && results.containsKey(b)) {
                var bCoordinate = results.get(b);
                var c = new Coordinate(coordinate.x - bCoordinate.x, coordinate.y - bCoordinate.y);
                results.put(a, c);
                bubbleDown(results, references, volcano, a, c);
            } else if (results.containsKey(a) && !results.containsKey(b)) {
                var aCoordinate = results.get(a);
                var c = new Coordinate(coordinate.x - aCoordinate.x, coordinate.y - aCoordinate.y);
                results.put(b, c);
                bubbleDown(results, references, volcano, b, c);
            } else if (!results.containsKey(a) && !results.containsKey(b)) {
                IO.println("I cannot calculate, both unknown");
            }

        }
        case DiffInstruction di -> {
            // From does not have result, let's update that
            if (!results.containsKey(di.fromLocation)) {
                var c = new Coordinate(coordinate.x - di.diff.x, coordinate.y - di.diff.y);
                results.put(di.fromLocation, c);
                bubbleDown(results, references, volcano, di.fromLocation, c);
            }
        }
        case AtInstruction ai -> {
            // Nothing to do
        }
    }
}

private void extracted(HashMap<String, List<String>> references, String location, LocationInstruction li) {
    switch (li.instruction) {
        case BetweenInstruction bi -> {
            var refsA = references.getOrDefault(bi.locationA, new ArrayList<>());
            refsA.add(location);
            references.put(bi.locationA, refsA);
            var refsB = references.getOrDefault(bi.locationB, new ArrayList<>());
            refsB.add(location);
            references.put(bi.locationB, refsB);
        }
        case DiffInstruction di -> {
            var refs = references.getOrDefault(di.fromLocation, new ArrayList<>());
            refs.add(location);
            references.put(di.fromLocation, refs);
        }
        case AtInstruction ai -> {
            // No child
        }
    }
}

private Optional<Coordinate> walk(String location, Map<String, Coordinate> results,
        Map<String, LocationInstruction> volcano) {
    // if (results.containsKey(location)) {
    // return Optional.of(results.get(location));
    // }
    var instr = volcano.get(location).instruction;
    Optional<Coordinate> coordinate = switch (instr) {
        case BetweenInstruction bi -> {
            if (!volcano.containsKey(bi.locationA) || !volcano.containsKey(bi.locationB)) {
                yield Optional.empty();
            }
            var optA = walk(bi.locationA, results, volcano);
            var optB = walk(bi.locationB, results, volcano);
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
            var fromOpt = walk(di.fromLocation, results, volcano);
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
