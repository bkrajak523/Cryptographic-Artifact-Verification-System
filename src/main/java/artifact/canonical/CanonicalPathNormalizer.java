package artifact.canonical;

import java.text.Normalizer;
import java.util.Objects;

/**
 * Normalizes archive entry paths to a deterministic canonical form.
 *
 * Security-critical requirements:
 * ✓ Rejects path traversal attempts (..)
 * ✓ Normalizes platform differences (\ → /)
 * ✓ Enforces UTF-8 NFC normalization
 * ✓ Removes redundant current-directory markers (./)
 * ✓ Rejects leading slashes
 * ✓ Rejects empty paths
 *
 * Industry standard: Used by cryptographic integrity systems to ensure
 * identical signatures across different archive formats/platforms.
 */
public final class CanonicalPathNormalizer {

    private CanonicalPathNormalizer() {
        // Utility class
    }

    /**
     * Normalizes a raw archive path to canonical form.
     *
     * @param rawPath Path from archive entry
     * @return Normalized path (forward slashes, no redundancy)
     * @throws IllegalArgumentException if path is invalid
     */
    public static String normalize(String rawPath) {
        Objects.requireNonNull(rawPath, "Path cannot be null");

        // STEP 1: Apply UTF-8 NFC normalization
        String normalized = Normalizer.normalize(rawPath, Normalizer.Form.NFC);

        // STEP 2: Convert backslashes to forward slashes (Windows → Unix)
        normalized = normalized.replace('\\', '/');

        // STEP 3: SECURITY CHECK - Reject path traversal (..) BEFORE any other processing
        if (normalized.contains("..")) {
            throw new IllegalArgumentException(
                String.format("Path traversal attempt detected: %s", rawPath)
            );
        }

        // STEP 4: Remove redundant current-directory markers (./)
        while (normalized.contains("./")) {
            normalized = normalized.replace("./", "");
        }

        // STEP 5: Reject leading slashes (canonical form: no leading /)
        if (normalized.startsWith("/")) {
            throw new IllegalArgumentException(
                String.format("Path cannot start with '/': %s", rawPath)
            );
        }

        // STEP 6: Reject empty paths (after normalization)
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(
                String.format("Path cannot be empty or resolve to empty: %s", rawPath)
            );
        }

        return normalized;
    }

    /**
     * Identifies if a path represents a directory entry.
     * Directories in archives conventionally end with "/".
     *
     * @param canonicalPath Already normalized path
     * @return true if path ends with "/"
     */
    public static boolean isDirectory(String canonicalPath) {
        return canonicalPath.endsWith("/");
    }

    /**
     * Validates that a directory entry has no content.
     * This is a semantic rule: directories are markers, not data containers.
     *
     * @param canonicalPath Path to validate
     * @param contentBytes Content of entry
     * @throws IllegalArgumentException if directory has non-empty content
     */
    public static void validateDirectoryContent(String canonicalPath, byte[] contentBytes) {
        if (isDirectory(canonicalPath) && contentBytes != null && contentBytes.length > 0) {
            throw new IllegalArgumentException(
                String.format("Directory entry '%s' must have no content (found %d bytes)",
                    canonicalPath, contentBytes.length)
            );
        }
    }

    /**
     * Ensures a path is a valid file entry.
     * Files cannot end with "/" and must have content.
     *
     * @param canonicalPath Path to validate
     * @param contentBytes Content of entry
     * @throws IllegalArgumentException if validation fails
     */
    public static void validateFileContent(String canonicalPath, byte[] contentBytes) {
        if (canonicalPath.endsWith("/")) {
            throw new IllegalArgumentException(
                String.format("File entry cannot end with '/': %s", canonicalPath)
            );
        }

        if (contentBytes == null || contentBytes.length == 0) {
            throw new IllegalArgumentException(
                String.format("File entry '%s' must have content", canonicalPath)
            );
        }
    }
}
