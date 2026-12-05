void main() {
    Instant start = Instant.now();
    var input = readInput();
    var buttons = input.stream().map(Button::fromString).toList();
    IO.println(part1(buttons));
    IO.println(part2(buttons));
    Instant end = Instant.now();
    IO.println(Duration.between(start, end));
}

String part1(List<Button> buttons) {
    return solve(buttons, Integer.MAX_VALUE, 3);
}

String part2(List<Button> buttons) {
    return solve(buttons, 10_000, Integer.MAX_VALUE);
}

private static String solve(List<Button> buttons, int valueLimit, int stepLimit) {
    BitSet seen = new BitSet(10000);
    int[] queue = new int[10000];
    seen.set(0);
    queue[0] = 0;
    int pointer = 0;
    int end = 1;
    boolean newValueFound = true;
    int rounds = 0;
    int sum = 0;
    while (rounds < stepLimit && newValueFound) {
        newValueFound = false;
        int endOfRound=end;
        for (; pointer<endOfRound; ++pointer) {
            for (var button : buttons) {
                var val = button.applyAsInt(queue[pointer]);
                if (val < valueLimit && !seen.get(val)) {
                    queue[end]=val;
                    ++end;
                    seen.set(val);
                    sum += val;
                    newValueFound = true;
                }
            }
        }
        ++rounds;
    }
    return Integer.toString(sum);
}

List<String> readInput() {
    try {
        //return Arrays.asList("[9] [*9] [/2] [1->9] [oct] [bksp]".split("\\s"));
        return Arrays.asList(Files.readString(Path.of("input05.txt")).split("\\s"));
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
}

private static sealed abstract class Button implements IntUnaryOperator permits Num, Times, Replace, Oct, BackSpace, Div {

    @Override
    public int applyAsInt(int value) {
        return switch (this) {
            case Oct _ -> {
                int res = 0;
                int mul = 1;
                for (int n=value; n > 0; n >>>= 3, mul *= 10) {
                    res += (n & 7) * mul;
                }
                yield res;
            }
            case BackSpace _ -> value / 10;
            case Div div -> value / div.value;
            case Replace replace -> {
                if (value == replace.from) {
                    yield replace.to;
                }
                int res = 0;
                int mul = 1;
                for (int n= value; n > 0; n /= 10, mul *= 10) {
                    int d = n % 10;
                    res += (d == replace.from ? replace.to : d) * mul;
                }
                yield res;
            }
            case Times times -> value * times.value;
            case Num num -> value * 10 + num.value;
        };
    }

    static Button fromString(String value) {
        if (value.equals("[oct]")) {
            return new Oct();
        } else if (value.equals("[bksp]")) {
            return new BackSpace();
        } else if (value.contains("/")) {
            return new Div(value);
        } else if (value.contains("->")) {
            return new Replace(value);
        } else if (value.contains("*")) {
            return new Times(value);
        } else if (value.matches("\\[\\d+]")) {
            return new Num(value);
        } else {
            throw new IllegalArgumentException("Unknown button: " + value);
        }
    }

    @Override
    public String toString() {
        return switch (this) {
            case Oct _ -> "[oct]";
            case BackSpace _ -> "[bksp]";
            case Div div -> "[/" + div.value + "]";
            case Replace replace -> "[" + replace.from + "->" + replace.to + "]";
            case Times times -> "[*" + times.value + "]";
            case Num num -> "[" + num.value + "]";
        };
    }
}

private static final class Num extends Button {
    final int value;

    Num(String repr) {
        this.value = Integer.parseInt(repr.substring(1, repr.length() - 1));
    }
}

private static final class Times extends Button {
    final int value;

    Times(String repr) {
        this.value = Integer.parseInt(repr.substring(2, repr.length() - 1));
    }
}

private static final class Replace extends Button {
    final int from;
    final int to;

    Replace(String repr) {
        String cut = repr.substring(1, repr.length() - 1);
        String[] split = cut.split("->");
        this.from = Integer.parseInt(split[0]);
        this.to = Integer.parseInt(split[1]);
    }
}

private static final class Oct extends Button {

}

private static final class BackSpace extends Button {

}

private static final class Div extends Button {
    int value;

    Div(String repr) {
        this.value = Integer.parseInt(repr.substring(2, repr.length() - 1));
    }
}