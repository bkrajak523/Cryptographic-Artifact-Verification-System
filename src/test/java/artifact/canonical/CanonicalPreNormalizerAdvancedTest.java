package artifact.canonical;

import artifact.model.ArtifactEntry;
import artifact.model.EntryMetadata;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Advanced integration tests for real-world scenarios.
 *
 * These tests simulate actual forensic use cases where the same
 * archive is extracted by different tools, on different platforms,
 * with different configurations—and must still produce identical
 * canonical representations.
 */
@DisplayName("Phase 1.3: Real-World Determinism Scenarios")
public class CanonicalPreNormalizerAdvancedTest {

    // ========== SCENARIO 1: Different ZIP Tools, Same Files ==========

    @Test
    @DisplayName("Tool Scenario: 7-Zip vs WinRAR on Windows")
    void testSameFilesFromDifferentZipTools() {
        // Real scenario: User zips with 7-Zip, verifier uses WinRAR
        // Both extract same files but might have different internal ordering
        EntryMetadata meta = new EntryMetadata(0, 0, new byte[0]);

        // 7-Zip order (typically alphabetical)
        List<ArtifactEntry> sevenZip = List.of(
            new ArtifactEntry("META-INF/", new byte[0], meta),
            new ArtifactEntry("META-INF/MANIFEST.MF", new byte[] {1, 2, 3}, meta),
            new ArtifactEntry("com/", new byte[0], meta),
            new ArtifactEntry("com/example/App.class", new byte[] {4, 5, 6}, meta)
        );

        // WinRAR order (could be different, maybe insertion order)
        List<ArtifactEntry> winRAR = List.of(
            new ArtifactEntry("com/example/App.class", new byte[] {4, 5, 6}, meta),
            new ArtifactEntry("com/", new byte[0], meta),
            new ArtifactEntry("META-INF/MANIFEST.MF", new byte[] {1, 2, 3}, meta),
            new ArtifactEntry("META-INF/", new byte[0], meta)
        );

        List<CanonicalEntry> canonical7Zip = CanonicalPreNormalizer.canonicalize(sevenZip);
        List<CanonicalEntry> canonicalWinRAR = CanonicalPreNormalizer.canonicalize(winRAR);

        // Both must produce identical results
        assertEquals(canonical7Zip.size(), canonicalWinRAR.size());
        for (int i = 0; i < canonical7Zip.size(); i++) {
            assertEquals(
                canonical7Zip.get(i).getCanonicalPath(),
                canonicalWinRAR.get(i).getCanonicalPath()
            );
        }
    }

    // ========== SCENARIO 2: Cross-Platform Path Separators ==========

    @Test
    @DisplayName("Platform Scenario: Windows extraction vs Unix verification")
    void testWindowsVsUnixPathSeparators() {
        // Real scenario: ZIP created on Windows with backslash separators,
        // verified on Unix with forward slashes
        EntryMetadata meta = new EntryMetadata(0, 0, new byte[0]);

        // Windows tool: uses backslashes
        List<ArtifactEntry> windowsExtraction = List.of(
            new ArtifactEntry("src\\main\\java\\App.java", new byte[] {1}, meta),
            new ArtifactEntry("src\\test\\java\\AppTest.java", new byte[] {2}, meta)
        );

        // Unix tool: uses forward slashes (or normalizes them)
        List<ArtifactEntry> unixExtraction = List.of(
            new ArtifactEntry("src/main/java/App.java", new byte[] {1}, meta),
            new ArtifactEntry("src/test/java/AppTest.java", new byte[] {2}, meta)
        );

        List<CanonicalEntry> canonicalWindows = CanonicalPreNormalizer.canonicalize(windowsExtraction);
        List<CanonicalEntry> canonicalUnix = CanonicalPreNormalizer.canonicalize(unixExtraction);

        // Paths must normalize to identical canonical form
        assertEquals(
            canonicalWindows.get(0).getCanonicalPath(),
            canonicalUnix.get(0).getCanonicalPath()
        );
        assertEquals("src/main/java/App.java", canonicalWindows.get(0).getCanonicalPath());
    }

    // ========== SCENARIO 3: Mixed Path Normalization ==========

