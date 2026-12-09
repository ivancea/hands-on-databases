package xyz.ivancea.handsondatabases.shared.helpers;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Helper for file operations.
 * <p>
 *     All input paths are relative to the task directory.
 * </p>
 * <p>
 *     This class provides basic file operations,
 *     but manual handling through the {@link #directory} field may be required.
 * </p>
 * <p>
 *     It's recommended to read the methods and understand their behavior
 *     before using them, and potentially using the appropriate APIs directly.
 * </p>
 * <p>
 *     Feel free to create your own classes and helpers on the tasks.
 * </p>
 * @param directory the base directory where data files are located. Fully managed by the actual task.
 */
public record FileHelper(Path directory) {

    /**
     * Get a {@code Path} object for the given file.
     */
    public Path resolve(String fileName) {
        return directory.resolve(fileName);
    }

    /**
     * Returns {@code true} if the file exists, {@code false} otherwise.
     */
    public boolean exists(String fileName) {
        return Files.exists(resolve(fileName));
    }

    /**
     * Create a file.
     * Returns {@code false} if it already exists, {@code true} otherwise.
     */
    public boolean create(String fileName) {
        try {
            Files.createFile(resolve(fileName));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Deletes a file. Returns {@code true} if it worked, {@code false} if it didn't exist or if it failed.
     */
    public boolean delete(String fileName) {
        try {
            return Files.deleteIfExists(resolve(fileName));
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Opens a {@code FileChannel} for the file.
     */
    public FileChannel open(String fileName) throws IOException {
        return FileChannel.open(resolve(fileName), StandardOpenOption.READ, StandardOpenOption.WRITE);
    }

    /**
     * Opens an {@code InputStream} for the file.
     */
    public InputStream read(String fileName) throws IOException {
        return Files.newInputStream(resolve(fileName));
    }

    /**
     * Opens an {@code OutputStream} for the file, with the fiven options.
     */
    public OutputStream write(String fileName, OpenOption... options) throws IOException {
        return Files.newOutputStream(resolve(fileName), options);
    }
}
