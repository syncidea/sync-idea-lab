package dev.syncidea.lab.planning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.syncidea.lab.planning.DependencyPlanner.Dependency;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class DependencyPlannerTest {
    @Test
    void newlyReadyJobCanPrecedeAnAlreadyReadyJob() {
        List<Dependency> edges = List.of(new Dependency("api", "web"), new Dependency("db", "api"));

        assertEquals(List.of("db", "api", "docs", "web"),
                DependencyPlanner.plan(List.of("web", "db", "api", "docs"), edges));
    }

    @Test
    void processesDiamondAndIgnoresDuplicateEdges() {
        List<Dependency> edges = List.of(new Dependency("start", "a"), new Dependency("start", "a"),
                new Dependency("start", "b"), new Dependency("a", "finish"), new Dependency("b", "finish"));

        assertEquals(List.of("start", "a", "b", "finish"),
                DependencyPlanner.plan(List.of("a", "b", "finish", "start"), edges));
    }

    @Test
    void sortsIndependentJobsAndLeavesListsUnchanged() {
        List<String> jobs = new ArrayList<>(List.of("z", "a", "A"));
        List<Dependency> edges = new ArrayList<>(List.of(new Dependency("A", "z")));
        List<String> originalJobs = List.copyOf(jobs);
        List<Dependency> originalEdges = List.copyOf(edges);

        assertEquals(List.of("A", "a", "z"), DependencyPlanner.plan(jobs, edges));
        assertEquals(originalJobs, jobs);
        assertEquals(originalEdges, edges);
        assertEquals(List.of(), DependencyPlanner.plan(List.of(), List.of()));
    }

    @Test
    void rejectsCycleInAnOtherwiseRunnableGraph() {
        assertThrows(IllegalStateException.class, () -> DependencyPlanner.plan(List.of("a", "b", "free"),
                List.of(new Dependency("a", "b"), new Dependency("b", "a"))));
    }

    @Test
    void treatsSelfDependencyAsACycle() {
        assertThrows(IllegalStateException.class, () -> DependencyPlanner.plan(List.of("a"),
                List.of(new Dependency("a", "a"))));
    }

    @Test
    void rejectsInvalidJobsAndUnknownEdgeEndpoints() {
        assertThrows(IllegalArgumentException.class, () -> DependencyPlanner.plan(List.of("a", "a"), List.of()));
        assertThrows(IllegalArgumentException.class, () -> DependencyPlanner.plan(List.of(" "), List.of()));
        assertThrows(IllegalArgumentException.class, () -> DependencyPlanner.plan(List.of("a"),
                List.of(new Dependency("missing", "a"))));
        assertThrows(IllegalArgumentException.class, () -> DependencyPlanner.plan(List.of("a"),
                List.of(new Dependency("a", "missing"))));
    }

    @Test
    void rejectsNullInput() {
        assertThrows(NullPointerException.class, () -> DependencyPlanner.plan(null, List.of()));
        assertThrows(NullPointerException.class, () -> DependencyPlanner.plan(List.of("a"), null));
        assertThrows(NullPointerException.class, () -> DependencyPlanner.plan(Collections.singletonList(null), List.of()));
        assertThrows(NullPointerException.class, () -> DependencyPlanner.plan(List.of("a"), Collections.singletonList(null)));
        assertThrows(NullPointerException.class, () -> DependencyPlanner.plan(List.of("a"),
                List.of(new Dependency("a", null))));
    }

    @Test
    void supportsAChainOfFiftyThousandJobs() {
        List<String> expected = new ArrayList<>();
        List<Dependency> edges = new ArrayList<>();
        String previous = null;
        for (int i = 0; i < 50_000; i++) {
            String job = "job" + i;
            expected.add(job);
            if (previous != null) {
                edges.add(new Dependency(previous, job));
            }
            previous = job;
        }
        List<String> input = new ArrayList<>(expected);
        Collections.reverse(input);

        assertEquals(expected, DependencyPlanner.plan(input, edges));
    }
}
