void main() {
    var input = readInput(); //List.of("...","...", "|.|", "JLJ");//readInput(); //readExample();//readInput();
    char[][] grid = input.stream().map(String::toCharArray).toArray(char[][]::new);
    boolean changed = false;
    fillGrid(grid);
    //4982680687 too LOW
    //5081411627 too LOW
    IO.println(printTime(grid));
    //guessFillGrid();
    guessFillGrid(grid);
    if(isFullGrid(grid)) {
        System.out.println("Found solution?");
    }
    //8779451632 too high
    IO.println(printTime(grid));
}

private boolean guessFillGrid(char[][] grid) {
    if(isFullGrid(grid)) {
        return true;
    }
    int pipeCount = 0;

    for (int y = 0; y < grid.length; ++y) {
        for (int x = 0; x < grid[y].length; ++x) {
            if (grid[y][x] != '#') {
                pipeCount++;
            }
        }
    }
    for(int y=0; y<grid.length; y++) {
        for (int x = 0; x < grid[y].length; x++) {
            if(grid[y][x] == '.') {
                boolean canGoLeft = x > 0 && grid[y][x-1] != '#' && grid[y][x-1] != '7' && grid[y][x-1] != 'J' && grid[y][x-1] != '|';
                boolean canGoRight = x < grid[y].length-1 && grid[y][x+1] != '#' && grid[y][x+1] != 'L' && grid[y][x+1] != 'F' && grid[y][x+1]!='|';
                boolean canGoUp = y > 0 && grid[y-1][x] != '#' && grid[y-1][x] != 'J' && grid[y-1][x] != 'L' && grid[y-1][x] != '-';
                boolean canGoDown = y < grid.length-1 && grid[y+1][x] != '#' && grid[y+1][x] != '7' && grid[y+1][x] != 'F' && grid[y+1][x] != '-';

                boolean leftIsOpenCable = x > 0 && (grid[y][x-1] == 'F' || grid[y][x-1] == 'L' || grid[y][x-1] == '-');
                boolean rightIsOpenCable = x < grid[y].length-1 && (grid[y][x+1] == 'J' || grid[y][x+1] == '7' || grid[y][x+1] == '-');
                boolean upIsOpenCable = y > 0 && (grid[y-1][x] == 'F' || grid[y-1][x] == '7' || grid[y-1][x] == '|');
                boolean downIsOpenCable = y < grid.length-1 && (grid[y+1][x] == 'J' || grid[y+1][x] == 'L' || grid[y+1][x] == '|');

                if(canGoLeft && canGoRight && !upIsOpenCable && !downIsOpenCable) {
                    char[][] copy = copyGrid(grid);
                    copy[y][x] = '-';
                    if(!hasBadLoop(copy, x, y, pipeCount) && fillGrid(copy) && guessFillGrid(copy)) {
                        for(int i=0; i<copy.length; i++) {
                            grid[i] = copy[i];
                        }
                        return true;
                    }
                }
                if(canGoLeft && canGoDown && !rightIsOpenCable&&!upIsOpenCable) {
                    char[][] copy = copyGrid(grid);
                    copy[y][x] = '7';
                    if(!hasBadLoop(copy, x, y, pipeCount) && fillGrid(copy) && guessFillGrid(copy)) {
                        for(int i=0; i<copy.length; i++) {
                            grid[i] = copy[i];
                        }
                        return true;
                    }
                }
                if(canGoLeft && canGoUp && !rightIsOpenCable&&!downIsOpenCable) {
                    char[][] copy = copyGrid(grid);
                    copy[y][x] = 'J';
                    if(!hasBadLoop(copy, x, y, pipeCount) && fillGrid(copy) && guessFillGrid(copy)) {
                        for(int i=0; i<copy.length; i++) {
                            grid[i] = copy[i];
                        }
                        return true;
                    }
                }
                if(canGoRight && canGoUp && !leftIsOpenCable&&!downIsOpenCable) {
                    char[][] copy = copyGrid(grid);
                    copy[y][x] = 'L';
                    if(!hasBadLoop(copy, x, y, pipeCount) && fillGrid(copy) && guessFillGrid(copy)) {
                        for(int i=0; i<copy.length; i++) {
                            grid[i] = copy[i];
                        }
                        return true;
                    }
                }
                if(canGoRight && canGoDown && !leftIsOpenCable&&!upIsOpenCable) {
                    char[][] copy = copyGrid(grid);
                    copy[y][x] = 'F';
                    if(!hasBadLoop(copy, x, y, pipeCount) && fillGrid(copy) && guessFillGrid(copy)) {
                        for(int i=0; i<copy.length; i++) {
                            grid[i] = copy[i];
                        }
                        return true;
                    }
                }
                if(canGoUp && canGoDown && !rightIsOpenCable&&!leftIsOpenCable) {
                    char[][] copy = copyGrid(grid);
                    copy[y][x] = '|';
                    if(!hasBadLoop(copy, x, y, pipeCount) && fillGrid(copy) && guessFillGrid(copy)) {
                        for(int i=0; i<copy.length; i++) {
                            grid[i] = copy[i];
                        }
                        return true;
                    }
                }
                return false;
            }
        }
    }
    return false;
}

