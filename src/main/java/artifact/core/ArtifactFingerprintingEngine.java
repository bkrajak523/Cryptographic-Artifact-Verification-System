package artifact.core;

import java.io.InputStream;

public interface ArtifactFingerprintingEngine {

    /**
     * Generates a fingerprint for the given artifact.
  
     */
    String fingerprint(InputStream artifactStream);
}