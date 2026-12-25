package holdmydongle.uncobbled;

import java.util.stream.IntStream;

/** Spreads a large piece of work over a few processor cores and waits for all of it. Small ones run right here. */
final class Split {
    private static int most = Math.min(8, Runtime.getRuntime().availableProcessors());

    private Split() {}

    interface Job { void run(int from, int to); }

    static void run(int count, int each, Job job) {
        int parts = Math.min(most, count / each);
        if (parts < 2) { job.run(0, count); return; }
        IntStream.range(0, parts).parallel().forEach(i -> job.run((int) ((long) count * i / parts), (int) ((long) count * (i + 1) / parts)));
    }
}
