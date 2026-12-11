void main() {
    var input = readInput();//readExample(); //readInput();
    var instructions = input.stream().map(Instruction::parse).toList();
    long acc = 2026L;
    for(var instruction : instructions) {
        acc = instruction.apply(acc);
    }
    IO.println(acc);

    /*
    SequencedSet<Long> values = new LinkedHashSet<>();
    values.add(2026L);
    List<Instruction> backwards = instructions.reversed();
    for(int i=0; i<backwards.size(); ++i) {
        SequencedSet<Long> newValues = new LinkedHashSet<>();
        for(var val: values) {
            newValues.addAll(backwards.get(i).reverse(val));
        }
        values = newValues;
        System.out.println("after step: "+i+" num of values: "+values.size());
    }
    IO.println(values.size());
     */
    SequencedSet<Range> values = new TreeSet<>(Comparator.comparingLong(Range::from));
    values.add(new Range(2026L, 2026L));
    List<Instruction> backwards = instructions.reversed();
    for(int i=0; i<backwards.size(); ++i) {
        SequencedSet<Range> newValues = new TreeSet<>(Comparator.comparingLong(Range::from));
        for(var val: values) {
            newValues.addAll(backwards.get(i).reverse(val));
        }
        values.clear();
        values.add(newValues.getFirst());
        newValues.stream().skip(1).forEach(rng ->{
            Range last = values.getLast();
            if(rng.from < last.to) {
                if(last.to < rng.to) {
                    values.removeLast();
                    values.add(new Range(last.from, rng.to));
                }
            } else if(last.to == rng.from-1 || last.to == rng.from) {
                values.removeLast();
                values.add(new Range(last.from, rng.to));
            } else if(last.to < rng.from) {
                values.add(rng);
            }
        });
    }
    IO.println(values.stream().mapToLong(Range::size).sum());
}

sealed interface Instruction {
    record Plus(long amount) implements Instruction {}
    record PlusConditional(long amount, boolean less, long other) implements Instruction {}
    record Minus(long amount) implements Instruction {}
    record MinusConditional(long amount, boolean less, long other) implements Instruction {}

    default long apply(long acc) {
        return switch (this) {
            case Plus p -> acc + p.amount;
            case PlusConditional pc -> {
                if(pc.less && acc < pc.other) {
                    yield acc + pc.amount;
                } else if(!pc.less && acc > pc.other) {
                    yield acc + pc.amount;
                }
                yield acc;
            }
            case Minus m -> m.amount - acc;
            case MinusConditional mc -> {
                if(mc.less && acc < mc.other) {
                    yield mc.amount - acc;
                } else if(!mc.less && acc > mc.other) {
                    yield mc.amount - acc;
                }
                yield acc;
            }
        };
    }

    default List<Long> reverse(long from) {
        return switch (this) {
            case Plus p -> List.of(from - p.amount);
            case Minus m -> List.of(m.amount - from);
            case PlusConditional pc -> {
                long modified = from - pc.amount;
                List<Long> result = new ArrayList<>();
                if(pc.less) {
                    if(modified < pc.other) {
                        result.add(modified);
                    }
                    if(from >= pc.other) {
                        result.add(from);
                    }
                } else {
                    if(modified > pc.other) {
                        result.add(modified);
                    }
                    if(from <= pc.other) {
                        result.add(from);
                    }
                }
                yield result;
            }
            case MinusConditional mc -> {
                long modified = mc.amount - from;
                List<Long> result = new ArrayList<>();
                if(mc.less) {
                    if(modified < mc.other) {
                        result.add(modified);
                    }
                    if(from >= mc.other) {
                        result.add(from);
                    }
                } else {
                    if(modified > mc.other) {
                        result.add(modified);
                    }
                    if(from <= mc.other) {
                        result.add(from);
                    }
                }
                yield result;
            }
        };
    }
    default List<Range> reverse(Range from) {
        return switch (this) {
            case Plus p -> List.of(new Range(from.from - p.amount, from.to - p.amount));
            case Minus m -> List.of(new Range(m.amount - from.to, m.amount - from.from));
            case PlusConditional pc -> {
                Range modified = new Range(from.from - pc.amount, from.to - pc.amount);
                yield reverseConditional(from, modified, pc.less, pc.other);
            }
            case MinusConditional mc -> {
                Range modified = new Range(mc.amount - from.to, mc.amount - from.from);
                yield reverseConditional(from, modified, mc.less(), mc.other());
            }
        };
    }

    private static List<Range> reverseConditional(Range from, Range modified, boolean less, long other) {
        List<Range> result = new ArrayList<>(2);
        if (less) {
            addIfValid(result, modified.from, Math.min(modified.to, other - 1));
            addIfValid(result, Math.max(from.from, other), from.to);
        } else {
            addIfValid(result, Math.max(modified.from, other + 1), modified.to);
            addIfValid(result, from.from, Math.min(from.to, other));
        }
        return result;
    }

    private static void addIfValid(List<Range> result, long min, long max) {
        if (min <= max) {
            result.add(new Range(min, max));
        }
    }

    Pattern pattern = Pattern.compile("[+|-]?\\d+");
    static Instruction parse(String line) {
        Matcher matcher = pattern.matcher(line);
        boolean conditional = line.contains("if");
        boolean plus = line.startsWith("acc = acc +");
        if (conditional) {
            boolean less = line.contains("<");
            if(!matcher.find()) {
                throw new RuntimeException("No first match found");
            }

            long amount = Long.parseLong(matcher.group());
            if(!matcher.find()) {
                throw new RuntimeException("No second match found");
            }

            long other = Long.parseLong(matcher.group());
            if(plus) {
                return new PlusConditional(amount, less, other);
            } else {
                return new MinusConditional(amount, less, other);
            }
        } else {
            if(!matcher.find()) {
                throw new RuntimeException("No match found");
            }
            long amount = Long.parseLong(matcher.group());
            if(plus) {
                return new Plus(amount);
            } else {
                return new Minus(amount);
            }
        }
    }
}

record Range(long from, long to) {
    long size() {
        return to - from + 1;
    }
}

List<String> readInput() {
    try {
        return Files.readAllLines(Paths.get("input11.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}

List<String> readExample() {
    return """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359""".lines().toList();
}