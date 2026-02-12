package artifact.canonical;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Sorts canonical entries into a deterministic, reproducible order.
 *
 * Guarantees:
 * ✓ Identical canonical list regardless of archive order
 * ✓ Lexicographic path ordering (deterministic)
 * ✓ No duplicate paths allowed (security requirement)
 * ✓ Immutable output (defensive copy)
 *
 * Industry practice: Cryptographic systems MUST sort before hashing
 * to ensure that two archives with same content but different internal
 * order produce identical signatures.
 */
public final class CanonicalEntrySorter {

    private CanonicalEntrySorter() {
        // Utility class
    }

    /**
     * Sorts canonical entries into deterministic order.
     *
     * Rules:
     * 1. Sort by canonical path (lexicographic, ASCII order)
     * 2. Reject duplicate canonical paths (security)
     * 3. Return unmodifiable list (no external mutations)
     *
     * @param entries Unsorted list of canonical entries
     * @return Sorted, deduplicated, unmodifiable list
     * @throws IllegalArgumentException if duplicate paths detected
     */
    public static List<CanonicalEntry> sort(List<CanonicalEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return Collections.emptyList();
        }

        // STEP 1: Check for duplicate canonical paths (security requirement)
        Set<String> seenPaths = new HashSet<>();
        for (CanonicalEntry entry : entries) {
            if (!seenPaths.add(entry.getCanonicalPath())) {
                throw new IllegalArgumentException(
                    String.format(
                        "Duplicate canonical path detected: %s",
                        entry.getCanonicalPath()
                    )
                );
            }
        }

        // STEP 2: Sort by canonical path (lexicographically)
        List<CanonicalEntry> sorted = new ArrayList<>(entries);
        sorted.sort(Comparator.comparing(CanonicalEntry::getCanonicalPath));

        // STEP 3: Return as unmodifiable list (no external mutations)
        return Collections.unmodifiableList(sorted);
    }

    /**
     * Returns the deterministic sort order for a set of entries.
     * Useful for testing and debugging why a particular order was chosen.
     *
     * @param entries Entries to analyze
     * @return Paths in sorted order
     */
    public static List<String> getSortOrder(List<CanonicalEntry> entries) {
        List<String> paths = new ArrayList<>();
        sort(entries).forEach(entry -> paths.add(entry.getCanonicalPath()));
        return Collections.unmodifiableList(paths);
    }
}
