// --- Day 6: Obscured Airfield ---
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("2026/day6/input.txt"));

    Map<Integer, Set<Integer>> grid = new HashMap<>();
    Set<Integer> uniqueLights = new HashSet<>();
    lines.stream().map(line -> line.split("-")).map(InstructionManual::from).forEach(im -> {
        uniqueLights.add(im.fromID);
        uniqueLights.addAll(im.toIDs);

        var storedIdsForFromId = grid.getOrDefault(im.fromID, new HashSet<>());
        storedIdsForFromId.addAll(im.toIDs);
        grid.put(im.fromID, storedIdsForFromId);

        // Let's update the other direction
        for (Integer toID : im.toIDs) {
            var storedIdsForToID = grid.getOrDefault(toID, new HashSet<>());
            storedIdsForToID.add(im.fromID);
            grid.put(toID, storedIdsForToID);
        }
    });
    IO.println("Number of lights: " + uniqueLights.size());
    // Each light is connected to the orthogonally (not diagonally) adjacent lights by wires.
    // Here I assume there is no gap in the grid
    IO.println("Grid size: " + Math.sqrt(uniqueLights.size()));

    // We know each light, and it's connection, so the algorithm could be:
    // Until we have only one light (middle), repeat:
    // Find all the lights with 4 connections, remove everything else, update connection count (deduct removed lights)
    for (Map.Entry<Integer, Set<Integer>> entry : grid.entrySet()) {
        IO.println("Light " + entry.getKey() + " has " + entry.getValue().size() + " connections");
    }

    while (grid.size() != 1) {
        // Let's remove edges (2 connections)
        Set<Integer> lightsToRemove = new HashSet<>();
        for (Map.Entry<Integer, Set<Integer>> entry : grid.entrySet()) {
            IO.println("Light " + entry.getKey() + " has " + entry.getValue().size() + " connections");
            if (entry.getValue().size() == 2 || entry.getValue().size() == 3) {
                lightsToRemove.add(entry.getKey());
            }
        }

        // Remove lights from the grid
        for (Integer id : lightsToRemove) {
            grid.values().forEach(ids -> ids.removeIf(value -> value.equals(id)));
            grid.remove(id);
        }
    }

    IO.println("Day6, part1 = " + grid); // 256
}

record InstructionManual(int fromID, Set<Integer> toIDs) {

    public static InstructionManual from(String[] im) {
        String[] ids = im[1].split(",");
        return new InstructionManual(Integer.parseInt(im[0]), Arrays.stream(ids).map(Integer::parseInt).collect(Collectors.toSet()));
    }
}