final static String pattern = "roygbv";
final static Map<String, Long> distances = new HashMap<>();

void main() {
    initDistances();
    var input = readInput();

    long part1 = getTraveled(input);
    IO.println(part1);

    long part2 = getTraveled(rearrangeForMaxLength(input));
    IO.println(part2);
}

private static void initDistances() {
    for (int i = 0; i < pattern.length(); ++i) {
        char c1 = pattern.charAt(i);
        for (int j = 0; j < pattern.length(); ++j) {
            char c2 = pattern.charAt(j);
            String key = "" + c1 + c2;
            String current = "" + c1;
            String next = "" + c2;
            distances.computeIfAbsent(key, k -> {
                int start = pattern.indexOf(current);
                int end = pattern.indexOf(next);
                if (start < end) {
                    return (long) end - start;
                } else if (start == end) {
                    return (long) pattern.length();
                } else {
                    return (long) pattern.length() - (start - end);
                }
            });
        }
    }
}

private static long getTraveled(String input) {
    String at = "r";
    int idx = 0;
    long traveled = 0L;
    for (; idx < input.length(); ++idx) {
        String next = input.substring(idx, idx + 1);
        traveled += distances.get(at + next);
        at = next;
    }
    return traveled;
}

private static String rearrangeForMaxLength(String input) {
    Map<Character, Integer> charCount = new HashMap<>();
    for (int i = 0; i < input.length(); ++i) {
        char c = input.charAt(i);
        charCount.compute(c, (_, v) -> v == null ? 1 : v + 1);
    }
    char at = 'r';
    StringBuilder sb = new StringBuilder();
    while (!charCount.isEmpty()) {
        String curr = ""+at;
        var options = distances.keySet().stream().filter(k -> k.startsWith(curr)).sorted((k1, k2) -> Long.compare(distances.get(k1), distances.get(k2))).toList().reversed();
        char next = '\0';
        for (int i = 0; i < options.size() && next == '\0'; ++i) {
            char candidate = options.get(i).charAt(1);
            if (charCount.containsKey(candidate)) {
                next = candidate;
            }
        }
        sb.repeat(next, charCount.get(next));
        charCount.remove(next);
        at = next;
    }
    return sb.toString();
}

String readInput() {
    try {
        return Files.readString(Paths.get("input02.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}