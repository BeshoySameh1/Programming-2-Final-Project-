package com.careflow.manager;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ActivityLog implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX = 100;

    public static class Entry implements Serializable {
        private static final long serialVersionUID = 1L;
        private final LocalDateTime time;
        private final String text;
        Entry(LocalDateTime time, String text) { this.time = time; this.text = text; }
        public LocalDateTime getTime() { return time; }
        public String getText() { return text; }
    }

    private final List<Entry> entries = new ArrayList<>();

    public void record(String text) {
        entries.add(new Entry(LocalDateTime.now(), text));
        if (entries.size() > MAX) entries.remove(0);
    }

    public List<Entry> getRecent(int count) {
        List<Entry> out = new ArrayList<>();
        for (int i = entries.size() - 1; i >= 0 && out.size() < count; i--) out.add(entries.get(i));
        return out;
    }
}
