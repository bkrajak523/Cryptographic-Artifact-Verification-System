package artifact.model;

import java.util.Arrays;

public final class ArtifactEntry {

    private final String path;
    private final byte[] content;
    private final EntryMetadata metadata;

    public ArtifactEntry(String path, byte[] content, EntryMetadata metadata) {
        this.path = path;
        this.content = content.clone(); // defensive copy
        this.metadata = metadata;
    }

    public String getPath() {
        return path;
    }

    public byte[] getContent() {
        return content.clone(); // immutability guarantee
    }

    public EntryMetadata getMetadata() {
        return metadata;
    }
}
