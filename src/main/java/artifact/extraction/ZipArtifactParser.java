package artifact.extraction;

import artifact.model.ArtifactEntry;
import artifact.model.EntryMetadata;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class ZipArtifactParser implements ArtifactParser {

    @Override
    public List<ArtifactEntry> parse(BufferedInputStream input) throws IOException {
        List<ArtifactEntry> entries = new ArrayList<>();

        try (ZipInputStream zis = new ZipInputStream(input)) {
            ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }

                byte[] content = readEntryBytes(zis);

                EntryMetadata metadata = new EntryMetadata(
                        entry.getTime(),
                        entry.getMethod(),
                        entry.getExtra()
                );

                entries.add(new ArtifactEntry(
                        entry.getName(),
                        content,
                        metadata
                ));
            }
        }

        return entries;
    }

    private byte[] readEntryBytes(ZipInputStream zis) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];

        int read;
        while ((read = zis.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }

        return out.toByteArray();
    }
}
