package artifact.canonical;

import artifact.model.ArtifactEntry;
import artifact.model.EntryMetadata;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the complete Phase 1.3 pipeline.
 *
 * Verifies end-to-end behavior:
 * ✓ Same files, different ZIP order → identical canonical lists
 * ✓ Path format differences → identical canonical paths
 * ✓ Deterministic output
 * ✓ Invalid entries rejected
 */
public class CanonicalPreNormalizerTest {

    // ========== DETERMINISTIC ORDERING ==========

    @Test
    void testDeterministicOrdering_differentZipOrders() {
        // Scenario: Two ZIPs with same files but different internal ordering
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        // ZIP 1: Files in order [c, b, a]
        List<ArtifactEntry> zip1 = List.of(
            new ArtifactEntry("file_c.txt", new byte[] {3}, metadata),
            new ArtifactEntry("file_b.txt", new byte[] {2}, metadata),
            new ArtifactEntry("file_a.txt", new byte[] {1}, metadata)
        );

        // ZIP 2: Same files, different order [a, b, c]
        List<ArtifactEntry> zip2 = List.of(
            new ArtifactEntry("file_a.txt", new byte[] {1}, metadata),
            new ArtifactEntry("file_b.txt", new byte[] {2}, metadata),
            new ArtifactEntry("file_c.txt", new byte[] {3}, metadata)
        );

        // Both should produce identical canonical lists
        List<CanonicalEntry> canonical1 = CanonicalPreNormalizer.canonicalize(zip1);
        List<CanonicalEntry> canonical2 = CanonicalPreNormalizer.canonicalize(zip2);

        assertEquals(canonical1.size(), canonical2.size());
        for (int i = 0; i < canonical1.size(); i++) {
            assertEquals(
                canonical1.get(i).getCanonicalPath(),
                canonical2.get(i).getCanonicalPath()
            );
        }
    }

    @Test
    void testExpectedSortOrder() {
        // Canonical order should be lexicographic by path
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> unsorted = List.of(
            new ArtifactEntry("z/file.txt", new byte[] {1}, metadata),
            new ArtifactEntry("a/file.txt", new byte[] {2}, metadata),
            new ArtifactEntry("m/file.txt", new byte[] {3}, metadata)
        );

        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(unsorted);

        assertEquals("a/file.txt", canonical.get(0).getCanonicalPath());
        assertEquals("m/file.txt", canonical.get(1).getCanonicalPath());
        assertEquals("z/file.txt", canonical.get(2).getCanonicalPath());
    }

    // ========== PATH FORMAT NORMALIZATION ==========

    @Test
    void testPathNormalization_backslashesAndDots() {
        // Different path formats should normalize to same result
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries1 = List.of(
            new ArtifactEntry("a\\b\\c.txt", new byte[] {1}, metadata)
        );

        List<ArtifactEntry> entries2 = List.of(
            new ArtifactEntry("a/./b/./c.txt", new byte[] {1}, metadata)
        );

        List<CanonicalEntry> canonical1 = CanonicalPreNormalizer.canonicalize(entries1);
        List<CanonicalEntry> canonical2 = CanonicalPreNormalizer.canonicalize(entries2);

        assertEquals(
            canonical1.get(0).getCanonicalPath(),
            canonical2.get(0).getCanonicalPath()
        );
        assertEquals("a/b/c.txt", canonical1.get(0).getCanonicalPath());
    }

    // ========== INVALID ENTRY REJECTION ==========

    @Test
    void testRejectPathTraversal_failFast() {
        // Invalid path should be rejected immediately
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("a/b.txt", new byte[] {1}, metadata),
            new ArtifactEntry("../../../etc/passwd", new byte[] {2}, metadata)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPreNormalizer.canonicalize(entries),
            "Should reject path traversal attempt"
        );
    }

    @Test
    void testRejectDuplicatePaths() {
        // Two entries with same canonical path → reject
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("file.txt", new byte[] {1}, metadata),
            new ArtifactEntry("file.txt", new byte[] {2}, metadata)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPreNormalizer.canonicalize(entries),
            "Should reject duplicate canonical paths"
        );
    }

    @Test
    void testRejectDuplicatesPaths_normalizedForm() {
        // "a/b.txt" and "a\\b.txt" both normalize to same path
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("a/b.txt", new byte[] {1}, metadata),
            new ArtifactEntry("a\\b.txt", new byte[] {2}, metadata)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPreNormalizer.canonicalize(entries),
            "Should detect duplicate paths even after normalization"
        );
    }

    // ========== DIRECTORY HANDLING ==========

    @Test
    void testDirectoryAndFileHandling() {
        // Directories and files should be distinguished correctly
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("dir/", new byte[0], metadata),
            new ArtifactEntry("dir/file.txt", new byte[] {1}, metadata)
        );

        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(entries);

        assertEquals(2, canonical.size());
        assertTrue(canonical.get(0).isDirectory());
        assertTrue(canonical.get(1).isFile());
    }

    @Test
    void testRejectDirectoryWithContent() {
        // Directory entries must have no content
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("dir/", new byte[] {1, 2, 3}, metadata)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPreNormalizer.canonicalize(entries),
            "Directory entry cannot have content"
        );
    }

    @Test
    void testRejectFileWithoutContent() {
        // File entries must have content
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("file.txt", new byte[0], metadata)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPreNormalizer.canonicalize(entries),
            "File entry must have content"
        );
    }

    // ========== IMMUTABILITY ==========

    @Test
    void testImmutability_contentCannotBeMutated() {
        // Modifying the original byte[] should not affect canonical entry
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);
        byte[] mutableContent = new byte[] {1, 2, 3};

        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("file.txt", mutableContent, metadata)
        );

        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(entries);
        byte[] originalContent = canonical.get(0).getContentBytes().clone();

        // Mutate original
        mutableContent[0] = 99;

        // Canonical should be unaffected
        byte[] retrievedContent = canonical.get(0).getContentBytes();
        assertArrayEquals(originalContent, retrievedContent);
    }

    @Test
    void testImmutability_cannotModifyReturnedList() {
        // Modifying the returned list should not affect internal state
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries = new ArrayList<>();
        entries.add(new ArtifactEntry("file.txt", new byte[] {1}, metadata));

        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(entries);

        assertThrows(
            UnsupportedOperationException.class,
            () -> canonical.add(new CanonicalEntry("new.txt", new byte[0], metadata)),
            "Returned list should be unmodifiable"
        );
    }

    // ========== EDGE CASES ==========

    @Test
    void testEmptyList() {
        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(new ArrayList<>());
        assertTrue(canonical.isEmpty());
    }

    @Test
    void testSingleEntry() {
        EntryMetadata metadata = new EntryMetadata(0, 0, new byte[0]);
        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("only.txt", new byte[] {1}, metadata)
        );

        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(entries);
        assertEquals(1, canonical.size());
        assertEquals("only.txt", canonical.get(0).getCanonicalPath());
    }
}
