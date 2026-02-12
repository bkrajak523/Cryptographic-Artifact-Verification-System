package artifact.extraction;

import artifact.intake.ArtifactType;

public final class ArtifactParserFactory {

    private ArtifactParserFactory() {}

    public static ArtifactParser create(ArtifactType type) {
        return switch (type) {
            case ZIP -> new ZipArtifactParser();
            case JAR -> new JarArtifactParser();
        };
    }
}
