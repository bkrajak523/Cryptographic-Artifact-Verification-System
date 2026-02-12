package artifact.canonical;

import artifact.model.EntryMetadata;

import java.util.Arrays;
import java.util.Objects;

/**
 * Immutable, canonical representation of an archive entry.
 *
 * Design principles:
 * ✓ Final class (no subclassing)
 * ✓ All fields final
 * ✓ Defensive copying for byte[]
 * ✓ No setters
 * ✓ Value semantics (equals/hashCode based on content)
 *
 * This class represents the canonical form BEFORE hashing.
 * It ensures that:
 * - Entries cannot be mutated after creation
 * - Content is forensically preserved
 * - Ordering is deterministic
 * - Metadata is separated from data
 */
public final class CanonicalEntry {

    private final String canonicalPath;
    private final byte[] contentBytes;
    private final boolean isDirectory;
    private final EntryMetadata rawMetadata;
    private final int hashCode;

    /**
     * Creates an immutable canonical entry.
     *
     * @param canonicalPath Normalized path (pre-validated)
     * @param contentBytes File content (defensive copied)
     * @param rawMetadata Original ZIP/JAR metadata (timestamp, compression, etc.)
     */
    public CanonicalEntry(
        String canonicalPath,
        byte[] contentBytes,
        EntryMetadata rawMetadata
    ) {
        this.canonicalPath = Objects.requireNonNull(canonicalPath);
        this.contentBytes = contentBytes != null ? contentBytes.clone() : new byte[0];
        this.rawMetadata = Objects.requireNonNull(rawMetadata);
        this.isDirectory = CanonicalPathNormalizer.isDirectory(canonicalPath);

        // Pre-compute hashCode for immutability guarantee
        this.hashCode = computeHashCode();
    }

    /**
     * Returns the canonical path (immutable).
     * Format: forward slashes, no "..", no leading "/", UTF-8 NFC normalized.
     */
    public String getCanonicalPath() {
        return canonicalPath;
    }

    /**
     * Returns a defensive copy of content bytes.
     * This ensures external code cannot mutate internal state.
     */
    public byte[] getContentBytes() {
        return contentBytes.clone();
    }

    /**
     * Returns true if this entry represents a directory.
     * Determined by path ending with "/".
     */
    public boolean isDirectory() {
        return isDirectory;
    }

    /**
     * Returns true if this entry represents a file.
     * Inverse of isDirectory().
     */
    public boolean isFile() {
        return !isDirectory;
    }

    /**
     * Returns the size of content in bytes.
     */
    public int getContentSize() {
        return contentBytes.length;
    }

    /**
     * Returns original archive metadata (timestamp, compression method, extra fields).
     * This is raw, unprocessed metadata from ZIP/JAR.
     */
    public EntryMetadata getRawMetadata() {
        return rawMetadata;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CanonicalEntry)) return false;

        CanonicalEntry other = (CanonicalEntry) obj;
        return canonicalPath.equals(other.canonicalPath)
            && Arrays.equals(contentBytes, other.contentBytes)
            && isDirectory == other.isDirectory;
    }

    @Override
    public int hashCode() {
        return hashCode;
    }

    private int computeHashCode() {
        return Objects.hash(
            canonicalPath,
            Arrays.hashCode(contentBytes),
            isDirectory
        );
    }

    @Override
    public String toString() {
        return String.format(
            "CanonicalEntry{path='%s', size=%d, isDir=%b}",
            canonicalPath, contentBytes.length, isDirectory
        );
    }
}
