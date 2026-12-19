package hospital.model;

import hospital.exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Shared scheduling fields needed by AppointmentManager. */
public class Doctor implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final LocalTime DEFAULT_START = LocalTime.of(9, 0);
    private static final LocalTime DEFAULT_END = LocalTime.of(17, 0);

    private final String id;
    private final String name;
    private final double fee;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final int slotMinutes;
    private boolean active = true;

    /** Default working day is 9:00 to 17:00, with 30-minute appointments. */
    public Doctor(String id, String name, double fee) {
        this(id, name, fee, DEFAULT_START, DEFAULT_END, 30);
    }

    public Doctor(String id, String name, double fee, LocalTime startTime,
                  LocalTime endTime, int slotMinutes) {
        if (id == null || id.isBlank()) throw new ValidationException("Doctor id is required.");
        if (name == null || name.isBlank()) throw new ValidationException("Doctor name is required.");
        if (fee < 0 || Double.isNaN(fee) || Double.isInfinite(fee))
            throw new ValidationException("Doctor fee cannot be negative.");
        if (startTime == null || endTime == null || !startTime.isBefore(endTime))
            throw new ValidationException("Doctor working hours are invalid.");
        if (slotMinutes <= 0) throw new ValidationException("Appointment length must be positive.");

        this.id = id;
        this.name = name.trim();
        this.fee = fee;
        this.startTime = startTime;
        this.endTime = endTime;
        this.slotMinutes = slotMinutes;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getFee() { return fee; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public int getSlotMinutes() { return slotMinutes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /** True when a full appointment slot fits inside the doctor's working hours. */
    public boolean isWorkingAt(LocalDateTime time) {
        if (!active || time == null) return false;
        LocalTime slotEnd = time.toLocalTime().plusMinutes(slotMinutes);
        return !time.toLocalTime().isBefore(startTime) && !slotEnd.isAfter(endTime);
    }
}
