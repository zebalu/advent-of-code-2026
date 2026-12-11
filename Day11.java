void main() {
    var instructions = readInput().stream().map(Instruction::parse).toList();

    long part1 = part1(instructions);
    IO.println(part1);

    long part2 = part2(instructions);
    IO.println(part2);
}


private static long part1(List<Instruction> instructions) {
    long acc = 2026L;
    for(var instruction : instructions) {
        acc = instruction.apply(acc);
    }
    return acc;
}

private static long part2(List<Instruction> instructions) {
    SequencedSet<Range> values = new TreeSet<>();
    values.add(new Range(2026L, 2026L));
    for (Instruction instruction : instructions.reversed()) {
        SequencedSet<Range> newValues = new TreeSet<>();
        for (var val : values) {
            newValues.addAll(instruction.reverse(val));
        }
        values.clear();
        values.add(newValues.getFirst());
        newValues.stream().skip(1).forEach(rng -> {
            Range last = values.getLast();
            if (rng.from <= last.to + 1) {
                values.removeLast();
                values.add(new Range(last.from, Math.max(last.to, rng.to)));
            } else {
                values.add(rng);
            }
        });
    }
    return values.stream().mapToLong(Range::size).sum();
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

    default List<Range> reverse(Range from) {
        return switch (this) {
            case Plus p -> List.of(new Range(from.from - p.amount, from.to - p.amount));
            case Minus m -> List.of(new Range(m.amount - from.to, m.amount - from.from));
            case PlusConditional pc -> reverseConditional(from, new Range(from.from - pc.amount, from.to - pc.amount), pc.less, pc.other);
            case MinusConditional mc -> reverseConditional(from, new Range(mc.amount - from.to, mc.amount - from.from), mc.less(), mc.other());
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

    Pattern PATTERN = Pattern.compile("[+-]?\\d+");
    static Instruction parse(String line) {
        Matcher matcher = PATTERN.matcher(line);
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

record Range(long from, long to) implements Comparable<Range> {
    private static final Comparator<Range> COMPARATOR = Comparator.comparingLong(Range::from).thenComparingLong(Range::to);
    long size() {
        return to - from + 1;
    }

    @Override
    public int compareTo(Range other) {
        return COMPARATOR.compare(this, other);
    }
}

List<String> readInput() {
    try {
        return Files.readAllLines(Paths.get("input11.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}