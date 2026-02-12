package artifact.serialization;

import java.util.List;

public interface CanonicalSerializer {

    /**
     * Serializes records into a deterministic byte stream.
     */
    byte[] serialize(List<CanonicalRecord> records);
}
