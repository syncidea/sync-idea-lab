package dev.syncidea.lab.planning;

import java.util.List;

public final class DependencyPlanner {
    private DependencyPlanner() {
    }

    public record Dependency(String prerequisite, String dependent) {
    }

    public static List<String> plan(List<String> jobs, List<Dependency> dependencies) {
        throw new UnsupportedOperationException("Implement SIL-010");
    }
}
