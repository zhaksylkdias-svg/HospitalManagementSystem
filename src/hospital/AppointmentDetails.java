package hospital;

public final class AppointmentDetails {
    private final String date;
    private final String time;
    private final String room;
    private final String reason;

    AppointmentDetails(String date, String time, String room, String reason) {
        if (!Person.hasText(date) || !Person.hasText(time)
                || !Person.hasText(room) || !Person.hasText(reason)) {
            throw new IllegalArgumentException("Date, time, room and reason are required.");
        }
        this.date = date.strip();
        this.time = time.strip();
        this.room = room.strip();
        this.reason = reason.strip();
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getRoom() {
        return room;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return date + " " + time + " | Room " + room + " | " + reason;
    }
}
