package artifact.model;

public final class RawEntryMetadata {

    private final long timestamp;
    private final int compressionMethod;
    private final byte[] extra;

    public RawEntryMetadata(long timestamp, int compressionMethod, byte[] extra) {
        this.timestamp = timestamp;
        this.compressionMethod = compressionMethod;
        this.extra = extra.clone();
    }

    public long getTimestamp() {
        return timestamp;
    }

    public int getCompressionMethod() {
        return compressionMethod;
    }

    public byte[] getExtra() {
        return extra.clone();
    }
}
