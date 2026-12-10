package com.nihongohomebase.engine;


import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.OpenOption;
import java.util.Optional;

public interface FileSystemEngine {
    Optional<InputStream> openReadFromResource(final String path);
    Optional<InputStream> openReadFromDisk(final String path, OpenOption... openOptions);
    Optional<OutputStream> openWriteFromDisk(final String path, OpenOption... openOptions);
    String sha256(final String key);
}
