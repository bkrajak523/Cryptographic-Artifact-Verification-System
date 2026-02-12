package artifact.normalization;

import artifact.model.EntryMetadata;

public interface MetadataNormalizer {

    /**
     * Normalizes metadata so non-semantic differences
     * do not affect hashing.
     */
    NormalizedMetadata normalize(EntryMetadata metadata);
}
