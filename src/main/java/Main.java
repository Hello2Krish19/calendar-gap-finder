import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final int DEFAULT_SEARCH_DAYS = 14;
    private static final DateTimeFormatter DATE_HEADER_FORMAT = DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Calendar Gap Finder ===");

        UserPreferences prefs = promptNewPreferences(scanner);

        System.out.print("Enter desired uninterrupted duration in minutes: ");
        int durationMinutes = Integer.parseInt(scanner.nextLine().trim());
        prefs.setDesiredDurationMinutes(durationMinutes);

        System.out.println("\nFetching live calendar events...");
        try {
            ZonedDateTime now = ZonedDateTime.now(prefs.getZoneId());
            ZonedDateTime windowEnd = now.plusDays(DEFAULT_SEARCH_DAYS + 1);

            IcsCalendarClient client = new IcsCalendarClient();
            List<CalendarEvent> events = client.fetchEvents(prefs.getIcsUrl(), now, windowEnd, prefs.getZoneId());

            AvailabilityFinder finder = new AvailabilityFinder();
            Optional<TimeSlot> earliest = finder.findEarliestSlot(events, prefs, now, DEFAULT_SEARCH_DAYS);

            if (earliest.isPresent()) {
                TimeSlot slot = earliest.get();
                System.out.println("\nEarliest available slot (" + durationMinutes + "+ mins):");
                System.out.println(slot.getStart().format(DATE_HEADER_FORMAT) + ": " + slot.formatReadable());
            } else {
                System.out.println("\nNo uninterrupted slot of " + durationMinutes + " minutes found in the next "
                        + DEFAULT_SEARCH_DAYS + " days.");
            }
        } catch (Exception e) {
            System.err.println("Error retrieving calendar availability: " + e.getMessage());
        }
    }

    private static UserPreferences promptNewPreferences(Scanner scanner) {
        System.out.print("Enter wake-up time (HH:mm, e.g., 08:30): ");
        String wakeUp = scanner.nextLine().trim();

        System.out.print("Enter bedtime (HH:mm, e.g., 22:30): ");
        String bedtime = scanner.nextLine().trim();

        System.out.print("Enter timezone (e.g., America/Indiana/Indianapolis): ");
        String timezone = scanner.nextLine().trim();

        System.out.print("Paste your Google Calendar .ics URL: ");
        String icsUrl = scanner.nextLine().trim();

        return new UserPreferences(wakeUp, bedtime, timezone, icsUrl);
    }
}