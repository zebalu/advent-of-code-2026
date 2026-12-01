void main() {
    var sortedIds = getIdsSortedByEncounter();
    int part1 = productOfTop3(sortedIds);
    IO.println(part1);
    int part2 = productOfTop3(sortedIds.reversed());
    IO.println(part2);
}

List<String> readInput() {
    try {
        return Files.readAllLines(Path.of("input01.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}

List<Integer> getIdsSortedByEncounter() {
    var lines = readInput();
    var counterMap = new HashMap<String, Integer>();
    lines.forEach(line -> counterMap.compute(line, (_, v) -> v == null ? 1 : v + 1));
    return counterMap.entrySet().stream().sorted((a, b) -> Integer.compare(b.getValue(), a.getValue())).map(e -> Integer.parseInt(e.getKey())).toList();
}

int productOfTop3(List<Integer> sortedIds) {
    return sortedIds.stream().limit(3).mapToInt(Integer::intValue).reduce(1, (a, b) -> a * b);
}