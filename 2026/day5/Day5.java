// --- Day 5: Rhythmic Factory ---
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("2026/day5/input.txt"));
//    var lines = Files.readAllLines(Path.of("2026/day5/input_small.txt"));
    List<Button> buttons = Arrays.stream(lines.getFirst().split(" "))
            .map(Button::new)
            .toList();
    IO.println("Buttons: " + buttons);
    var uniqueScreenValues = new HashSet<Integer>();
    Node root = new Node(new Button(""), null, new ArrayList<>(), 0);
    buildTree(buttons, root, uniqueScreenValues);
    var result = 0;
    for (Integer uniqueScreenValue : uniqueScreenValues) {
        result += uniqueScreenValue;
    }
    IO.println("Day5, part1 = " + result); // 22118
}

private void buildTree(List<Button> buttons, Node parentNode, Set<Integer> uniqueScreenValues) {
    for (Button button : buttons) {
        List<Node> leafs = new ArrayList<>();
        Node node = new Node(button, parentNode, leafs, parentNode.level + 1);
        parentNode.leafs.add(node);
        if (node.level < 3) {
            buildTree(buttons, node, uniqueScreenValues);
        }
        List<Button> path = node.getPath();
        int screenDisplay = getScreenDisplay(path);
        IO.println(path + " -> " + screenDisplay);
        uniqueScreenValues.add(screenDisplay);
    }
}

private int getScreenDisplay(List<Button> buttons) {
    int screen = 0;
    for (Button button : buttons) {
        screen = button.press(screen);
    }
    return screen;
}

record Button(String text) {
    @Override
    public String toString() {
        return text;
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
            String newScreenValue = screenText.replaceAll(ab[0], ab[1]);
            return Integer.parseInt(newScreenValue);
        } else if (s.equals("oct")) {
            String octValue = Integer.toString(screen,8);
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
}

record Node(Button button, Node parent, List<Node> leafs, int level) {

    public List<Button> getPath() {
        if (parent == null) {
            return new ArrayList<>();
        }
        List<Button> path = parent.getPath();
        path.add(button);
        return path;
    }
}