final Dir[] DIRS = Dir.values();
final Pipe[] PIPES = Pipe.values();

void main() {
    char[][] grid = readInput().stream().map(String::toCharArray).toArray(char[][]::new);
    int totalPipes = countNonWallCells(grid);

    deduceForcedPipes(grid, totalPipes);
    IO.println(calculateScore(grid));

    solveSingleLoop(grid, totalPipes);
    IO.println(calculateScore(grid));
}

void deduceForcedPipes(char[][] grid, int totalPipes) {
    Deque<Coord> queue = new ArrayDeque<>();
    for (int y = 0; y < grid.length; y++) {
        for (int x = 0; x < grid[y].length; x++) {
            if (grid[y][x] == '.') {
                queue.addLast(new Coord(x, y));
            }
        }
    }
    if (!propagate(grid, queue, totalPipes, false, null)) {
        throw new IllegalStateException("Contradiction in initial grid");
    }
}

boolean solveSingleLoop(char[][] grid, int totalPipes) {
    int bestX = -1;
    int bestY = -1;
    int bestCandidates = 0;
    int bestCount = Integer.MAX_VALUE;

    for (int y = 0; y < grid.length && bestCount > 2; y++) {
        for (int x = 0; x < grid[y].length && bestCount > 2; x++) {
            if (grid[y][x] == '.') {
                int candidates = candidatePipesMask(grid, x, y);
                int count = Integer.bitCount(candidates);
                if (count == 0) {
                    return false;
                }
                if (count < bestCount) {
                    bestCount = count;
                    bestCandidates = candidates;
                    bestX = x;
                    bestY = y;
                }
            }
        }
    }

    if (bestX == -1) {
        return isSingleLoop(grid, totalPipes);
    }

    List<Coord> modified = new ArrayList<>();
    Deque<Coord> queue = new ArrayDeque<>();

    for (Pipe pipe : PIPES) {
        if (pipe.isInMask(bestCandidates)) {
            grid[bestY][bestX] = pipe.symbol;
            modified.add(new Coord(bestX, bestY));

            if (!hasBadLoop(grid, bestX, bestY, totalPipes)) {
                enqueueDotNeighbors(grid, bestX, bestY, queue);
                if (propagate(grid, queue, totalPipes, true, modified)
                        && solveSingleLoop(grid, totalPipes)) {
                    return true;
                }
            }

            queue.clear();
            for (Coord pos : modified) {
                grid[pos.y()][pos.x()] = '.';
            }
            modified.clear();
        }
    }

    return false;
}

boolean propagate(char[][] grid, Deque<Coord> queue, int totalPipes, boolean checkSingleLoop, List<Coord> modified) {
    while (!queue.isEmpty()) {
        Coord pos = queue.removeFirst();
        int x = pos.x();
        int y = pos.y();
        if (grid[y][x] == '.') {
            int candidates = candidatePipesMask(grid, x, y);
            if (candidates == 0) {
                return false;
            }
            if (Integer.bitCount(candidates) == 1) {
                Pipe forced = Pipe.singleFromMask(candidates);
                grid[y][x] = forced.symbol;
                if (modified != null) {
                    modified.add(pos);
                }
                if (checkSingleLoop && hasBadLoop(grid, x, y, totalPipes)) {
                    return false;
                }
                enqueueDotNeighbors(grid, x, y, queue);
            }
        }
    }
    return true;
}

void enqueueDotNeighbors(char[][] grid, int x, int y, Deque<Coord> queue) {
    for (Dir dir : DIRS) {
        int nx = x + dir.dx;
        int ny = y + dir.dy;
        if (isInBounds(grid, nx, ny) && grid[ny][nx] == '.') {
            queue.addLast(new Coord(nx, ny));
        }
    }
}

int candidatePipesMask(char[][] grid, int x, int y) {
    int requiredMask = 0;
    int allowedMask = 0;

    for (Dir dir : DIRS) {
        int nx = x + dir.dx;
        int ny = y + dir.dy;
        if (isInBounds(grid, nx, ny)) {
            char neighbor = grid[ny][nx];
            if (neighbor == '.') {
                allowedMask |= dir.bit;
            } else {
                Pipe neighborPipe = Pipe.of(neighbor);
                if (neighborPipe != null && neighborPipe.connects(dir.opposite())) {
                    requiredMask |= dir.bit;
                    allowedMask |= dir.bit;
                }
            }
        }
    }

    int candidates = 0;
    for (Pipe pipe : PIPES) {
        if (pipe.isCompatible(requiredMask, allowedMask)) {
            candidates |= pipe.candidateBit;
        }
    }
    return candidates;
}

boolean isSingleLoop(char[][] grid, int totalPipes) {
    for (int y = 0; y < grid.length; y++) {
        for (int x = 0; x < grid[y].length; x++) {
            if (grid[y][x] != '#') {
                return !hasBadLoop(grid, x, y, totalPipes);
            }
        }
    }
    return true;
}

