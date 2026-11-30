import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;


//Actual core logic: Finds the available timeslots in the user's calendar
public class AvailabilityFinder {

    // Collects all uninterrupted free TimeSlots across a multi-day window
    public List<TimeSlot> findAllSlotsInRange(
            List<CalendarEvent> events,
            UserPreferences prefs,
            ZonedDateTime now,
            int numDays) {

        ZoneId zone = prefs.getZoneId();
        LocalTime wakeUp = prefs.getWakeUpLocalTime();
        LocalTime bedtime = prefs.getBedtimeLocalTime();
        Duration required = prefs.getDesiredDuration();

        List<CalendarEvent> sortedEvents = new ArrayList<>(events);
        Collections.sort(sortedEvents);

        LocalDate startDate = now.withZoneSameInstant(zone).toLocalDate();
        List<TimeSlot> allSlots = new ArrayList<>();

        for (int dayOffset = 0; dayOffset < numDays; dayOffset++) {
            LocalDate currentDate = startDate.plusDays(dayOffset);
            allSlots.addAll(findOpenSlotsForDay(
                    sortedEvents, currentDate, wakeUp, bedtime, zone, now, required
            ));
        }
        return allSlots;
    }


    //Loop through multiple days by just calling the single-day slot finder repeatedly
    public Optional<TimeSlot> findEarliestSlot(
            List<CalendarEvent> events,
            UserPreferences prefs,
            ZonedDateTime now,
            int maxDaysToSearch) {

        ZoneId zone = prefs.getZoneId();
        LocalTime wakeUp = prefs.getWakeUpLocalTime();
        LocalTime bedtime = prefs.getBedtimeLocalTime();
        Duration required = prefs.getDesiredDuration();

        List<CalendarEvent> sortedEvents = new ArrayList<>(events);
        Collections.sort(sortedEvents);

        LocalDate startDate = now.withZoneSameInstant(zone).toLocalDate();

        for (int dayOffset = 0; dayOffset < maxDaysToSearch; dayOffset++) {
            LocalDate currentDate = startDate.plusDays(dayOffset);
            List<TimeSlot> dailySlots = findOpenSlotsForDay(
                    sortedEvents, currentDate, wakeUp, bedtime, zone, now, required
            );
            if (!dailySlots.isEmpty()) {
                return Optional.of(dailySlots.get(0));
            }
        }
        return Optional.empty();
    }

    //Sweeps a cursor across one window to find all gaps >= required duration
    private List<TimeSlot> findOpenSlotsForDay(
            List<CalendarEvent> sortedEvents,
            LocalDate date,
            LocalTime wakeUp,
            LocalTime bedtime,
            ZoneId zone,
            ZonedDateTime now,
            Duration required) {

        ZonedDateTime windowStart = ZonedDateTime.of(date, wakeUp, zone);
        // If bedtime is after midnight (e.g., 01:00), roll windowEnd onto the next calendar date
        ZonedDateTime windowEnd = bedtime.isAfter(wakeUp)
                ? ZonedDateTime.of(date, bedtime, zone)
                : ZonedDateTime.of(date.plusDays(1), bedtime, zone);

        // Clamp today's start to now so we never recommend a slot in the past
        ZonedDateTime cursor = now.isAfter(windowStart) ? now : windowStart;
        if (!cursor.isBefore(windowEnd)) {
            return List.of();
        }

        List<TimeSlot> freeSlots = new ArrayList<>();

        //Main logic: iterate across the day, compare gaps, and add any gaps that are long enough to the freeSlots list
        for (CalendarEvent event : sortedEvents) {
            if (!event.getEnd().isAfter(cursor)) {
                continue;
            }
            if (!event.getStart().isBefore(windowEnd)) {
                break;
            }

            if (event.getStart().isAfter(cursor)) {
                Duration gap = Duration.between(cursor, event.getStart());
                if (gap.compareTo(required) >= 0) {
                    freeSlots.add(new TimeSlot(cursor, event.getStart()));
                }
            }

            // Advance cursor to the end of the event (handles overlapping and nested events)
            if (event.getEnd().isAfter(cursor)) {
                cursor = event.getEnd();
            }
        }

        if (cursor.isBefore(windowEnd)) {
            Duration trailingGap = Duration.between(cursor, windowEnd);
            if (trailingGap.compareTo(required) >= 0) {
                freeSlots.add(new TimeSlot(cursor, windowEnd));
            }
        }

        return freeSlots;
    }
}