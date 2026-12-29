package com.jay.wahoo.ai;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.Properties;

/** Release identity follows the loaded actor digest, not the mutable model filename. */
public record ModelRelease(String version, String releaseDate) {
    private static final Properties RELEASES = load();

    private static Properties load() {
        Properties releases = new Properties();
        try (InputStream input = ModelRelease.class.getResourceAsStream("/model-releases.properties")) {
            if (input != null) {
                releases.load(input);
            }
            return releases;
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    public static Optional<ModelRelease> find(String sha256) {
        String entry = RELEASES.getProperty(sha256);
        if (entry == null) return Optional.empty();
        String[] values = entry.split(",", 2);
        return Optional.of(new ModelRelease(values[0], values[1]));
    }
}
