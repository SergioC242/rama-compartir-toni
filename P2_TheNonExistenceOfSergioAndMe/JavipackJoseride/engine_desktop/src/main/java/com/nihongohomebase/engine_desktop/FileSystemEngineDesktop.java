package com.nihongohomebase.engine_desktop;

import com.nihongohomebase.engine.FileSystemEngine;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

public class FileSystemEngineDesktop implements FileSystemEngine {
    @Override
    public Optional<InputStream> openReadFromResource(String path) {
        try (InputStream stream = FileSystemEngine.class.getResourceAsStream(path)) {
            if (stream != null) {
                return Optional.of(stream);
            } else {
                return Optional.empty();
            }
        } catch (IOException e) {
            return Optional.empty();
        }
    }
    @Override
    public Optional<InputStream> openReadFromDisk(String path, OpenOption... openOptions) {
        try {
            InputStream stream = Files.newInputStream(Path.of(path), openOptions);
            return Optional.of(stream);
        } catch (IOException e) {
            return Optional.empty();
        }
    }
    @Override
    public Optional<OutputStream> openWriteFromDisk(String path, OpenOption... openOptions) {
        try {
            OutputStream stream = Files.newOutputStream(Path.of(path), openOptions);
            return Optional.of(stream);
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    // Source - https://stackoverflow.com/a/9855338
    // Posted by maybeWeCouldStealAVan, modified by community. See post 'Timeline' for change history
    // Retrieved 2026-11-26, License - CC BY-SA 4.0
    private static final byte[] HEX_ARRAY = "0123456789ABCDEF".getBytes(StandardCharsets.US_ASCII);
    private static String bytesToHex(byte[] bytes) {
        byte[] hexChars = new byte[bytes.length * 2];
        for (int j = 0; j < bytes.length; j++) {
            int v = bytes[j] & 0xFF;
            hexChars[j * 2] = HEX_ARRAY[v >>> 4];
            hexChars[j * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars, StandardCharsets.UTF_8);
    }

    @Override
    public String sha256(String key) {
        MessageDigest messageDigest = null;
        try {
            messageDigest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            return key;
        }
        byte[] hash = messageDigest.digest(key.getBytes());
        return bytesToHex(hash);
    }
}
