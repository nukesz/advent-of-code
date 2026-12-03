// --- Day 2: Fulminating Farmland ---
void main() throws IOException {
    List<String> lines = Files.readAllLines(Path.of("2026/day2/input.txt"));
    String program = lines.getFirst();

//    String program = "obbvb";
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