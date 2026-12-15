// --- Day 5: Rhythmic Factory ---
void main() throws IOException {
    var lines = Files.readAllLines(Path.of("2026/day5/input.txt"));
    List<Button> buttons = Arrays.stream(lines.getFirst().split(" "))
            .map(Button::new)
            .toList();
    IO.println("Buttons: " + buttons);
    var result = 0;
    Node root = new Node(new Button(""), null, new ArrayList<>(), 0);
    buildTree(buttons, root);
    IO.println("Day5, part1 = " + result);
}

private void buildTree(List<Button> buttons, Node parentNode) {
    for (Button button : buttons) {
        List<Node> leafs = new ArrayList<>();
        Node node = new Node(button, parentNode, leafs, parentNode.level + 1);
        parentNode.leafs.add(node);
        if (node.level < 3) {
            buildTree(buttons, node);
        }
        IO.println(node.getPath());
    }
}

record Button(String text) {
    @Override
    public String toString() {
        return text;
    }
}

record Node(Button button, Node parent, List<Node> leafs, int level) {

    public String getPath() {
        if (parent == null) {
            return button.toString();
        }
        return parent.getPath() + button;
    }
}