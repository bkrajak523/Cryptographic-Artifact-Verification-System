package artifact.canonical;

import artifact.model.ArtifactEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Orchestrates the complete Phase 1.3 transformation:
 * Raw extracted entries → Canonical, deterministic list
 *
 * Pipeline:
 * 1. Transform each ArtifactEntry to CanonicalEntry (normalization)
 * 2. Sort deterministically by canonical path
 * 3. Return immutable, forensically-sound list
 *
 * This is the public API for Phase 1.3.
 */
public final class CanonicalPreNormalizer {

    private CanonicalPreNormalizer() {
        // Utility class
    }

    /**
     * Transforms extracted entries into canonical form.
     *
     * @param artifactEntries List from Phase 1.2 (extraction)
     * @return Canonical entries, sorted and deduplicated
     * @throws IllegalArgumentException if any entry is invalid
     */
    public static List<CanonicalEntry> canonicalize(List<ArtifactEntry> artifactEntries) {
        Objects.requireNonNull(artifactEntries, "Entries cannot be null");

        if (artifactEntries.isEmpty()) {
            return new ArrayList<>();
        }

        // PHASE 1: Transform each entry to canonical form
        List<CanonicalEntry> canonical = new ArrayList<>();
        for (ArtifactEntry entry : artifactEntries) {
            try {
                canonical.add(CanonicalEntryFactory.fromArtifactEntry(entry));
            } catch (IllegalArgumentException e) {
                // Fail fast: invalid entry detected
                throw new IllegalArgumentException(
                    String.format("Invalid entry '%s': %s", entry.getPath(), e.getMessage()),
                    e
                );
            }
        }

        // PHASE 2: Sort deterministically
        List<CanonicalEntry> sorted = CanonicalEntrySorter.sort(canonical);

        return sorted;
    }
}
