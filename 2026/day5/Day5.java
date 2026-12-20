// --- Day 5: Rhythmic Factory ---
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("2026/day5/input.txt"));
//    var lines = Files.readAllLines(Path.of("2026/day5/input_small.txt"));
    List<Button> buttons = Arrays.stream(lines.getFirst().split(" "))
            .map(Button::new)
            .toList();
    IO.println("Buttons: " + buttons);
    Set<State> states = new HashSet<>();
    var uniqueScreenValues = new HashSet<Integer>();
    Button button = new Button("");
    Node root = new Node(button, null, List.of(), 0, new ArrayList<>(), 0);
    buildTree(buttons, root, uniqueScreenValues, states);
    var result = 0L;
    for (Integer uniqueScreenValue : uniqueScreenValues) {
        result += uniqueScreenValue;
    }
//    IO.println("Day5, part1 = " + result); // 22118
    IO.println("Day5, part2 = " + result); // 35332647 for the small, 43595896 for the big

}

private void buildTree(List<Button> buttons,
                       Node root,
                       Set<Integer> uniqueScreenValues,
                       Set<State> states) {

    Deque<Node> stack = new ArrayDeque<>();
    stack.push(root);

    while (!stack.isEmpty()) {
        Node parentNode = stack.pop();

        for (Button button : buttons) {
            List<Button> path = new ArrayList<>(parentNode.path);
            path.add(button);

            int screenDisplay = getScreenDisplay(parentNode, button);
            Node node = new Node(
                    button,
                    parentNode,
                    path,
                    screenDisplay,
                    new ArrayList<>(),
                    parentNode.level + 1
            );

            parentNode.leafs.add(node);

            uniqueScreenValues.add(screenDisplay);

            State e = new State(screenDisplay, button);
            boolean uniquePath = states.add(e);

//            IO.println("State: " + e +
//                    " should we explore? " + uniquePath +
//                    " Level: " + node.level);

            if (uniquePath) {
                stack.push(node);
            }
        }
    }
}

private int getScreenDisplay(Node parentNode, Button button) {
    return button.pressSafely(parentNode.screenValue);
}

record State(int screen, Button button) {}

record Button(String text) {
    @Override
    public String toString() {
        return text;
    }

    public int pressSafely(int screen) {
        int newValue = press(screen);
        return safety(screen, newValue);
    }

    public int press(int screen) {
        // Remove [ ] around
        String s = text.substring(1, text.length() - 1);
        if (s.contains("*")) {
            return screen * Integer.parseInt(s.substring(1));
        } else if (s.contains("/")) {
            return screen / Integer.parseInt(s.substring(1));
        } else if (s.contains("->")) {
            String screenText = String.valueOf(screen);
            String[] ab = s.split("->");
            String newScreenValue = screenText.replace(ab[0], ab[1]);
            return Integer.parseInt(newScreenValue);
        } else if (s.equals("oct")) {
            String octValue = Integer.toString(screen, 8);
            return Integer.parseInt(octValue);
        } else if (s.equals("bksp")) {
            String screenText = String.valueOf(screen);
            if (screenText.isBlank() || screenText.length() == 1) {
                return 0;
            }
            return Integer.parseInt(screenText.substring(0, screenText.length() - 1));
        } else {
            // It's just a number, append it
            return Integer.parseInt(screen + s);
        }
    }

    private int safety(int oldValue, int newValue) {
        return String.valueOf(newValue).length() > 4 ? oldValue : newValue;
    }
}

record Node(Button button, Node parent, List<Button> path, int screenValue, List<Node> leafs, int level) { }