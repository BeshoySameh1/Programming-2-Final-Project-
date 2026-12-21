package com.careflow.data;

import com.careflow.exception.DataException;

public final class HospitalDataLoader {
    private HospitalDataLoader() { }

    public static final class Result {
        private final HospitalData data;
        private final String warning;
        Result(HospitalData data, String warning) { this.data = data; this.warning = warning; }
        public HospitalData getData() { return data; }
        public String getWarning() { return warning; }
        public boolean hasWarning() { return warning != null; }
    }

    public static Result loadOrCreate(FileManager<HospitalData> store) {
        if (!store.exists()) {
            HospitalData fresh = SampleData.create();
            tryInitialSave(store, fresh);
            return new Result(fresh, null);
        }
        try {
            return new Result(store.load(), null);
        } catch (DataException mainFailure) {
            store.quarantine();
            if (store.backupExists()) {
                try {
                    HospitalData backup = store.loadBackup();
                    store.save(backup);
                    return new Result(backup, "The data file was damaged. The last backup was restored; "
                            + "the latest changes may be missing.");
                } catch (DataException ignored) {  }
            }
            HospitalData fresh = SampleData.create();
            tryInitialSave(store, fresh);
            return new Result(fresh, "The data file was damaged and no backup could be read. "
                    + "The program started with new sample data. The damaged file was kept as *.corrupt.");
        }
    }

    private static void tryInitialSave(FileManager<HospitalData> store, HospitalData data) {
        try { store.save(data); } catch (DataException ignored) {  }
    }
}
