void main() {
    var descriptions = readInput().stream().map(Description::fromLine).toList();

    Map<String, Integer> idToCol = new HashMap<>();
    for (var desc : descriptions) {
        idToCol.computeIfAbsent(desc.id(), _ -> idToCol.size());
        switch (desc) {
            case Description.Exact _ -> {}
            case Description.Relative r -> idToCol.computeIfAbsent(r.dependency(), _ -> idToCol.size());
            case Description.HalfWay h -> {
                idToCol.computeIfAbsent(h.dependencyA(), _ -> idToCol.size());
                idToCol.computeIfAbsent(h.dependencyB(), _ -> idToCol.size());
            }
        }
    }

    int rows = descriptions.size();
    int cols = idToCol.size();
    Matrix matrix = new Matrix(rows, cols);
    double[] solX = new double[rows];
    double[] solY = new double[rows];

    for (int r = 0; r < rows; ++r) {
        switch (descriptions.get(r)) {
            case Description.Exact(String id, long x, long y) -> {
                matrix.elements[r][idToCol.get(id)] = 1.0;
                solX[r] = x;
                solY[r] = y;
            }
            case Description.Relative(String id, long xDif, long yDif, String dep) -> {
                matrix.elements[r][idToCol.get(id)] = 1.0;
                matrix.elements[r][idToCol.get(dep)] = -1.0;
                solX[r] = xDif;
                solY[r] = yDif;
            }
            case Description.HalfWay(String id, String depA, String depB) -> {
                matrix.elements[r][idToCol.get(id)] = 2.0;
                matrix.elements[r][idToCol.get(depA)] = -1.0;
                matrix.elements[r][idToCol.get(depB)] = -1.0;
                solX[r] = 0.0;
                solY[r] = 0.0;
            }
        }
    }

    matrix.gaussJordanEliminate(solX, solY);

    IO.println(matrix.getDeterminedPoint(idToCol.get("SHOVEL"), solX, solY));
    IO.println(matrix.getDeterminedPoint(idToCol.get("X"), solX, solY));
}

List<String> readInput() {
    try {
        return Files.readAllLines(Path.of("input07.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}

// Copy from last year: https://github.com/zebalu/advent-of-code-2025/blob/master/Day10.java
static class Matrix {
    static final double EPS = 1e-7;
    final double[][] elements;

    Matrix(int rows, int columns) {
        elements = new double[rows][columns];
    }

    void switchRows(int row1, int row2) {
        double[] temp = elements[row1];
        elements[row1] = elements[row2];
        elements[row2] = temp;
    }

    int rowIndexWithBestPivotInColAfter(int startRow, int checkColumn) {
        int bestRow = -1;
        double maxAbs = EPS;
        for (int i = startRow; i < elements.length; ++i) {
            double abs = Math.abs(elements[i][checkColumn]);
            if (abs > maxAbs) {
                maxAbs = abs;
                bestRow = i;
            }
        }
        return bestRow;
    }

    void gaussJordanEliminate(double[]... solutions) {
        eliminate(true, solutions);
    }

    void eliminate(boolean bothWays, double[]... solutions) {
        for (double[] solution : solutions) {
            if (elements.length != solution.length) {
                throw new IllegalArgumentException("Matrix and solution array must have the same number of rows");
            }
        }
        int col = 0;
        for (int row = 0; row < elements.length && col < elements[0].length; ++row) {
            int indexOfPivot;
            do {
                indexOfPivot = rowIndexWithBestPivotInColAfter(row, col);
                if (indexOfPivot < 0) {
                    ++col;
                }
            } while (indexOfPivot < 0 && col < elements[0].length);

            if (indexOfPivot != -1) {
                if (indexOfPivot != row) {
                    switchRows(row, indexOfPivot);
                    for (double[] solution : solutions) {
                        double temp = solution[row];
                        solution[row] = solution[indexOfPivot];
                        solution[indexOfPivot] = temp;
                    }
                }
                double divider = elements[row][col];
                if (Math.abs(divider) > EPS) {
                    for (int i = col; i < elements[row].length; ++i) {
                        elements[row][i] /= divider;
                    }
                    for (double[] solution : solutions) {
                        solution[row] /= divider;
                    }
                    for (int nextRow = bothWays ? 0 : row + 1; nextRow < elements.length; ++nextRow) {
                        if (nextRow != row) {
                            double multiplier = elements[nextRow][col];
                            if (Math.abs(multiplier) > EPS) {
                                for (int i = col; i < elements[row].length; ++i) {
                                    elements[nextRow][i] -= elements[row][i] * multiplier;
                                }
                                for (double[] solution : solutions) {
                                    solution[nextRow] -= solution[row] * multiplier;
                                }
                            }
                        }
                    }
                }
                ++col;
            }
        }
    }

    Point getDeterminedPoint(int targetCol, double[] solX, double[] solY) {
        for (int row = 0; row < elements.length; ++row) {
            if (Math.abs(elements[row][targetCol]) > EPS) {
                for (int col = 0; col < elements[row].length; ++col) {
                    if (col != targetCol && Math.abs(elements[row][col]) > EPS) {
                        throw new IllegalStateException("Variable at column " + targetCol + " depends on free variable at column " + col);
                    }
                }
                double divider = elements[row][targetCol];
                return new Point((long)(solX[row] / divider), (long)(solY[row] / divider));
            }
        }
        throw new IllegalStateException("Variable at column " + targetCol + " is completely free");
    }
}

private sealed interface Description {
    record Exact(String id, long x, long y) implements Description {}
    record Relative(String id, long xDif, long yDif, String dependency) implements Description {}
    record HalfWay(String id, String dependencyA, String dependencyB) implements Description {}

    String id();

    static Description fromLine(String line) {
        var split = line.split("\\s");
        String id = split[0];
        if (line.contains("at")) {
            var coords = split[3].split(",");
            return new Exact(id, Long.parseLong(coords[0]), Long.parseLong(coords[1]));
        } else if (line.contains("between")) {
            return new HalfWay(id, split[3], split[5]);
        } else if (line.contains("from")) {
            var coords = split[2].split(",");
            return new Relative(id, Long.parseLong(coords[0]), Long.parseLong(coords[1]), split[4]);
        } else {
            throw new RuntimeException("Unknown description type: " + line);
        }
    }
}

record Point(long x, long y) {
    @Override
    public String toString() {
        return x + "," + y;
    }
}
