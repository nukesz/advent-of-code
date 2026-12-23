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
    var size = (int) Math.sqrt(uniqueLights.size());
    IO.println("Grid size: " + size);

    // We know each light, and it's connection, so the algorithm could be:
    // Until we have only one light (middle), repeat:
    // Find all the lights with 4 connections, remove everything else, update connection count (deduct removed lights)
    for (Map.Entry<Integer, Set<Integer>> entry : grid.entrySet()) {
        IO.println("Light " + entry.getKey() + " has " + entry.getValue().size() + " connections");
    }

//    runDay1(grid);
//    IO.println("Day6, part1 = " + grid); // 256

    var indices = new int[size][size];

    Map.Entry<Integer, Set<Integer>> corner = grid.entrySet()
            .stream()
            .filter(e -> e.getValue().size() == 2)
            .findFirst()
            .get();

    // Corner will be (0, 0)
    var cornerValue = corner.getKey();
    indices[0][0] = cornerValue;
    var neighbors = new ArrayList<>(corner.getValue());
    var up = neighbors.getFirst();
    var right = neighbors.getLast();
    indices[1][0] = up;
    indices[0][1] = right;

    removeConnection(grid, up, cornerValue);
    removeConnection(grid, right, cornerValue);

    var commonConnection = findCommonConnection(grid, up, right);
    indices[1][1] = commonConnection;

    removeConnection(grid, up, commonConnection);
    removeConnection(grid, right, commonConnection);

    right = commonConnection;

    int x = 2;
    while (true) {
        var oldUp = up;
        Set<Integer> upConnections = grid.get(up);
        if (upConnections.isEmpty()) {
            break;
        }
        up = upConnections.iterator().next();
        removeConnection(grid, up, oldUp);

        indices[x][0] = up;
        commonConnection = findCommonConnection(grid, up, right);
        indices[x][1] = commonConnection;

        removeConnection(grid, up, commonConnection);
        removeConnection(grid, right, commonConnection);

        right = commonConnection;
        x++;
        IO.println(Arrays.deepToString(indices));
    }

    // Found even an easier way, Let's just walk through
    for (int j = 2; j < size; j++) {
        for (int i = 0; i < size; i++) {
            IO.println("i = " + i + ", j = " + j);
//            IO.println(Arrays.toString(indices[i]));
            var prev = indices[i][j - 1];
            IO.println("Prev is: " + prev + " " + grid.get(prev));
            var next = grid.get(prev).iterator().next();// Each has only one neighbor
            indices[i][j] = next;
            if (i > 0) {
                // Connection below
                removeConnection(grid, indices[i - 1][j], next);
            }
            removeConnection(grid, prev, next);
            IO.println(Arrays.deepToString(indices));
        }
    }


    // The light with ID 1 goes at coordinates 47,30.
    // The light with ID 2 goes at coordinates 29,59.
    // The light with ID 3 goes at coordinates 56,35.

    IntStream.of(1, 2, 3, 2026).forEach(i -> {
        IO.println("Normalized coordinate for ID " + i + ": " + findNormalizedCoordinate(indices, i));
    });
    //  Normalized coordinate for ID 1: Coordinate[x=13, y=4]
    //  Normalized coordinate for ID 2: Coordinate[x=31, y=33]
    //  Normalized coordinate for ID 3: Coordinate[x=4, y=9]
    //  Normalized coordinate for ID 2026: Coordinate[x=24, y=31]

    // My coordinate is flipped on X (and Y is the same) because
    // Expected ID2.X < ID1.X < ID3.X
    // Mine     ID3.X < ID1.X < ID2.X

    // X: 24 is between ID1 (13) and ID2 (31). => ID1 + 11 => Flip => ID1 - 11 => 47 - 11 = 36
    // Y: 31 is between ID2 (33) and ID3 (9)   => ID2 - 2  (no flip) => 59 - 2 = 57

    // Solution for part2: 36,57
}

