// --- Day 1: Dusty Shed ---
void main() throws IOException {
    List<String> lines = Files.readAllLines(Path.of("2026/day1/input.txt"));
    Map<Long, Integer> idCounts = new HashMap<>();
    lines.stream()
            .map(Long::parseLong)
            .forEach(id -> {
                Integer currentCount = idCounts.getOrDefault(id, 0);
                currentCount++;
                idCounts.put(id, currentCount);
            });
    var threeMostCommon = idCounts.entrySet().stream()
            .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())) // Sort by count, reverse
            .limit(3) // Get the first 3
            .map(Map.Entry::getKey) // We just need the IDs
            .toList();
    IO.println("Part1: " + threeMostCommon.get(0) * threeMostCommon.get(1) * threeMostCommon.get(2));  // 125968030

    // Part 2
    var threeLeastCommon = idCounts.entrySet().stream()
            .sorted(Map.Entry.comparingByValue()) // Sort by count
            .limit(3) // Get the first 3
            .map(Map.Entry::getKey) // We just need the IDs
            .toList();
    IO.println("Part2: " + threeLeastCommon.get(0) * threeLeastCommon.get(1) * threeLeastCommon.get(2));  // 40129375
}
