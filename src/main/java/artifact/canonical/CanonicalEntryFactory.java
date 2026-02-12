package artifact.canonical;

import artifact.model.ArtifactEntry;

import java.util.Objects;

/**
 * Factory for creating CanonicalEntry from raw ArtifactEntry.
 *
 * Responsibilities:
 * ✓ Transform raw archive entry → canonical entry
 * ✓ Validate path normalization
 * ✓ Validate entry type consistency (file vs directory)
 * ✓ Reject invalid entries (fail fast)
 *
 * This is the conversion point between Phase 1.2 (extraction)
 * and Phase 1.3 (canonicalization).
 */
public final class CanonicalEntryFactory {

    private CanonicalEntryFactory() {
        // Utility class
    }

    /**
     * Transforms an extracted ArtifactEntry into a canonical entry.
     *
     * @param artifactEntry Raw entry from extraction phase
     * @return Canonical entry (immutable)
     * @throws IllegalArgumentException if entry is invalid
     */
    public static CanonicalEntry fromArtifactEntry(ArtifactEntry artifactEntry) {
        Objects.requireNonNull(artifactEntry, "ArtifactEntry cannot be null");

        String rawPath = artifactEntry.getPath();
        byte[] content = artifactEntry.getContent();

        // STEP 1: Normalize the path
        String canonicalPath = CanonicalPathNormalizer.normalize(rawPath);

        // STEP 2: Determine entry type (file vs directory)
        boolean isDirectory = CanonicalPathNormalizer.isDirectory(canonicalPath);

        // STEP 3: Validate entry type consistency
        if (isDirectory) {
            // Directory entries must have no content
            CanonicalPathNormalizer.validateDirectoryContent(canonicalPath, content);
        } else {
            // File entries must have content
            CanonicalPathNormalizer.validateFileContent(canonicalPath, content);
        }

        // STEP 4: Create and return immutable entry
        return new CanonicalEntry(
            canonicalPath,
            content,
            artifactEntry.getMetadata()
        );
    }
}
