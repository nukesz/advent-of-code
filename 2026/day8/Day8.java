import java.util.List;

//--- Day 8: Word Pass ---
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("2026/day8/input.txt"));
//    var lines = Files.readAllLines(Path.of("2026/day8/input_small.txt"));
    IO.println(lines);
    var seed = lines.getFirst().split(": ")[1];
    var passwordStart = Integer.parseInt(lines.get(1).split(": ")[1]);
    var passwordLength = Integer.parseInt(lines.getLast().split(": ")[1]);

    List<Character> letters = new ArrayList<>();
    for (char c : seed.toCharArray()) {
        letters.add(c);
    }

    int step = 1;
    while (letters.size() < passwordStart + passwordLength) {
        for (int i = 2 * step; i > step; i--) {
            letters.add(letters.get(i - 2));
        }
        step++;
    }
//    System.out.println(letters);

    int passwordStartIndex = passwordStart - 1;
    var password = letters.subList(passwordStartIndex, passwordStartIndex + passwordLength);
    var pb = new StringBuilder();
    for (Character c : password) {
        pb.append(c);
    }
    System.out.println("Day8, part1 = " + pb);
}