boolean hasBadLoop(char[][] grid, int startX, int startY, int totalPipes) {
    Pipe startPipe = Pipe.of(grid[startY][startX]);
    if(startPipe == null) {
        throw new IllegalStateException("Must be a pipe placed at (" + startX + ", " + startY + ") when this method is called");
    }
    Dir dir = startPipe.firstDir;
    int currX = startX + dir.dx;
    int currY = startY + dir.dy;
    int steps = 1;

    while (currX != startX || currY != startY) {
        if (!isInBounds(grid, currX, currY)) {
            return true;
        }
        char c = grid[currY][currX];
        if (c == '.') {
            return false;
        }
        Pipe pipe = Pipe.of(c);
        if (pipe == null || !pipe.connects(dir.opposite())) {
            return true;
        }

        dir = pipe.otherDir(dir.opposite());
        currX += dir.dx;
        currY += dir.dy;
        steps++;
        if (steps > totalPipes) {
            return true;
        }
    }

    return dir.opposite() != startPipe.secondDir || steps < totalPipes;
}

boolean isInBounds(char[][] grid, int x, int y) {
    return y >= 0 && y < grid.length && x >= 0 && x < grid[y].length;
}

int countNonWallCells(char[][] grid) {
    int count = 0;
    for (char[] row : grid) {
        for (char cell : row) {
            if (cell != '#') {
                count++;
            }
        }
    }
    return count;
}

long calculateScore(char[][] grid) {
    long sum = 0L;
    for (int y = 0; y < grid.length; y++) {
        for (int x = 0; x < grid[y].length; x++) {
            Pipe pipe = Pipe.of(grid[y][x]);
            if (pipe != null) {
                sum += pipe.weight * (1 + y + 1000L * x);
            }
        }
    }
    return sum;
}

List<String> readInput() {
    try {
        return Files.readAllLines(Paths.get("input09.txt"));
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}

record Coord(int x, int y) {}

enum Dir {
    LEFT(-1, 0, 0b1),
    RIGHT(1, 0, 0b10),
    UP(0, -1, 0b100),
    DOWN(0, 1, 0b1_000);

    final int dx;
    final int dy;
    final int bit;

    Dir(int dx, int dy, int bit) {
        this.dx = dx;
        this.dy = dy;
        this.bit = bit;
    }

    Dir opposite() {
        return switch (this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case UP -> DOWN;
            case DOWN -> UP;
        };
    }
}

enum Pipe {
    VERTICAL('|', Dir.UP, Dir.DOWN, 2, 0b1),
    HORIZONTAL('-', Dir.LEFT, Dir.RIGHT, 3, 0b10),
    DOWN_RIGHT('F', Dir.DOWN, Dir.RIGHT, 5, 0b100),
    DOWN_LEFT('7', Dir.DOWN, Dir.LEFT, 7, 0b1_000),
    UP_RIGHT('L', Dir.UP, Dir.RIGHT, 11, 0b10_000),
    UP_LEFT('J', Dir.UP, Dir.LEFT, 13, 0b100_000);

    private static final Pipe[] BY_BIT_INDEX = buildByBitIndex();

    final char symbol;
    final Dir firstDir;
    final Dir secondDir;
    final int dirMask;
    final int weight;
    final int candidateBit;

    Pipe(char symbol, Dir firstDir, Dir secondDir, int weight, int candidateBit) {
        this.symbol = symbol;
        this.firstDir = firstDir;
        this.secondDir = secondDir;
        this.dirMask = firstDir.bit | secondDir.bit;
        this.weight = weight;
        this.candidateBit = candidateBit;
    }

    boolean connects(Dir dir) {
        return (dirMask & dir.bit) != 0;
    }

    Dir otherDir(Dir enterDir) {
        return enterDir == firstDir ? secondDir : firstDir;
    }

    boolean isCompatible(int requiredMask, int allowedMask) {
        return (dirMask & requiredMask) == requiredMask
                && (dirMask & ~allowedMask) == 0;
    }

    boolean isInMask(int candidatesMask) {
        return (candidatesMask & candidateBit) != 0;
    }

    static Pipe singleFromMask(int candidatesMask) {
        return BY_BIT_INDEX[Integer.numberOfTrailingZeros(candidatesMask)];
    }

    private static Pipe[] buildByBitIndex() {
        Pipe[] table = new Pipe[Integer.SIZE];
        for (Pipe pipe : values()) {
            table[Integer.numberOfTrailingZeros(pipe.candidateBit)] = pipe;
        }
        return table;
    }

    static Pipe of(char c) {
        return switch (c) {
            case '|' -> VERTICAL;
            case '-' -> HORIZONTAL;
            case 'F' -> DOWN_RIGHT;
            case '7' -> DOWN_LEFT;
            case 'L' -> UP_RIGHT;
            case 'J' -> UP_LEFT;
            default -> null;
        };
    }
}
