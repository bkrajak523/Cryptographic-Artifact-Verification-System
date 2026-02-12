package artifact.intake;

import java.io.BufferedInputStream;
import java.io.IOException;

public final class ArtifactDetector {

    private ArtifactDetector() {}

    public static ArtifactType detect(BufferedInputStream in) throws IOException {
        in.mark(4);
        int b1 = in.read();
        int b2 = in.read();
        in.reset();

        // ZIP/JAR magic: 0x50 0x4B
        if (b1 == 0x50 && b2 == 0x4B) {
            return ArtifactType.ZIP;
        }

        throw new IllegalArgumentException("Unsupported or invalid archive format");
    }
}