List<String> readInput() {
    try {
        return Files.readAllLines(Paths.get("input09.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}

char[][] copyGrid(char[][] grid) {
    char[][] copy = new char[grid.length][grid[0].length];
    for(int y=0; y<grid.length; y++) {
        copy[y] = Arrays.copyOf(grid[y], grid[y].length);
    }
    return copy;
}

boolean fillGrid(char[][] grid) {
    int pipeCount = 0;

    for (int y = 0; y < grid.length; ++y) {
        for (int x = 0; x < grid[y].length; ++x) {
            if (grid[y][x] != '#') {
                pipeCount++;
            }
        }
    }
    boolean changed = false;
    do {
        changed = false;
        for(int y=0; y<grid.length; y++) {
            for(int x=0; x<grid[y].length; x++) {
                if(grid[y][x] == '.') {
                    boolean canGoLeft = x > 0 && grid[y][x-1] != '#' && grid[y][x-1] != '7' && grid[y][x-1] != 'J' && grid[y][x-1] != '|';
                    boolean canGoRight = x < grid[y].length-1 && grid[y][x+1] != '#' && grid[y][x+1] != 'L' && grid[y][x+1] != 'F' && grid[y][x+1]!='|';
                    boolean canGoUp = y > 0 && grid[y-1][x] != '#' && grid[y-1][x] != 'J' && grid[y-1][x] != 'L' && grid[y-1][x] != '-';
                    boolean canGoDown = y < grid.length-1 && grid[y+1][x] != '#' && grid[y+1][x] != '7' && grid[y+1][x] != 'F' && grid[y+1][x] != '-';

                    boolean leftIsOpenCable = x > 0 && (grid[y][x-1] == 'F' || grid[y][x-1] == 'L' || grid[y][x-1] == '-');
                    boolean rightIsOpenCable = x < grid[y].length-1 && (grid[y][x+1] == 'J' || grid[y][x+1] == '7' || grid[y][x+1] == '-');
                    boolean upIsOpenCable = y > 0 && (grid[y-1][x] == 'F' || grid[y-1][x] == '7' || grid[y-1][x] == '|');
                    boolean downIsOpenCable = y < grid.length-1 && (grid[y+1][x] == 'J' || grid[y+1][x] == 'L' || grid[y+1][x] == '|');
                    int possibilities = (canGoLeft ? 1 : 0) + (canGoRight ? 1 : 0) + (canGoUp ? 1 : 0) + (canGoDown ? 1 : 0);
                    int openCables = (leftIsOpenCable ? 1 : 0) + (rightIsOpenCable ? 1 : 0) + (upIsOpenCable ? 1 : 0) + (downIsOpenCable ? 1 : 0);
                    if(openCables > 2 || possibilities < 2) {
                        return false;
                    }
                    if(possibilities >= 2) {
                        if (possibilities == 2) {
                            if (canGoLeft && canGoDown) {
                                grid[y][x] = '7';
                            } else if (canGoRight && canGoUp) {
                                grid[y][x] = 'L';
                            } else if (canGoRight && canGoDown) {
                                grid[y][x] = 'F';
                            } else if (canGoLeft && canGoUp) {
                                grid[y][x] = 'J';
                            } else if (canGoLeft && canGoRight) {
                                grid[y][x] = '-';
                            } else if (canGoUp && canGoDown) {
                                grid[y][x] = '|';
                            }
                        } else {
                            if (leftIsOpenCable && rightIsOpenCable) {
                                grid[y][x] = '-';
                            } else if (leftIsOpenCable && downIsOpenCable) {
                                grid[y][x] = '7';
                            } else if (rightIsOpenCable && upIsOpenCable) {
                                grid[y][x] = 'L';
                            } else if (rightIsOpenCable && downIsOpenCable) {
                                grid[y][x] = 'F';
                            } else if (leftIsOpenCable && upIsOpenCable) {
                                grid[y][x] = 'J';
                            } else if (upIsOpenCable && downIsOpenCable) {
                                grid[y][x] = '|';
                            }
                        }
                    }
                    if(grid[y][x] != '.') {
                        changed = true;
                        if(hasBadLoop(grid, x, y, pipeCount)) {
                            return false;
                        }
                    }
                }
            }
        }
    } while (changed);
    return true;
}

boolean isFullGrid(char[][] grid) {
    int pipeCount = 0;
    Coord start = null;

    for (int y = 0; y < grid.length; ++y) {
        for (int x = 0; x < grid[y].length; ++x) {
            if (grid[y][x] == '.') {
                return false;
            }
            if (grid[y][x] != '#') {
                pipeCount++;
                if (start == null) {
                    start = new Coord(x, y);
                }
            }
        }
    }

    Coord[] startNeighbors = neighbors(grid[start.y()][start.x()], start.x(), start.y());
    Coord prev = start;
    Coord curr = startNeighbors[0];
    int steps = 1;

    while (!curr.equals(start)) {
        if (curr.y() < 0 || curr.y() >= grid.length || curr.x() < 0 || curr.x() >= grid[curr.y()].length) {
            return false;
        }
        char c = grid[curr.y()][curr.x()];
        if (c == '#') {
            return false;
        }

        Coord[] nexts = neighbors(c, curr.x(), curr.y());
        Coord next; // = nexts[0].equals(prev) ? nexts[1] : nexts[0];
        if (nexts[0].equals(prev)) {
            next = nexts[1];
        } else if (nexts[1].equals(prev)) {
            next = nexts[0];
        } else {
            return false;
        }

        prev = curr;
        curr = next;
        steps++;
        if (steps > pipeCount) {
            return false;
        }
    }
    return prev.equals(startNeighbors[1]) && steps == pipeCount;
}

Coord[] neighbors(char c, int x, int y) {
    return switch (c) {
        case '|' -> new Coord[]{ new Coord(x, y - 1), new Coord(x, y + 1) };
        case '-' -> new Coord[]{ new Coord(x - 1, y), new Coord(x + 1, y) };
        case 'F' -> new Coord[]{ new Coord(x + 1, y), new Coord(x, y + 1) };
        case '7' -> new Coord[]{ new Coord(x - 1, y), new Coord(x, y + 1) };
        case 'L' -> new Coord[]{ new Coord(x + 1, y), new Coord(x, y - 1) };
        case 'J' -> new Coord[]{ new Coord(x - 1, y), new Coord(x, y - 1) };
        default -> throw new IllegalArgumentException("Unexpected value: " + c);
    };
}

boolean hasBadLoop(char[][] grid, int startX, int startY, int totalPipes) {
    Coord start = new Coord(startX, startY);
    Coord[] startNeighbors = neighbors(grid[startY][startX], startX, startY);
    Coord prev = start;
    Coord curr = startNeighbors[0];
    int steps = 1;

    while (!curr.equals(start)) {
        if (curr.y() < 0 || curr.y() >= grid.length || curr.x() < 0 || curr.x() >= grid[curr.y()].length) {
            return true;
        }
        char c = grid[curr.y()][curr.x()];
        if (c == '.') {
            return false;
        }
        if (c == '#') {
            return true;
        }

        Coord[] nexts = neighbors(c, curr.x(), curr.y());
        Coord next;
        if (nexts[0].equals(prev)) {
            next = nexts[1];
        } else if (nexts[1].equals(prev)) {
            next = nexts[0];
        } else {
            return true;
        }

        prev = curr;
        curr = next;
        steps++;
    }

    return !prev.equals(startNeighbors[1]) || steps < totalPipes;
}

long printTime(char[][] grid) {
    long sumMicroseconds = 0L;
    for(int y=0; y<grid.length; ++y) {
        for(int x=0; x<grid[y].length; ++x) {
            IO.print(grid[y][x]);
            char avlue = grid[y][x];
            if(avlue!='.' && avlue!='#') {
                int  mul = switch (avlue) {
                    case '|' -> 2;
                    case '-' -> 3;
                    case 'F' -> 5;
                    case '7' -> 7;
                    case 'L' -> 11;
                    case 'J' -> 13;
                    default -> throw new RuntimeException("Unexpected value: "+avlue);
                };
                sumMicroseconds += mul * (1+y+1000L*x);
            }
        }
        IO.println(/*"\t\t"+expected.get(y)*/);
    }
    return sumMicroseconds;
}

record Coord(int x, int y) {}

List<String> readExample() {
    return """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..""".lines().toList();
}
List<String> readExpected() {
    return """
            F-7#F7
            L.....
            F..JF.
            L..7..
            F.....
            L-J#LJ""".lines().toList();
}