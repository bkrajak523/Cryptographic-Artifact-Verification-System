# Phase 1.3: Quick Reference Guide

## What is Phase 1.3?

Transform raw extracted archive entries into a **canonical, deterministic form** that is immune to:
- ZIP entry ordering differences
- Path format differences (\ vs /)
- Platform-specific variations
- Archive format tricks

**Status**: ✅ **COMPLETE** - 42/42 tests passing

---

## Quick Start

```java
// 1. Extract from archive (Phase 1.2)
List<ArtifactEntry> entries = zipParser.parse(inputStream);

// 2. Canonicalize (Phase 1.3) - THIS PHASE
List<CanonicalEntry> canonical = 
    CanonicalPreNormalizer.canonicalize(entries);

// 3. Use canonical entries
for (CanonicalEntry entry : canonical) {
    System.out.println(entry.getCanonicalPath());   // Normalized path
    System.out.println(entry.getContentBytes());     // Content (copy)
    System.out.println(entry.isDirectory());         // File or directory?
}
```

---

## Key Classes (at a glance)

| Class | Purpose | Key Methods |
|-------|---------|-------------|
| **CanonicalPreNormalizer** | Public API | `canonicalize(entries)` |
| **CanonicalPathNormalizer** | Path rules | `normalize(path)`, `isDirectory(path)` |
| **CanonicalEntry** | Immutable entry | `getCanonicalPath()`, `getContentBytes()`, `isDirectory()` |
| **CanonicalEntryFactory** | Creation | `fromArtifactEntry(entry)` |
| **CanonicalEntrySorter** | Ordering | `sort(entries)` |

---

## Security Features

### Path Traversal Blocking
```java
❌ normalize("../a")           // Rejected
❌ normalize("a/../b")         // Rejected
❌ normalize("a/../../etc")    // Rejected
```

### Duplicate Detection
```java
❌ Two entries with same canonical path → Rejected
```

### Immutability
```java
✅ Entries cannot be mutated after creation
✅ Content retrieval returns defensive copy
✅ Returned lists are unmodifiable
```

---

## Normalization Rules

```
1. UTF-8 NFC normalization (handle accents)
2. \ → / (cross-platform)
3. REJECT .. (path traversal)
4. Remove ./ (redundancy)
5. REJECT leading / (canonical form)
6. REJECT empty paths
```

**Example**:
```
Input:  "a\\./b/../c.txt"
1. NFC:  "a\\./b/../c.txt" (no change, ASCII)
2. Slash: "a/./b/../c.txt"
3. Check ..: Contains ".." → REJECT ❌

Input:  "a\\./b/c.txt"
1. NFC:  "a\\./b/c.txt"
2. Slash: "a/./b/c.txt"
3. Check ..: No ".." → OK ✓
4. Remove ./: "a/b/c.txt"
5. Leading /: No "/" → OK ✓
6. Empty: Not empty → OK ✓
Output: "a/b/c.txt" ✅
```

---

## File vs Directory

```java
// Directory: ends with "/", no content
CanonicalEntry dir = new CanonicalEntry("META-INF/", new byte[0], meta);
dir.isDirectory()  // true
dir.getContentSize()  // 0

// File: doesn't end with "/", has content
CanonicalEntry file = new CanonicalEntry("App.class", bytes, meta);
file.isFile()  // true
file.getContentSize()  // > 0
```

---

## Determinism Guarantee

### Scenario 1: Different ZIP Order
```java
ZIP1: [c.txt, b.txt, a.txt]
ZIP2: [a.txt, b.txt, c.txt]

Result: Both produce same canonical list [a.txt, b.txt, c.txt]
```

### Scenario 2: Path Format
```java
ZIP1: "a\\b\\c.txt"
ZIP2: "a/b/c.txt"

Result: Both produce "a/b/c.txt"
```

### Scenario 3: Redundancy
```java
ZIP1: "a/./b.txt"
ZIP2: "a/b.txt"

Result: Both produce "a/b.txt"
```

---

## Test Summary

| Test Class | Tests | Coverage |
|-----------|-------|----------|
| CanonicalPathNormalizerTest | 21 | Path normalization, validation |
| CanonicalPreNormalizerTest | 13 | Integration, error cases |
| CanonicalPreNormalizerAdvancedTest | 8 | Real-world scenarios |
| **TOTAL** | **42** | **100% pass rate** ✅ |

---

## Common Usage Patterns

### Validate a Single Entry
```java
try {
    CanonicalEntry entry = 
        CanonicalEntryFactory.fromArtifactEntry(rawEntry);
    // Entry is valid
} catch (IllegalArgumentException e) {
    // Entry is invalid
}
```

### Get Sort Order
```java
List<String> sortedPaths = 
    CanonicalEntrySorter.getSortOrder(entries);
```

### Check if Path is Valid
```java
try {
    String normalized = CanonicalPathNormalizer.normalize(path);
    // Path is valid
} catch (IllegalArgumentException e) {
    // Path is invalid
}
```

---

## Error Cases

| Error | Cause | Fix |
|-------|-------|-----|
| `"Path traversal attempt detected"` | Contains `..` | Remove `..` sequences |
| `"Duplicate canonical path detected"` | Same path twice | Remove one entry |
| `"Path cannot start with '/'"` | Starts with `/` | Remove leading slash |
| `"Path cannot be empty"` | Empty or becomes empty | Add valid path |
| `"Directory entry must have no content"` | Dir with bytes | Remove bytes |
| `"File entry must have content"` | File with 0 bytes | Add content or change to directory |

---

## Performance

- **Time Complexity**: O(n log n) for sorting
- **Space Complexity**: O(n) for output list
- **Batch Processing**: Can handle 1000+ entries efficiently

---

## What Phase 1.3 Does NOT Do

- ❌ Cryptographic hashing
- ❌ Compression normalization
- ❌ Metadata transformation
- ❌ File system access
- ❌ Signature generation

These are handled in Phase 2+.

---

## Next Phase (Phase 2)

Will add:
1. **Metadata Normalization**: Extract semantic vs non-semantic data
2. **Content Hashing**: Compute deterministic hashes
3. **Signature Generation**: Create canonical fingerprints

---

## Verification

```bash
# Run all tests
mvn clean test

# Expected output
Tests run: 42, Failures: 0, Errors: 0
BUILD SUCCESS
```

---

## Integration Points

```
← Phase 1.2: Extraction (produces ArtifactEntry)
  ↓
  CanonicalPreNormalizer.canonicalize()
  ↓
→ Phase 2: Hashing (consumes CanonicalEntry)
```

---

## Key Takeaways

1. ✅ **Deterministic**: Same archive produces same output regardless of internal order
2. ✅ **Secure**: Path traversal and duplicate attempts are rejected
3. ✅ **Immutable**: Entries cannot be mutated after creation
4. ✅ **Cross-platform**: Windows and Unix path formats handled identically
5. ✅ **Well-tested**: 42 comprehensive tests covering all scenarios
6. ✅ **Production-ready**: SOLID principles, clean code, full documentation

---

## Further Reading

- Full documentation: [PHASE_1_3_DOCUMENTATION.md](PHASE_1_3_DOCUMENTATION.md)
- Implementation summary: [PHASE_1_3_SUMMARY.md](PHASE_1_3_SUMMARY.md)
- Test code: `src/test/java/artifact/canonical/`
- Source code: `src/main/java/artifact/canonical/`

---

**Status**: ✅ **COMPLETE AND TESTED**
