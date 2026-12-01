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
    var firstThree = idCounts.entrySet().stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue())) // Sort by count
            .limit(3) // Get the first 3
            .map(Map.Entry::getKey) // We just need the IDs
            .toList();
    System.out.println("firstThree = " + firstThree);
    IO.println(firstThree.get(0) * firstThree.get(1) * firstThree.get(2));
    // Part1: 125968030
}