private Coordinate findNormalizedCoordinate(int[][] indices, int id) {
    for (int i = 0; i < indices.length; i++) {
        for (int j = 0; j < indices[i].length; j++) {
            if (indices[i][j] == id) {
                return new Coordinate(i, j);
            }
        }
    }
    return null;
}

record Coordinate(int x, int y) {}

private int findCommonConnection(Map<Integer, Set<Integer>> grid, int first, int other) {
    Set<Integer> firstConnections = new HashSet<>(grid.get(first));
    Set<Integer> otherConnections = new HashSet<>(grid.get(other));
    firstConnections.retainAll(otherConnections);
    return firstConnections.iterator().next(); // It should be only one
}

private void removeConnection(Map<Integer, Set<Integer>> grid, int first, int other) {
    grid.get(first).remove(other);
    grid.get(other).remove(first);
}

private void runDay1(Map<Integer, Set<Integer>> grid) {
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
}

record InstructionManual(int fromID, Set<Integer> toIDs) {

    public static InstructionManual from(String[] im) {
        String[] ids = im[1].split(",");
        return new InstructionManual(Integer.parseInt(im[0]), Arrays.stream(ids).map(Integer::parseInt).collect(Collectors.toSet()));
    }
}

// Part 2
// 4--9--2
// |  |  |
// 1--6--5
// |  |  |
// 3--8--7

// The light with ID 1 goes at coordinates 47,30.
// The light with ID 2 goes at coordinates 29,59.
// The light with ID 3 goes at coordinates 56,35.

// Step 1: Let's start with a corner, and say 3 is (0,0)
// X--X--X
// |  |  |
// X--X--X
// |  |  |
// 3--X--X

// Step 2: It has two connections, 1 up and 1 right, let's give one (0,1) the other (1,0)
// X--X--X
// |  |  |
// 1--X--X
// |  |  |
// 3--8--X

// Step 3: They only have one common neighbor, that will be (1,1)
// X--X--X
// |  |  |
// 1--6--X
// |  |  |
// 3--8--X

// Step 4: (0, 1), and (1, 0) both have 1 neighbor left, those will be (0, 2) and (2, 0)
// 4--X--X
// |  |  |
// 1--6--X
// |  |  |
// 3--8--7

// Repeat Step 3 again
// 4--9--X
// |  |  |
// 1--6--6
// |  |  |
// 3--8--7

// Summary:
// Find a corner which as two lights connected (there are four, any of them is fine)
// 1. Continue on those lights connection (one up and one right)
// 2. Find the common neighbor for those lights (from Step 1)
// 3. Continue on those lights connection (one up and one right)

// Even bigger example
// A--B--C--D
// |  |  |  |
// E--F--G--H
// |  |  |  |
// I--J--K--L
// |  |  |  |
// M--N--O--P

// X--X--X--X
// |  |  |  |
// X--X--X--X
// |  |  |  |
// I--X--X--X
// |  |  |  |
// M--N--X--X

// X--X--X--X
// |  |  |  |
// X--X--X--X
// |  |  |  |
// I--J--X--X
// |  |  |  |
// M--N--X--X

// X--X--X--X
// |  |  |  |
// E--X--X--X
// |  |  |  |
// I--J--X--X
// |  |  |  |
// M--N--O--X

// X--X--X--X
// |  |  |  |
// E--F--X--X
// |  |  |  |
// I--J--K--X
// |  |  |  |
// M--N--O--X

// A--X--X--X
// |  |  |  |
// E--F--X--X
// |  |  |  |
// I--J--K--X
// |  |  |  |
// M--N--O--P

// A--B--X--X
// |  |  |  |
// E--F--X--X
// |  |  |  |
// I--J--K--L
// |  |  |  |
// M--N--O--P

// A--B--X--X
// |  |  |  |
// E--F--G--X
// |  |  |  |
// I--J--K--L
// |  |  |  |
// M--N--O--P
