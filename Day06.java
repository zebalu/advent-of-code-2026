void main() {
    int[][] matrix = buildMatrix();

    IO.println(part1(matrix));

    IO.println(part2(matrix));
}

private int part1(int[][] matrix) {
    int height = matrix.length;
    int width = matrix[0].length;
    return matrix[height / 2][width / 2];
}

private Point part2(int[][] matrix) {
    var points = new TrackedPoints(
            findCoordinatesOf(1, matrix),
            findCoordinatesOf(2, matrix),
            findCoordinatesOf(3, matrix),
            findCoordinatesOf(2026, matrix),
            matrix[0].length,
            matrix.length
    );

    return orientPoints(points);
}

private int[][] buildMatrix() {
    var input = readInput();
    var graph = Graph.fromInput(input);
    int startCorner = graph.findAnyCorner();
    int second = graph.findFirstNeighbor(startCorner);

    List<Integer> firstRow = new ArrayList<>();
    firstRow.add(startCorner);
    firstRow.add(second);

    Set<Integer> seen = HashSet.newHashSet(graph.size());
    seen.add(startCorner);
    seen.add(second);

    int curr = second;
    while (graph.degree(curr) != 2) {
        curr = graph.findUnseenBorderNeighbor(curr, seen);
        firstRow.add(curr);
        seen.add(curr);
    }

    int width = firstRow.size();
    int height = graph.size() / width;
    int[][] matrix = new int[height][width];

    for (int x = 0; x < width; ++x) {
        matrix[0][x] = firstRow.get(x);
    }

    for (int y = 1; y < height; ++y) {
        for (int x = 0; x < width; ++x) {
            int next = graph.findOnlyUnseenNeighbor(matrix[y - 1][x], seen);
            matrix[y][x] = next;
            seen.add(next);
        }
    }

    return matrix;
}

Point orientPoints(TrackedPoints start) {
    var current = start;
    for (int i = 0; i < 4; ++i) {
        var result = current.getValid2026();
        if (result.isPresent()) {
            return result.get();
        }
        var flipped = current.flipVertical();
        result = flipped.getValid2026();
        if (result.isPresent()) {
            return result.get();
        }
        current = current.rotateRight();
    }
    throw new IllegalStateException("No valid orientation found");
}

Point findCoordinatesOf(int id, int[][] matrix) {
    for (int y = 0; y < matrix.length; ++y) {
        for (int x = 0; x < matrix[y].length; ++x) {
            if (matrix[y][x] == id) {
                return new Point(x, y);
            }
        }
    }
    throw new IllegalArgumentException("id: " + id + " not found");
}

List<String> readInput() {
    try {
        return Files.readAllLines(Path.of("input06.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}

static class Graph {
    Map<Integer, Set<Integer>> adjList = new HashMap<>();

    void addEdge(int u, int v) {
        adjList.computeIfAbsent(u, _ -> HashSet.newHashSet(4)).add(v);
        adjList.computeIfAbsent(v, _ -> HashSet.newHashSet(4)).add(u);
    }

    int size() {
        return adjList.size();
    }

    int degree(int u) {
        return adjList.get(u).size();
    }

    int findAnyCorner() {
        for (var entry : adjList.entrySet()) {
            if (entry.getValue().size() == 2) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("No corner found");
    }

    int findFirstNeighbor(int u) {
        return adjList.get(u).iterator().next();
    }

    int findUnseenBorderNeighbor(int u, Set<Integer> seen) {
        for (int n : adjList.get(u)) {
            if (!seen.contains(n) && degree(n) <= 3) {
                return n;
            }
        }
        throw new IllegalStateException("No unseen border neighbor for " + u);
    }

    int findOnlyUnseenNeighbor(int u, Set<Integer> seen) {
        for (int n : adjList.get(u)) {
            if (!seen.contains(n)) {
                return n;
            }
        }
        throw new IllegalStateException("No unseen neighbor for " + u);
    }

    static Graph fromInput(List<String> input) {
        var graph = new Graph();
        for (var line : input) {
            var parts = line.split("-");
            var u = Integer.parseInt(parts[0]);
            var neighbours = parts[1].split(",");
            for (var n : neighbours) {
                var v = Integer.parseInt(n);
                graph.addEdge(u, v);
            }
        }
        return graph;
    }
}

record TrackedPoints(Point p1, Point p2, Point p3, Point p2026, int width, int height) {
    private static final Point EXPECTED_1 = new Point(47, 30);
    private static final Point EXPECTED_2 = new Point(29, 59);
    private static final Point EXPECTED_3 = new Point(56, 35);

    @SuppressWarnings("SuspiciousNameCombination")
    TrackedPoints rotateRight() {
        return new TrackedPoints(
                p1.rotateRight(height),
                p2.rotateRight(height),
                p3.rotateRight(height),
                p2026.rotateRight(height),
                height,
                width
        );
    }

    TrackedPoints flipVertical() {
        return new TrackedPoints(
                p1.flipVertical(height),
                p2.flipVertical(height),
                p3.flipVertical(height),
                p2026.flipVertical(height),
                width,
                height
        );
    }

    Optional<Point> getValid2026() {
        Point translation = p1.getTranslationTo(EXPECTED_1);
        if (p2.getTranslationTo(EXPECTED_2).equals(translation) &&
                p3.getTranslationTo(EXPECTED_3).equals(translation)) {
            return Optional.of(p2026.translate(translation));
        }
        return Optional.empty();
    }
}

record Point(int x, int y) {
    @SuppressWarnings("SuspiciousNameCombination")
    Point rotateRight(int height) {
        return new Point(height - 1 - y, x);
    }

    Point flipVertical(int height) {
        return new Point(x, height - 1 - y);
    }

    Point translate(Point other) {
        return new Point(x + other.x, y + other.y);
    }

    Point getTranslationTo(Point other) {
        return new Point(other.x - x, other.y - y);
    }

    @Override
    public String toString() {
        return x + "," + y;
    }
}
