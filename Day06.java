void main() {
    var input = readInput();
    var graph = Graph.fromInput(input);
    var corners = graph.findCorners();
    var sides = graph.findSides();
    var ranNeightbor = graph.adjList.get(corners.iterator().next()).getFirst();
    List<List<Integer>> matrix = new ArrayList<>();
    matrix.add(new ArrayList<>());
    matrix.get(0).add(corners.iterator().next());
    matrix.get(0).add(ranNeightbor);
    int curr = ranNeightbor;
    var seen = new HashSet<>(matrix.get(0));
    while(!corners.contains(curr)) {
        var neighbors = graph.adjList.get(curr);
        curr = neighbors.stream().filter(n -> !seen.contains(n) && (sides.contains(n) || corners.contains(n))).findFirst().orElseThrow();
        seen.add(curr);
        matrix.get(0).add(curr);
    }

    int matrixSumSize = matrix.stream().mapToInt(List::size).sum();

    do {
        var prevLine = new HashSet<>(matrix.getLast());
        int prevLeft = matrix.getLast().getFirst();
        int nextNeighbour = graph.adjList.get(prevLeft).stream().filter(n -> !seen.contains(n) && !prevLine.contains(n) && (sides.contains(n) || corners.contains(n))).findFirst().orElseThrow();
        matrix.add(new ArrayList<>());
        while(matrix.getLast().size() < prevLine.size()-1) {
            matrix.getLast().add(nextNeighbour);
            seen.add(nextNeighbour);
            ++matrixSumSize;
            nextNeighbour = graph.adjList.get(nextNeighbour).stream().filter(n -> !seen.contains(n) && graph.adjList.get(n).stream().anyMatch(prevLine::contains)).findFirst().orElseThrow();
        }
        matrix.getLast().add(nextNeighbour);
        seen.add(nextNeighbour);
        ++matrixSumSize;
    } while(matrixSumSize != graph.adjList.size());
    int height = matrix.size();
    int width= matrix.getFirst().size();
    IO.println(matrix.get(height/2).get(width/2));
    boolean valid = false;
    boolean flippedValid = false;
    var current = matrix;
    do {
        valid = isMatrixValid(current);
        flippedValid = isMatrixValid(current.reversed());
        if(!(valid||flippedValid)) {
            current = rotateRight(current);
        }
    } while (!(valid||flippedValid));
    var finalMatrix = valid ? current : current.reversed();
    Point translation = findCoordinatesOf(1, finalMatrix).getTranslationTo(EXPECTED_1);
    Point pointOf2026 = findCoordinatesOf(2026, finalMatrix);
    Point result = pointOf2026.translate(translation);
    IO.println(result);

}

List<List<Integer>> rotateRight(List<List<Integer>> matrix) {
    List<List<Integer>> rotated = new ArrayList<>();
    for (int x=0; x<matrix.get(0).size(); ++x) {
        rotated.add(new ArrayList<>());
    }
    for (int y=matrix.size()-1; y>=0; --y) {
        for (int x=0; x<matrix.get(y).size(); ++x) {
            rotated.get(x).add(matrix.get(y).get(x));
        }
    }
    return rotated;
}


List<String> readInput() {
   try {
       return Files.readAllLines(Path.of("input06.txt"));
   } catch (IOException e) {
       throw new RuntimeException(e);
   }
}

Point findCoordinatesOf(int id, List<List<Integer>> matrix) {
    for(int y=0; y<matrix.size(); ++y) {
        for(int x=0; x<matrix.get(y).size(); ++x) {
            if(matrix.get(y).get(x) == id) {
                return new Point(x,y);
            }
        }
    }
    throw new IllegalArgumentException("id: "+id+" not found");
}

private static final Point EXPECTED_1 = new Point(47,30);
private static final Point EXPECTED_2 = new Point(29, 59);
private static final Point EXPECTED_3 = new Point(56, 35);
boolean isMatrixValid(List<List<Integer>> matrix) {
    Point positionOf1 = findCoordinatesOf(1, matrix);
    Point translation = positionOf1.getTranslationTo(EXPECTED_1);
    return findCoordinatesOf(2, matrix).translate(translation).equals(EXPECTED_2)
        && findCoordinatesOf(3, matrix).translate(translation).equals(EXPECTED_3);
}

static class Graph {
    Map<Integer, SortedSet<Integer>> adjList = new HashMap<>();

    void addEdge(int u, int v) {
        adjList.computeIfAbsent(u, k -> new TreeSet<>()).add(v);
        adjList.computeIfAbsent(v, k -> new TreeSet<>()).add(u);
    }

    Set<Integer> findCorners() {
        List<Integer> result = new ArrayList<>();
        for(var entry: adjList.entrySet()) {
            if(entry.getValue().size() == 2) {
                result.add(entry.getKey());
            }
        }
        return new HashSet<>(result);
    }

    Set<Integer> findSides() {
        Set<Integer> result = new HashSet<>();
        for(var entry: adjList.entrySet()) {
            if(entry.getValue().size() == 3) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    static Graph fromInput(List<String> input) {
        var graph = new Graph();
        for(var line: input) {
            var parts = line.split("-");
            var u = Integer.parseInt(parts[0]);
            var neighbours = parts[1].split(",");
            for(var n: neighbours) {
                var v = Integer.parseInt(n);
                graph.addEdge(u, v);
            }
        }
        return graph;
    }
}

record Point(int x, int y) {
    Point translate(Point other) {
        return new Point(x + other.x, y + other.y);
    }
    Point getTranslationTo(Point other) {
        return new Point(other.x-x, other.y-y);
    }

    @Override
    public String toString() {
        return x+","+y;
    }
}
