package artifact.canonical;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CanonicalPathNormalizer.
 *
 * These tests verify that path normalization is:
 * ✓ Deterministic (same input → same output)
 * ✓ Secure (rejects traversal attempts)
 * ✓ Cross-platform (\ and / normalized)
 * ✓ Fail-fast (invalid inputs rejected immediately)
 */
public class CanonicalPathNormalizerTest {

    // ========== CROSS-PLATFORM NORMALIZATION ==========

    @Test
    void testBackslashToForwardSlash() {
        // Windows paths should be converted to Unix format
        String result = CanonicalPathNormalizer.normalize("a\\b\\c.txt");
        assertEquals("a/b/c.txt", result);
    }

    @Test
    void testMixedSlashes() {
        // Mixed separators should be normalized
        String result = CanonicalPathNormalizer.normalize("a\\b/c\\d.txt");
        assertEquals("a/b/c/d.txt", result);
    }

    // ========== REDUNDANCY REMOVAL ==========

    @Test
    void testRemoveCurrentDirectoryMarker() {
        // "./" should be removed
        String result = CanonicalPathNormalizer.normalize("./a/b.txt");
        assertEquals("a/b.txt", result);
    }

    @Test
    void testRemoveMultipleCurrentDirectoryMarkers() {
        // Multiple "./" should all be removed
        String result = CanonicalPathNormalizer.normalize("a/./b/./c.txt");
        assertEquals("a/b/c.txt", result);
    }

    // ========== SECURITY: PATH TRAVERSAL REJECTION ==========

    @Test
    void testRejectPathTraversal() {
        // ".." is a security violation - reject immediately
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.normalize("a/../b.txt"),
            "Should reject path traversal (..)"
        );
    }

    @Test
    void testRejectPathTraversalAtStart() {
        // "../.." attempts to escape root
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.normalize("../a/b.txt"),
            "Should reject relative path traversal"
        );
    }

    @Test
    void testRejectPathTraversalHidden() {
        // Even hidden/obfuscated traversal should be caught
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.normalize("a/b/../../../etc/passwd"),
            "Should reject even complex path traversal"
        );
    }

    // ========== LEADING SLASH REJECTION ==========

    @Test
    void testRejectLeadingSlash() {
        // Canonical form: no leading "/"
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.normalize("/a/b.txt"),
            "Should reject leading slash"
        );
    }

    @Test
    void testRejectMultipleLeadingSlashes() {
        // Even with normalization, leading slash is invalid
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.normalize("///a/b.txt"),
            "Should reject multiple leading slashes"
        );
    }

    // ========== EMPTY PATH REJECTION ==========

    @Test
    void testRejectEmptyPath() {
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.normalize(""),
            "Should reject empty path"
        );
    }

    @Test
    void testRejectPathThatBecomesEmpty() {
        // If after removing redundancy, path is empty, reject it
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.normalize("./"),
            "Should reject paths that become empty"
        );
    }

    // ========== DIRECTORY DETECTION ==========

    @Test
    void testIsDirectory_withTrailingSlash() {
        assertTrue(CanonicalPathNormalizer.isDirectory("a/b/"));
    }

    @Test
    void testIsDirectory_file() {
        assertFalse(CanonicalPathNormalizer.isDirectory("a/b.txt"));
    }

    @Test
    void testIsDirectory_rootMarker() {
        assertTrue(CanonicalPathNormalizer.isDirectory("META-INF/"));
    }

    // ========== DIRECTORY CONTENT VALIDATION ==========

    @Test
    void testValidateDirectoryContent_valid() {
        // Directories with no content are valid
        assertDoesNotThrow(() ->
            CanonicalPathNormalizer.validateDirectoryContent("dir/", new byte[0])
        );
    }

    @Test
    void testValidateDirectoryContent_invalid() {
        // Directories with content are rejected (semantic violation)
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.validateDirectoryContent(
                "dir/",
                new byte[] {1, 2, 3}
            ),
            "Directory cannot have content"
        );
    }

    // ========== FILE CONTENT VALIDATION ==========

    @Test
    void testValidateFileContent_valid() {
        // Files with content are valid
        assertDoesNotThrow(() ->
            CanonicalPathNormalizer.validateFileContent(
                "file.txt",
                new byte[] {1, 2, 3}
            )
        );
    }

    @Test
    void testValidateFileContent_cantEndWithSlash() {
        // Files cannot end with "/" (that marks directories)
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.validateFileContent(
                "invalid/",
                new byte[] {1}
            ),
            "File path cannot end with /"
        );
    }

    @Test
    void testValidateFileContent_needsContent() {
        // Files must have content
        assertThrows(
            IllegalArgumentException.class,
            () -> CanonicalPathNormalizer.validateFileContent(
                "file.txt",
                new byte[0]
            ),
            "File must have content"
        );
    }

    // ========== DETERMINISM ==========

    @Test
    void testDeterminism_sameInputAlwaysSameOutput() {
        String path1 = CanonicalPathNormalizer.normalize("a\\./b/c.txt");
        String path2 = CanonicalPathNormalizer.normalize("a\\./b/c.txt");
        assertEquals(path1, path2);
    }

    @Test
    void testDeterminism_acrossMultipleCalls() {
        // Calling 100 times must produce identical results
        String expected = CanonicalPathNormalizer.normalize("a/b/c.txt");
        for (int i = 0; i < 100; i++) {
            assertEquals(expected, CanonicalPathNormalizer.normalize("a/b/c.txt"));
        }
    }
}
