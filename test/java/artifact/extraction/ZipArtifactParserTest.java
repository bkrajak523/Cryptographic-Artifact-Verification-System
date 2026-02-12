package artifact.extraction;

import artifact.model.ArtifactEntry;
import artifact.util.TestZips;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ZipArtifactParserTest {

    @Test
    void validZip_shouldExtractEntries() throws Exception {
        ZipArtifactParser parser = new ZipArtifactParser();
        List<ArtifactEntry> entries = parser.parse(TestZips.simpleZip());

        assertEquals(2, entries.size());
    }

    @Test
    void invalidZip_shouldFailFast() {
        ZipArtifactParser parser = new ZipArtifactParser();

        assertThrows(RuntimeException.class, () ->
                parser.parse(TestZips.invalidZip())
        );
    }
}
