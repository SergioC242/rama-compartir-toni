package com.nihongohomebase.engine_android;

import android.content.Context;

import com.nihongohomebase.engine.FileSystemEngine;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

public class FileSystemEngineAndroid implements FileSystemEngine {
    final Context context;
    FileSystemEngineAndroid(final Context context) {
        this.context = context;
    }
    @Override
    public Optional<InputStream> openReadFromResource(String path) {
        try (InputStream stream = context.getAssets().open(path.substring(1))) {
            return Optional.of(stream);
        } catch (IOException e) {
            return Optional.empty();
        }
    }
    @Override
    public Optional<InputStream> openReadFromDisk(String path, OpenOption... openOptions) {
        Path internalPath = context.getFilesDir().toPath();
        Path target = internalPath.resolve(path);

        try {
            InputStream stream = Files.newInputStream(target, openOptions);
            return Optional.of(stream);
        } catch (IOException e) {
            return Optional.empty();
        }
    }
    @Override
    public Optional<OutputStream> openWriteFromDisk(String path, OpenOption... openOptions) {
        Path internalPath = context.getFilesDir().toPath();
        Path target = internalPath.resolve(path);

        try {
            OutputStream stream = Files.newOutputStream(target, openOptions);
            return Optional.of(stream);
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    @Override
    public String sha256(String key) {
        return sha256Impl(key);
    }
    private native String sha256Impl(String key);
    static {
        System.loadLibrary("native_filesystem");
    }
}
