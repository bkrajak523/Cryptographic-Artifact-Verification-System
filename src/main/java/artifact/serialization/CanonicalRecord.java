package artifact.serialization;

import java.util.Objects;

public final class CanonicalRecord {

    private final String normalizedPath;
    private final String contentHash;

    public CanonicalRecord(String normalizedPath, String contentHash) {
        this.normalizedPath = Objects.requireNonNull(normalizedPath);
        this.contentHash = Objects.requireNonNull(contentHash);
    }

    public String getNormalizedPath() {
        return normalizedPath;
    }

    public String getContentHash() {
        return contentHash;
    }
}
