package com.careflow.data;

import java.io.Serializable;

/**
 * Pattern tag: Memento (Behavioral) - Memento
 */
public final class Snapshot<T extends Serializable> {
    private final byte[] bytes;
    private final Class<T> type;

    private Snapshot(byte[] bytes, Class<T> type) { this.bytes = bytes; this.type = type; }

    public static <T extends Serializable> Snapshot<T> take(T data, Class<T> type) {
        return new Snapshot<>(FileManager.serialize(data), type);
    }

    public T restore() { return FileManager.deserialize(bytes, type); }
}
