import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

//Helper class to represent a single time slot with start and end times
public class TimeSlot {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    private final ZonedDateTime start;
    private final ZonedDateTime end;

    public TimeSlot(ZonedDateTime start, ZonedDateTime end) {
        this.start = start;
        this.end = end;
    }

    public ZonedDateTime getStart() {
        return start;
    }

    public ZonedDateTime getEnd() {
        return end;
    }

    public Duration getDuration() {
        return Duration.between(start, end);
    }

    public String formatReadable() {
        long totalMinutes = getDuration().toMinutes();
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;

        String durationText;
        if (hours > 0 && minutes > 0) {
            durationText = hours + (hours == 1 ? " hr " : " hrs ") + minutes + " mins";
        } else if (hours > 0) {
            durationText = hours + (hours == 1 ? " hr" : " hrs");
        } else {
            durationText = minutes + " mins";
        }
        return start.format(TIME_FORMAT) + " – " + end.format(TIME_FORMAT) + " (" + durationText + ")";
    }
}