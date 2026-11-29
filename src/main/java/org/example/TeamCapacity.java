package org.example;

final class TeamCapacity {
    private TeamCapacity() {
    }

    static int parse(String input) {
        int capacity = Integer.parseInt(input.strip());
        if (capacity < 2) {
            throw new NumberFormatException("Team capacity must be at least 2.");
        }
        return capacity;
    }
}
