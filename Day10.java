void main() {
    var input = readMaps();

    long part1 = input.stream().mapToLong(this::minStepCountOfMap).reduce(1L, (a,b)->a*b);
    IO.println(part1);

    long part2 = input.stream().mapToLong(this::minBroadcastStepCountOfMap).reduce(1L, (a,b)->a*b);
    IO.println(part2);
}

int minStepCountOfMap(List<String> map) {
    List<Coord> robots = new ArrayList<>();
    for(int y= 0; y<map.size(); ++y) {
        for(int x= 0; x<map.get(y).length(); ++x) {
            if(map.get(y).charAt(x) == '@') {
                robots.add(new Coord(x, y));
            }
        }
    }
    List<List<Coord>> robotPaths = robots.stream().map(robot -> minStepCountOfRobot(robot, map)).toList();
    return robotPaths.stream().mapToInt(List::size).sum();
}

List<Coord> minStepCountOfRobot(Coord start, List<String> map) {
    if(map.get(start.y()).charAt(start.x()) == 'S') {
        return List.of();
    }
    Map<Coord, Coord> reached = new HashMap<>();
    reached.put(start, null);
    Deque<Coord> queue = new ArrayDeque<>();
    queue.add(start);
    while(!queue.isEmpty()) {
        var current = queue.poll();
        if(map.get(current.y()).charAt(current.x()) == 'S') {
            List<Coord> steps = new ArrayList<>();
            steps.add(current);
            var prev = reached.get(current);
            while(prev != null && !prev.equals(start)) {
                steps.add(prev);
                prev = reached.get(prev);
            }
            return steps.reversed();
        } else {
            for(var n: current.neighbours()) {
                if (n.isValid(map) && map.get(n.y()).charAt(n.x()) != '#' && !reached.containsKey(n)) {
                    reached.put(n, current);
                    queue.add(n);
                }
            }
        }

    }
    throw new IllegalArgumentException("No path found");
}

int minBroadcastStepCountOfMap(List<String> map) {
    List<Character> directions = List.of('U', 'D', 'L', 'R');
    List<Coord> robots = new ArrayList<>();
    List<Coord> wayPoints = new ArrayList<>();
    for(int y= 0; y<map.size(); ++y) {
        for(int x= 0; x<map.get(y).length(); ++x) {
            if(map.get(y).charAt(x) == '@') {
                robots.add(new Coord(x, y));
            }
            if(map.get(y).charAt(x) != '#') {
                wayPoints.add(new Coord(x, y));
            }
        }
    }
    Map<Coord, Integer> minDistances = new HashMap<>();
    for(Coord wayPoint : wayPoints) {
        minDistances.put(wayPoint, minStepCountOfRobot(wayPoint, map).size());
    }
    record State(List<Coord> robots, int steps, int priority) {}
    Map<List<Coord>, String> pathMap = new HashMap<>();
    pathMap.put(robots, "");
    Map<List<Coord>, Integer> bestSteps = new HashMap<>();
    bestSteps.put(robots, 0);
    PriorityQueue<State> queue = new PriorityQueue<>(Comparator.comparingInt(State::priority));
    int initialHeuristic = robots.stream().mapToInt(minDistances::get).max().orElseThrow();
    queue.add(new State(robots, 0, initialHeuristic));
    while(!queue.isEmpty()) {
        var currentState = queue.poll();
        var current = currentState.robots();
        if(currentState.steps() <= bestSteps.get(current)) {
            if(isAllInShelter(current, map)) {
                return currentState.steps();
            }
            List<List<Coord>> plans = new ArrayList<>();
            directions.forEach(way ->
                plans.add(current.stream().map(coord -> {
                    var plan = coord.neighbour(way);
                    if(plan.isValid(map) && map.get(plan.y).charAt(plan.x) != '#') {
                        return plan;
                    } else {
                        return coord;
                    }
                }).toList())
            );
            for(int i=0; i< plans.size(); ++i) {
                var plan = plans.get(i);
                int nextSteps = currentState.steps + 1;
                if(!bestSteps.containsKey(plan) || nextSteps < bestSteps.get(plan)) {
                    bestSteps.put(plan, nextSteps);
                    pathMap.put(plan, pathMap.get(current) + directions.get(i));
                    int heuristic = plan.stream().mapToInt(minDistances::get).max().orElseThrow();
                    queue.add(new State(plan, nextSteps, nextSteps + heuristic));
                }
            }
        }
    }
    throw new IllegalArgumentException("No path found");
}

boolean isAllInShelter(List<Coord> coords, List<String> map) {
    return coords.stream().allMatch(coord -> map.get(coord.y).charAt(coord.x) == 'S');
}

record Coord(int x, int y) {
    Coord left() { return new Coord(x - 1, y); }
    Coord right() { return new Coord(x + 1, y); }
    Coord up() { return new Coord(x, y - 1); }
    Coord down() { return new Coord(x, y + 1); }
    List<Coord> neighbours() { return List.of(left(), right(), up(), down()); }
    Coord neighbour(char way) {
        return switch (way) {
            case 'U' -> up();
            case 'D' -> down();
            case 'L' -> left();
            case 'R' -> right();
            default -> throw new IllegalArgumentException("Invalid direction: " + way);
        };
    }
    boolean isValid(List<String> map) {
        return y >= 0 && y < map.size() && x >= 0 && x < map.get(y).length();
    }
}

List<List<String>> readMaps() {
    var input = readInput();
    return input.stream().gather(Gatherer.<String, List<String>, List<String>>ofSequential(
            ArrayList::new,
            Gatherer.Integrator.ofGreedy((group, line, ds) -> {
                if (!line.isBlank()) {
                    group.add(line);
                    return true;
                }
                if (!group.isEmpty()) {
                    var copy = List.copyOf(group);
                    group.clear();
                    return ds.push(copy);
                }
                return true;
            }),
            (group, ds) -> {
                if (!group.isEmpty() && !ds.isRejecting()) {
                    ds.push(List.copyOf(group));
                }
            }
    )).toList();
}

List<String> readInput() {
    try {
        return Files.readAllLines(Paths.get("input10.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}