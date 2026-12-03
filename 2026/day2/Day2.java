// --- Day 2: Fulminating Farmland ---
void main() throws IOException {
    List<String> lines = Files.readAllLines(Path.of("2026/day2/input.txt"));
    String program = lines.getFirst();

//    String program = "groovyyoyo";
    IO.println(program);
    // Waypoints are repeating the colors ...
    // roygbvroygbvroygbvroygbv...
    // 6 colors: red (r), orange (o), yellow (y), green (g), blue (b), and violet (v)

    // We start at the first red
    // Each instruction of the program will jump between 1 (next color in order) or 6 (to the same color)
    long distance = 0;
    Color position = Color.R;
    for (Character c : program.toCharArray()) {
        Color waypoint = Color.valueOf(String.valueOf(c).toUpperCase());
        distance += position.distance(waypoint);
        position = waypoint;
    }
    System.out.println("Part1 = " + distance); // 3492

    // -- Part 2 --
    // Rearrange the instructor to maximize the distance
    // We know the number of colors
    //
    // Algorithm:
    // 1. Continue on the same color as we can, that gives as distance of 6
    // 2. If we run out of that, find the next color (previous by ordinal) Color.values[curr.ordinal() - 1] or [5] if curr.ordinal is 0
    //    Add the distance between the previous and the new color and continue as we did in step 1
    Map<Color, Integer> colorCount = new HashMap<>();
    for (Character c : program.toCharArray()) {
        Color waypoint = Color.valueOf(String.valueOf(c).toUpperCase());
        Integer count = colorCount.getOrDefault(waypoint, 0);
        colorCount.put(waypoint, ++count);
    }

    List<Color> colorToTest = List.of(Color.R, Color.V, Color.B, Color.G, Color.Y, Color.O);
    Color previous = null;
    int distancePart2 = 0;
    for (Color current : colorToTest) {
        IO.println("Current is : " + current);
        Integer count = colorCount.getOrDefault(current, 0);
        // Calculate distance between current and previous (if there is any previous)
        if (previous != null && count > 0) {
            count--;
            colorCount.put(current, count);
            distancePart2 += previous.distance(current);
            previous = current;
        }
        // Count how many we have from the same color as current
        while (count > 0) {
            count--;
            colorCount.put(current, count);
            distancePart2 += current.distance(current);
            previous = current;
        }
    }

    IO.println("Part2 = " + distancePart2); // 5749
}

enum Color {
    R, O, Y, G, B, V;

    int distance(Color other) {
        // Y (2) - R (0) => 2
        // R (0) - R (0) => 6
        // B (4) - R (0) => 4
        // R (0) - B (4) => -4 + 6 => 2
        // O (1) - R (0) =>
        if (other.ordinal() <= this.ordinal()) {
            return other.ordinal() - this.ordinal() + 6;
        } else {
            return other.ordinal() - this.ordinal();
        }
    }
}