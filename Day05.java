void main() {
    var input = readInput();
    var buttons = input.stream().map(Button::fromString).toList();
    IO.println(solve(buttons, true));
    IO.println(solve(buttons, false));
}

private static String solve(List<? extends Function<String, String>> originalButtons, boolean stepLimit) {
    List<? extends Function<String, String>> buttons;
    if (stepLimit) {
        buttons = originalButtons;
    } else {
        buttons = originalButtons.stream().map(b -> limitedButton(b)).toList();
    }
    Set<String> result = new HashSet<>();
    result.add("0");
    boolean newValueFound = true;
    int rounds = 0;
    while ((stepLimit && rounds < 3) || (!stepLimit && newValueFound)) {
        Set<String> next = new HashSet<>();
        for (String value : result) {
            for (var button : buttons) {
                next.add(button.apply(value));
            }
        }
        newValueFound = result.addAll(next);
        ++rounds;
    }
    long sum = result.stream().mapToLong(Long::parseLong).sum();
    return Long.toString(sum);
}

List<String> readInput() {
    try {
        //return Arrays.asList("[9] [*9] [/2] [1->9] [oct] [bksp]".split("\\s"));
        return Arrays.asList(Files.readString(Path.of("input05.txt")).split("\\s"));
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
}

private static sealed abstract class Button implements Function<String, String> permits Num, Times, Replace, Oct, BackSpace, Div {

    @Override
    public String apply(String value) {
        int intValue = Integer.parseInt(value);
        return switch (this) {
            case Oct _ -> Integer.toString(intValue, 8);
            case BackSpace _ -> value.length() > 1 ? value.substring(0, value.length() - 1) : "0";
            case Div div -> "" + (intValue / div.value);
            case Replace replace -> value.replace(replace.from, replace.to);
            case Times times -> "" + (intValue * times.value);
            case Num num -> "" + (intValue * 10 + num.value);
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
    final String from;
    final String to;

    Replace(String repr) {
        String cut = repr.substring(1, repr.length() - 1);
        String[] split = cut.split("->");
        this.from = split[0];
        this.to = split[1];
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

static Function<String, String> limitedButton(Function<String, String> baseButton) {
    return value -> {
        String transformed = baseButton.apply(value);
        if (transformed.length() > 4) {
            return value;
        } else {
            return transformed;
        }
    };
}