    @Test
    @DisplayName("Complex Case: Dot-slash, backslashes, mixed separators")
    void testComplexPathNormalization() {
        // Real scenario: Some archives have redundant "./" in paths
        EntryMetadata meta = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> messyPaths = List.of(
            new ArtifactEntry("./src/main/App.java", new byte[] {1}, meta),
            new ArtifactEntry("src\\./main\\App.java", new byte[] {1}, meta),  // Same file, messy path
            new ArtifactEntry("src/main/Test.java", new byte[] {2}, meta)
        );

        // Should detect that first two are duplicates (after normalization)
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPreNormalizer.canonicalize(messyPaths),
            "Should detect duplicate paths after normalization"
        );
    }

    // ========== SCENARIO 4: Rejection of Suspicious Archives ==========

    @Test
    @DisplayName("Security Test: Reject malicious path traversal in archive")
    void testRejectMaliciousArchive() {
        // Real attack scenario: Attacker crafts ZIP with path traversal
        // to extract files outside intended directory
        EntryMetadata meta = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> maliciousArchive = List.of(
            new ArtifactEntry("legitimate_file.txt", new byte[] {1}, meta),
            new ArtifactEntry("../../etc/passwd", new byte[] {99}, meta)  // ATTACK
        );

        // System must reject entire archive
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPreNormalizer.canonicalize(maliciousArchive),
            "Should reject archive with path traversal attempt"
        );
    }

    // ========== SCENARIO 5: Complete JAR Fingerprinting ==========

    @Test
    @DisplayName("Real-World: Standard JAR file canonicalization")
    void testStandardJARStructure() {
        // Real scenario: Standard Java JAR with META-INF, classes, resources
        EntryMetadata meta = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> jarContents = List.of(
            new ArtifactEntry("META-INF/", new byte[0], meta),
            new ArtifactEntry("META-INF/MANIFEST.MF", new byte[] {10, 11}, meta),
            new ArtifactEntry("com/", new byte[0], meta),
            new ArtifactEntry("com/example/", new byte[0], meta),
            new ArtifactEntry("com/example/App.class", new byte[] {20, 21}, meta),
            new ArtifactEntry("com/example/Config.class", new byte[] {22, 23}, meta),
            new ArtifactEntry("resources/", new byte[0], meta),
            new ArtifactEntry("resources/config.properties", new byte[] {30, 31}, meta)
        );

        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(jarContents);

        // Verify structure is preserved and sorted
        assertEquals(8, canonical.size());

        // Expected order (lexicographic)
        assertEquals("META-INF/", canonical.get(0).getCanonicalPath());
        assertEquals("META-INF/MANIFEST.MF", canonical.get(1).getCanonicalPath());
        assertEquals("com/", canonical.get(2).getCanonicalPath());
        assertEquals("com/example/", canonical.get(3).getCanonicalPath());
        assertEquals("com/example/App.class", canonical.get(4).getCanonicalPath());
        assertEquals("com/example/Config.class", canonical.get(5).getCanonicalPath());
        assertEquals("resources/", canonical.get(6).getCanonicalPath());
        assertEquals("resources/config.properties", canonical.get(7).getCanonicalPath());

        // Verify directory vs file classification
        assertTrue(canonical.get(0).isDirectory());   // META-INF/
        assertTrue(canonical.get(1).isFile());        // MANIFEST.MF
        assertTrue(canonical.get(2).isDirectory());   // com/
        assertTrue(canonical.get(6).isDirectory());   // resources/
        assertTrue(canonical.get(7).isFile());        // config.properties
    }

    // ========== SCENARIO 6: Immutability Under Concurrent Access ==========

    @Test
    @DisplayName("Thread Safety: Concurrent reads don't affect canonical entry")
    void testImmutabilityUnderConcurrentAccess() throws InterruptedException {
        EntryMetadata meta = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("file.txt", new byte[] {1, 2, 3}, meta)
        );

        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(entries);
        CanonicalEntry entry = canonical.get(0);

        // Store original content hash
        int originalHash = java.util.Arrays.hashCode(entry.getContentBytes());

        // Multiple threads reading content shouldn't affect entry
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                byte[] contentCopy = entry.getContentBytes();
                // Try to mutate copy
                contentCopy[0] = 99;

                // Original should be unaffected
                int currentHash = java.util.Arrays.hashCode(entry.getContentBytes());
                assertEquals(originalHash, currentHash, "Content was mutated!");
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
    }

    // ========== SCENARIO 7: Large Archive Handling ==========

    @Test
    @DisplayName("Scale Test: Large archive with many entries")
    void testLargeArchiveWithManyEntries() {
        // Create a large archive structure (1000 files)
        EntryMetadata meta = new EntryMetadata(0, 0, new byte[0]);
        List<ArtifactEntry> entries = new java.util.ArrayList<>();

        // Create nested directory structure
        for (int i = 0; i < 100; i++) {
            String dir = String.format("dir%d/", i);
            entries.add(new ArtifactEntry(dir, new byte[0], meta));

            for (int j = 0; j < 10; j++) {
                String file = String.format("dir%d/file%d.txt", i, j);
                entries.add(new ArtifactEntry(file, new byte[] {(byte) (i + j)}, meta));
            }
        }

        // Should handle 1100 entries without issues
        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(entries);
        assertEquals(1100, canonical.size());

        // Verify sorted correctly
        for (int i = 1; i < canonical.size(); i++) {
            String prev = canonical.get(i - 1).getCanonicalPath();
            String curr = canonical.get(i).getCanonicalPath();
            assertTrue(prev.compareTo(curr) < 0, "Not properly sorted: " + prev + " >= " + curr);
        }
    }

    // ========== SCENARIO 8: Edge Cases in Directory Names ==========

    @Test
    @DisplayName("Edge Case: Directories with dots, numbers, special characters")
    void testDirectoryNamesWithSpecialCharacters() {
        EntryMetadata meta = new EntryMetadata(0, 0, new byte[0]);

        List<ArtifactEntry> entries = List.of(
            new ArtifactEntry("v1.0/", new byte[0], meta),
            new ArtifactEntry("v1.0/file-2024.jar", new byte[] {1}, meta),
            new ArtifactEntry("build_output/", new byte[0], meta),
            new ArtifactEntry("build_output/app_v2-beta.zip", new byte[] {2}, meta)
        );

        List<CanonicalEntry> canonical = CanonicalPreNormalizer.canonicalize(entries);
        assertEquals(4, canonical.size());

        // Verify all entries are preserved correctly
        assertEquals("build_output/", canonical.get(0).getCanonicalPath());
        assertEquals("build_output/app_v2-beta.zip", canonical.get(1).getCanonicalPath());
        assertEquals("v1.0/", canonical.get(2).getCanonicalPath());
        assertEquals("v1.0/file-2024.jar", canonical.get(3).getCanonicalPath());
    }
}
