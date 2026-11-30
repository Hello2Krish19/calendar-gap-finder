import java.time.ZonedDateTime;

//Helper class to represent a single calendar event with start and end times
public class CalendarEvent implements Comparable<CalendarEvent> {

    private final ZonedDateTime start;
    private final ZonedDateTime end;

    public CalendarEvent(ZonedDateTime start, ZonedDateTime end) {
        this.start = start;
        this.end = end;
    }

    public ZonedDateTime getStart() {
        return start;
    }

    public ZonedDateTime getEnd() {
        return end;
    }

    @Override
    public int compareTo(CalendarEvent other) {
        int startDiff = this.start.compareTo(other.start);
        return (startDiff != 0) ? startDiff : this.end.compareTo(other.end);
    }
}