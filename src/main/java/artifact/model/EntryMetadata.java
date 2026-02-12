package artifact.model;

/**
 * Raw metadata extracted from archive entries.
 * This is NOT normalized yet.
 */
public final class EntryMetadata {

    private final long timestamp;
    private final int compressionMethod;
    private final byte[] extra;

    public EntryMetadata(long timestamp, int compressionMethod, byte[] extra) {
        this.timestamp = timestamp;
        this.compressionMethod = compressionMethod;
        this.extra = extra;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public int getCompressionMethod() {
        return compressionMethod;
    }

    public byte[] getExtra() {
        return extra;
    }
}
