// --- Day 4: Perilous Pier ---
void main() throws IOException {
    var barcodes = Files.readAllLines(Path.of("2026/day4/input.txt"));
//    var barcodes = List.of("rgbrgbrgbr", "?rv", "o??v???y");
    long totalNumberOfInstructions = barcodes.stream()
//            .map(String::toCharArray)
            .mapToLong(this::calculateInstructionsBruteForce)
            .peek(IO::println)
            .sum();
    IO.println("Day4, part1 = " + totalNumberOfInstructions); // 8078
    String joinedBarcode = String.join("", barcodes);
    IO.println("Day4, part2 = " + calculateInstructionsBruteForce(joinedBarcode)); // 1857
}

private int calculateInstructionsBruteForce(String barcode) {
    // Get all sub-string of barcode of a given length (i) instruction and see if all matches
    for (int i = 1; i < barcode.length(); i++) {
        var subs = getAllSubString(barcode, i);
        IO.println(i + " -> " + subs);
        var matches = doesAllSubStringMatches(subs);
        IO.println("All matches? " + matches);
        if (matches) {
            return i;
        }
    }
    return barcode.length();
}

private boolean doesAllSubStringMatches(List<String> subs) {
    for (int i = 0; i < subs.size(); i++) {
        String first = subs.get(i);
        // Not great, otherwise need to resolve "?" to avoid o??v???y -> [o?, ?v, ??, ?y]
        for (int j = i; j < subs.size(); j++) {
            String second = subs.get(j);
            var m = matches(first, second);
            if (!m) {
                IO.println("Don't match: " + first + " " + second);
                return false;
            }
        }
    }
    return true;
}

private List<String> getAllSubString(String word, int length) {
    var subs = new ArrayList<String>();
    var subString = new StringBuilder();
    for (int i = 0; i < word.length(); i++) {
        if (subString.length() == length) {
            subs.add(subString.toString());
            subString = new StringBuilder();
        }
        subString.append(word.charAt(i));
    }
    subs.add(subString.toString());
    return subs;
}

public boolean matches(String first, String second) {
    for (int i = 0; i < second.length(); i++) {
        if (first.charAt(i) != '?' && second.charAt(i) != '?' && second.charAt(i) != first.charAt(i)) {
            return false;
        }
    }
    return true;
}

/**
 * Optional solution O(n) for calculating the pattern (does not work :( )
 * */
private int calculateInstructions(char[] barcode) {
    // To produce `rgbrgbrgbr' the shortest instruction is `rgb`, length = 3
    // To produce `?rv` (? can be anything) the shortest is `vr`, length = 2
    // ??b????? -> Only 1 instruction is needed bbbbbbbb
    // ???      -> Only 1 instruction is needed, any color works
    // Need the total number of instructions

    // Algorithm:
    // Step one-by-one and keep track of the "pattern"
    // Lets say we start with "r" => Pattern is "r"
    // Next one is still "r" => Pattern is still "r"
    // Next one is a new "b" => Pattern changes to "rrb" and pattern size is 3
    // Continue with this, basically either the next char matches the pattern or we need to add to the pattern

    var pattern = new StringBuilder();
    var test = new StringBuilder();
    var charsUntilNow = new StringBuilder();

    for (char c : barcode) {
        charsUntilNow.append(c);
        if (pattern.isEmpty()) {
            pattern.append(c);
        } else {
            test.append(c);
            boolean matches = matches(test.toString(), pattern.toString());
            IO.println("Testing now: " + test + " with pattern: " + pattern + " matches " + matches );
            if (matches) {
                if (test.length() == pattern.length()) {
                    // We reached end of pattern
                    test = new StringBuilder();
                }
            } else {
                // Pattern does not match, needs to add new char to it and start again
                pattern = new StringBuilder(charsUntilNow);
                test = new StringBuilder();
            }
        }
        IO.println("Pattern is: " + pattern + " and test: " + test);
    }
    return pattern.length();
}