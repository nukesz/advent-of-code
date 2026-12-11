// --- Day 3: Foggy Forest ---
void main() throws IOException {
    var grid = Files.readAllLines(Path.of("2026/day3/input.txt"));
//    runPart1(grid);
    runPart2(grid);
}

private void runPart2(List<String> grid) {
    char treeSign = '#';
    var numberOfSquares = 0L;
    for (int row = 0; row < grid.size(); row++) {
        char[] charsInLine = grid.get(row).toCharArray();
        for (int columnLeft = 0; columnLeft < charsInLine.length; columnLeft++) {
            if (charsInLine[columnLeft] == treeSign) {
                for (int rowRight = row; rowRight < charsInLine.length; rowRight++) {
                    char[] charsInRowRight = grid.get(rowRight).toCharArray();
                    for (int columnRight = columnLeft + 1; columnRight < charsInRowRight.length; columnRight++) {
                        if (charsInRowRight[columnRight] == treeSign) {
                            var line = new Line(new Point(row, columnLeft), new Point(rowRight, columnRight));
                            Line bottomLeft = line.rotate90OverA();
                            Line bottomRight = line.rotate90OverB();
                            if (bottomRight.containsTrees(grid) && bottomLeft.containsTrees(grid)) {
                                IO.println("Found a square, top: " + line + ", left: " + bottomLeft + ", right: " + bottomRight);
                                numberOfSquares++;
                            }
                        }
                    }
                }
            }
        }
    }

    IO.println("Day3, part 2 = " + numberOfSquares); // 893
}

record Point(int x, int y) { }

record Line(Point a, Point b) {
    Line rotate90OverA() {
        return new Line(a, new Point(a.x + (b.y - a.y),a.y - (b.x - a.x)));
    }
    Line rotate90OverB() {
        return new Line(b, new Point(b.x + (b.y - a.y),b.y - (b.x - a.x)));
    }

    boolean isOnGrid(List<String> grid) {
        int size = grid.size();
        return size > a.x && size > a.y && size > b.x && size > b.y && a.x >= 0 && a.y >= 0 && b.x >= 0 && b.y >= 0;
    }

    boolean containsTrees(List<String> grid) {
        boolean onGrid = isOnGrid(grid);
        if (!onGrid) {
            return false;
        }
        return grid.get(a.x).charAt(a.y) == '#' && grid.get(b.x).charAt(b.y) == '#';
    }
}

private void runPart1(List<String> grid) {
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
                        IO.println("Found a potential line at row: " + row + ", column: " + columnLeft + "-" + columnRight);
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
