package com.careflow.data;

import com.careflow.exception.DataException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class FileManager<T extends Serializable> {
    private final Path file;
    private final Class<T> type;

    public FileManager(Path file, Class<T> type) {
        this.file = file;
        this.type = type;
    }

    public Path getFile() { return file; }

    public Path getBackupFile() { return sibling(".bak"); }

    public boolean exists() { return Files.isRegularFile(file); }

    public T load() { return read(file); }

    public T loadBackup() { return read(getBackupFile()); }

    public boolean backupExists() { return Files.isRegularFile(getBackupFile()); }

    public void save(T data) {
        byte[] bytes = serialize(data);
        Path tmp = sibling(".tmp");
        try {
            Path dir = file.toAbsolutePath().getParent();
            if (dir != null) Files.createDirectories(dir);
            Files.write(tmp, bytes);
            if (exists()) Files.copy(file, getBackupFile(), StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException e) {
            try { Files.deleteIfExists(tmp); } catch (IOException ignored) {  }
            throw new DataException("Could not save data to " + file.getFileName() + ": " + e.getMessage(), e);
        }
    }

    public void quarantine() {
        try {
            if (exists()) Files.move(file, sibling(".corrupt"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataException("Could not move the damaged file: " + e.getMessage(), e);
        }
    }

    private T read(Path p) {
        if (!Files.isRegularFile(p)) throw new DataException("Data file not found: " + p.getFileName());
        try {
            return deserialize(Files.readAllBytes(p), type);
        } catch (IOException e) {
            throw new DataException("Cannot read " + p.getFileName() + ": " + e.getMessage(), e);
        }
    }

    private Path sibling(String suffix) { return file.resolveSibling(file.getFileName() + suffix); }

    static <S extends Serializable> byte[] serialize(S data) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(data);
            out.flush();
            return bos.toByteArray();
        } catch (IOException e) {
            throw new DataException("Data cannot be converted for saving: " + e.getMessage(), e);
        }
    }

    static <S extends Serializable> S deserialize(byte[] bytes, Class<S> type) {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return type.cast(in.readObject());
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new DataException("The data file is damaged or has an unexpected format.", e);
        }
    }
}
