void main() {
    var input = readInput();

    IO.println(input.stream().mapToInt(Printer::shortestTo).sum());

    IO.println(SmartPrinter.shortestTo(String.join("", input)));
}

List<String> readInput() {
    try {
        return Files.readAllLines(Paths.get("input04.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}

static class Printer {
    static int shortestTo(String goal) {
        return new Printer(goal).findShortestInstruction().length();
    }

    private static final char[] COLORS = {'r', 'o', 'y', 'g', 'b', 'v'};
    private final String goal;

    private Printer(String goal) {
        this.goal = goal;
    }

    private String findShortestInstruction() {
        Queue<String> queue = new ArrayDeque<>();
        for (char c : COLORS) {
            queue.add(String.valueOf(c));
        }
        while (!queue.isEmpty()) {
            String instruction = queue.poll();
            int idx = findFirstMissmatchingIndex(instruction);
            if (-1 == idx) {
                return instruction;
            } else if (instruction.length() <= idx) {
                for (char c : COLORS) {
                    queue.add(instruction + c);
                }
            }
        }
        throw new RuntimeException("No solution found");
    }

    private int findFirstMissmatchingIndex(String instruction) {
        for (int i = 0; i < goal.length(); i++) {
            if (!isMatching(instruction.charAt(i % instruction.length()), goal.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    private boolean isMatching(char color, char code) {
        if (code == '?') {
            return true;
        }
        return color == code;
    }
}

static class SmartPrinter {
    static int shortestTo(String goal) {
        return new SmartPrinter(goal).findShortestInstructionLength();
    }

    private final String goal;

    private SmartPrinter(String goal) {
        this.goal = goal;
    }

    private int findShortestInstructionLength() {
        for (int length = 1; length <= goal.length(); ++length) {
            if (checkLength(length)) {
                return length;
            }
        }
        throw new RuntimeException("No solution found: " + goal);
    }

    boolean checkLength(int length) {
        for (int position = 0; position < length; ++position) {
            char acceptedColor = '?';
            int group = 0;
            while (group + position < goal.length()) {
                char color = goal.charAt(group + position);
                if (color != '?') {
                    if (acceptedColor == '?') {
                        acceptedColor = color;
                    } else if (acceptedColor != color) {
                        return false;
                    }
                }
                group += length;
            }
        }
        return true;
    }

}