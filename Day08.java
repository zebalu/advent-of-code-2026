void main() {
    var input = readInput();
    String seed = input.getFirst().split(" ")[1];
    int start = Integer.parseInt(input.get(1).split(": ")[1]);
    int length = Integer.parseInt(input.getLast().split(": ")[1]);
    long jump = 100_000_000_000_000L;
    IO.println(substringAt(seed, start-1, length));
    IO.println(substringAt(seed, jump + start - 1, length));
}

String substringAt(String seed, long beginIndex, int length) {
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
        result.append(charAt(seed, beginIndex + i));
    }
    return result.toString();
}

char charAt(String seed, long index) {
    int seedLen = seed.length();
    long current = index;
    while (current >= seedLen) {
        int stepCount = findSteps(current - seed.length() + 1);
        long stepStart = seed.length() + stepCount * (stepCount - 1L) / 2;
        long offset = current - stepStart;
        long posInSlice = (stepCount - 1) - offset;
        long sliceStart = stepCount - 1;
        current = sliceStart + posInSlice;
    }
    return seed.charAt((int) current);
}

int findSteps(long desiredLength) {
    double fromGaussSum = (-1.0 + Math.sqrt(1.0 + 4.0 * 2.0 * desiredLength)) / 2.0;
    int stepCandidate = (int) fromGaussSum;
    if (stepCandidate * (stepCandidate + 1L) / 2 >= desiredLength) {
        return stepCandidate;
    } else {
        return stepCandidate + 1;
    }
}

List<String> readInput() {
    try {
        return Files.readAllLines(Paths.get("input08.txt"));
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}