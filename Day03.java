void main() {
    var input = readInput();
    IO.println(countSquares(input, false));
    IO.println(countSquares(input, true));
}

long countSquares(List<String> grid, boolean canTurn) {
    int maxLength = Math.min(grid.size(), grid.getFirst().length());
    long count = 0L;
    for (int l = 1; l < maxLength; l++) {
        int maxD = canTurn ? l : 1;
        for (int y = 0; y < grid.size() - l; y++) {
            for (int x = 0; x < grid.get(y).length() - l; x++) {
                for (int d = 0; d < maxD; d++) {
                    if (grid.get(y).charAt(x + d) == '#'
                            && grid.get(y + d).charAt(x + l) == '#'
                            && grid.get(y + l - d).charAt(x) == '#'
                            && grid.get(y + l).charAt(x + l - d) == '#') {
                        count++;
                    }
                }
            }
        }
    }
    return count;
}

List<String> readInput() {
    try {
        return Files.readAllLines(Paths.get("input03.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}
