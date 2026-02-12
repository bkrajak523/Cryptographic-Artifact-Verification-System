package artifact.extraction;

import artifact.model.ArtifactEntry;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.List;

public final class JarArtifactParser implements ArtifactParser {

    private final ZipArtifactParser zipParser = new ZipArtifactParser();

    @Override
    public List<ArtifactEntry> parse(BufferedInputStream input) throws IOException {
        return zipParser.parse(input);
    }
}
