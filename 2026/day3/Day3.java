// --- Day 3: Foggy Forest ---
void main() throws IOException {
    var grid = Files.readAllLines(Path.of("2026/day3/input.txt"));
//    var grid = Files.readAllLines(Path.of("2026/day3/input_small_1.txt"));
    char treeSign = '#';
    var numberOfSquares = 0L;
    for (int row = 0; row < grid.size(); row++) {
        char[] charsInLine = grid.get(row).toCharArray();
        for (int columnLeft = 0; columnLeft < charsInLine.length; columnLeft++) {
            // if it's '#', let's try to find another '#' until end of line,
            // if it's another '#', that means it can be a square top side,
            // so let's test the bottom side (since we know the length of the side)
            if (charsInLine[columnLeft] == treeSign) {
                for (int columnRight = columnLeft + 1; columnRight < charsInLine.length; columnRight++) {
                    if (charsInLine[columnRight] == treeSign) {
                        IO.println("Found a potentional line at row: " + row + ", column: " + columnLeft + "-" + columnRight);
                        var squareLength = columnRight - columnLeft;
                        if (grid.size() > row + squareLength) {
                            String bottomRow = grid.get(row + squareLength);
                            if (bottomRow.charAt(columnLeft) == treeSign && bottomRow.charAt(columnRight) == treeSign) {
                                numberOfSquares++;
                            }
                        }
                    }
                }
            }
        }
    }

    IO.println("Day3, part1 = " + numberOfSquares); // 267
}

