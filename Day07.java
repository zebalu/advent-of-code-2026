import javafx.css.Rule;

void main() {
    var input = readInput();
    IO.println(input);
    var descriptions = input.stream().map(Description::fromLine).toList();
    IO.println(descriptions);
    Map<String, List<Description>> descriptionMap = descriptions.stream().collect(Collectors.groupingBy(Description::id));
    Map<String, Point> locationMap = new HashMap<>();
    for(var desc: descriptions) {
        if(desc instanceof Description.Exact(String id, long x, long y)) {
            locationMap.put(id, new Point(x, y));
        }
        /*
        if(desc instanceof Description.Relative relative) {
            if(!descriptionMap.containsKey(relative.dependency)) {
                descriptionMap.put(relative.dependency, List.of(new Description.Relative(relative.dependency, -relative.xDif, -relative.yDif, relative.id)));
            }
        }
        */
    }
    find("SHOVEL", locationMap, descriptionMap);
    //descriptionMap.entrySet().stream().filter(e->e.getValue().size()==3).forEach(e->IO.println("'"+e+"'"));
    descriptionMap.keySet().stream().sorted().forEach(k->System.out.println("'"+k+"'"));
    System.out.println(descriptionMap.get("X"));
    find("X", locationMap, descriptionMap);
}

List<String> readInput() {
    try {
        return Files.readAllLines(Paths.get("input07.txt"));
    } catch (IOException e) {
       throw new RuntimeException(e);
    }
}

void find(String target, Map<String, Point> locationMap, Map<String, List<Description>> descriptionMap) {
    if(locationMap.containsKey(target)) {
        IO.println(locationMap.get(target));
    } else {
        Set<String> lookingFor = new HashSet<>();
        lookingFor.add(target);
        Deque<String> stack = new ArrayDeque<>();
        stack.push(target);
        int steps = 0;
        while (!stack.isEmpty()) {
            ++steps;
            if (stack.getLast().equals("X")) {
                System.out.println(steps + "\t(" + stack.size() + ")\tstack: \t" + stack);

            if (steps > 12) {
                System.exit(1);
            }
            }
            String id = stack.pop();
            if(id.equals("Q")) {
                System.out.println("pina");
            }
            List<Description> descs = descriptionMap.get(id);
            if(descs == null || descs.isEmpty()) {
                var defs = descriptionMap.values().stream().flatMap(List::stream).filter(d->d instanceof Description.Relative relative && relative.dependency.equals(id)&&!lookingFor.contains(relative.id)).toList();
                System.out.println("defs: "+defs);
                if(defs.size()==1) {
                    Description.Relative rel = (Description.Relative) defs.getFirst();
                    descriptionMap.put(id, List.of(new Description.Relative(id, -rel.xDif(), -rel.yDif(), rel.id())));
                    stack.push(id);
                    lookingFor.add(id);
                    var prevList = descriptionMap.get(rel.id);
                    if(prevList!=null) {
                        var nextList = prevList.stream().filter(d->!(d instanceof Description.Relative r) || !r.dependency.equals(id)).toList();
                        if(!nextList.isEmpty()) {
                            descriptionMap.put(rel.id, nextList);
                        }
                    }
                    continue;
                } else {
                    throw new IllegalStateException("Not correct number of descriptions for "+id+"\t"+defs);
                }/*
                System.out.println("stack: \t"+stack);
                System.out.println("id: "+id);
                System.out.println("X: "+descriptionMap.get("X")+"\t"+descriptionMap.get(id));
                throw new IllegalStateException("No description for "+id);
                */
            }
            Description desc;
            if(descs.size()!=1) {
                System.out.println(descs);
                throw new IllegalStateException("Multiple descriptions for "+id);
            } else {
                desc = descs.getFirst();
            }
            if(!locationMap.containsKey(id)) {
                switch(desc) {
                    case Description.Exact e -> {
                        locationMap.put(e.id(), new Point(e.x(), e.y()));
                        lookingFor.remove(id);
                    }
                    case Description.Relative r -> {
                        String dep = r.dependency();
                        if(locationMap.containsKey(dep)) {
                            Point depLoc = locationMap.get(dep);
                            locationMap.put(r.id(), new Point(depLoc.x() + r.xDif(), depLoc.y() + r.yDif()));
                            lookingFor.remove(id);
                        } else {
                            stack.push(id);
                            stack.push(dep);
                            lookingFor.add(id);
                            lookingFor.add(dep);
                        }
                    }
                    case Description.HalfWay h -> {
                        String dep1 = h.dependencyA();
                        String dep2 = h.dependencyB();
                        if(locationMap.containsKey(dep1) && locationMap.containsKey(dep2)) {
                            Point depLoc1 = locationMap.get(dep1);
                            Point depLoc2 = locationMap.get(dep2);
                            locationMap.put(h.id(), new Point((depLoc1.x() + depLoc2.x()) / 2, (depLoc1.y() + depLoc2.y()) / 2));
                            lookingFor.remove(id);
                        } else {
                            stack.push(id);
                            lookingFor.add(id);
                            if(!locationMap.containsKey(dep1)) {
                                stack.push(dep1);
                                lookingFor.add(dep1);
                            }
                            if(!locationMap.containsKey(dep2)) {
                                stack.push(dep2);
                                lookingFor.add(dep2);
                            }
                        }
                    }
                }
            } else {
                lookingFor.remove(id);
            }
        }
        IO.println(locationMap.get(target));
    }
}

private sealed interface Description {
    record Exact(String id, long x, long y) implements Description { }
    record Relative(String id, long xDif, long yDif, String dependency) implements Description { }
    record HalfWay(String id, String dependencyA, String dependencyB) implements Description { }

    String id();

    static Description fromLine(String line) {
        var split = line.split("\\s");
        String id = split[0];
        if(line.contains("at")) {
            var coords = split[3].split(",");
            return new Exact(id, Long.parseLong(coords[0]), Long.parseLong(coords[1]));
        } else if(line.contains("between")) {
            return new HalfWay(id, split[3], split[5]);
        } else if(line.contains("from")) {
            var coords = split[2].split(",");
            return new Relative(id, Long.parseLong(coords[0]), Long.parseLong(coords[1]), split[4]);
        } else {
            throw new RuntimeException("Unknown description type: "+line);
        }
    }
}

record Point(long x, long y) {
    @Override
    public String toString() {
        return x+","+y;
    }
}