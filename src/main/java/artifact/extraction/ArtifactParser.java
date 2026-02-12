package artifact.extraction;

import artifact.model.ArtifactEntry;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.List;

public interface ArtifactParser {

    /**
     * Extracts entries from an archive.
     * Entry order MUST NOT be assumed.
     */

    List<ArtifactEntry> parse(BufferedInputStream input) throws IOException;

}