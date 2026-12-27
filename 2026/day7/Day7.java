// --- Day 7: Lava Flows --- 
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("input.txt"));
    lines.stream().map(line -> {
        var li = LocationInstruction.from(line);
        return 1;
    });
    IO.println(lines);

}

enum Instruction {
    BETWEEN,
    AT,
    DIFF
}

record Coordinate(int x, int y) {
}

record LocationInstruction(String location) {

    public static LocationInstruction from(String line) {
        if (line.contains(" is between ")) {
            var split = line.split(" is between ");
            return new LocationInstruction(split[0]);
        } else if (line.contains(" is at ")) {
            var split = line.split(" is at ");
            return new LocationInstruction(split[0]);
        } else {
            // is diff from coordinate
            var split = line.split(" is ");
            return new LocationInstruction(split[0]);
        }
    }

}
