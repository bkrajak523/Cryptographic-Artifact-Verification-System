package artifact.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class TestZips {

    public static InputStream simpleZip() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ZipOutputStream zip = new ZipOutputStream(out);

        zip.putNextEntry(new ZipEntry("a.txt"));
        zip.write("hello".getBytes());
        zip.closeEntry();

        zip.putNextEntry(new ZipEntry("b.txt"));
        zip.write("world".getBytes());
        zip.closeEntry();

        zip.close();
        return new ByteArrayInputStream(out.toByteArray());
    }

    public static InputStream invalidZip() {
        return new ByteArrayInputStream(new byte[]{1, 2, 3});
    }
}
