import net.fortuna.ical4j.data.ParserException;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import java.time.LocalDate;

public class Main {

    private static final Path PREFS_PATH = Path.of("preferences.json");
    private static final int DEFAULT_SEARCH_DAYS = 14;
    private static final DateTimeFormatter DATE_HEADER_FORMAT = DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy");
    private static final DateTimeFormatter FLEXIBLE_TIME = DateTimeFormatter.ofPattern("H:mm");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Calendar Gap Finder ===");

        UserPreferences prefs = loadOrCreatePreferences(scanner);

        int mode = promptSearchMode(scanner);
        int durationMinutes = promptPositiveInt(scanner, "Enter desired uninterrupted duration in minutes: ");
        prefs.setDesiredDurationMinutes(durationMinutes);

        System.out.println("\nFetching live calendar events...");
        try {
            ZonedDateTime now = ZonedDateTime.now(prefs.getZoneId());
            ZonedDateTime windowEnd = now.plusDays(DEFAULT_SEARCH_DAYS + 1);
            //+1 day to capture events that start on the last day of the search window

            IcsCalendarClient client = new IcsCalendarClient();
            List<CalendarEvent> events = client.fetchEvents(prefs.getIcsUrl(), now, windowEnd, prefs.getZoneId());

            AvailabilityFinder finder = new AvailabilityFinder();

            if (mode == 1) {
                Optional<TimeSlot> earliest = finder.findEarliestSlot(events, prefs, now, DEFAULT_SEARCH_DAYS);

                //Earliest will simply be empty if no slow is found
                if (earliest.isPresent()) {
                    TimeSlot slot = earliest.get();
                    System.out.println("\nEarliest available slot (" + durationMinutes + "+ mins):");
                    System.out.println(slot.getStart().format(DATE_HEADER_FORMAT) + ": " + slot.formatReadable());
                } else {
                    System.out.println("\nNo uninterrupted slot of " + durationMinutes + " minutes found in the next "
                            + DEFAULT_SEARCH_DAYS + " days.");
                }
            } else {
                List<TimeSlot> allSlots = finder.findAllSlotsInRange(events, prefs, now, DEFAULT_SEARCH_DAYS);

                //Printing is complex so worth just making a seperate method
                printAllSlotsGroupedByDate(allSlots, durationMinutes);
            }
        } catch (IOException e) {
            System.err.println("\nNetwork error: Unable to reach your Google Calendar .ics URL. Check your internet connection and URL.");
        } catch (ParserException e) {
            System.err.println("\nCalendar format error: The provided URL did not return a valid .ics calendar feed.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("\nRequest was interrupted.");
        }
    }

    //Various methods to prompt the user for input. Each infinitely loops until valid input is received, then returns the value.

    private static int promptSearchMode(Scanner scanner) {
        while (true) {
            System.out.println("\nSelect search mode:");
            System.out.println("1) Find earliest available slot");
            System.out.println("2) Find all open windows (next 14 days)");
            System.out.print("Choice: ");
            String input = scanner.nextLine().trim();
            if (input.equals("1") || input.equals("2")) {
                return Integer.parseInt(input);
            }
            System.out.println("Invalid choice. Please enter 1 or 2.");
        }
    }

    private static UserPreferences loadOrCreatePreferences(Scanner scanner) {
        Optional<UserPreferences> existing = UserPreferences.loadFromFile(PREFS_PATH);
        if (existing.isPresent()) {
            UserPreferences loaded = existing.get();
            System.out.println("Loaded preferences from preferences.json ("
                    + loaded.getWakeUpTime() + " – " + loaded.getBedtime() + ", " + loaded.getTimezone() + ")");
            System.out.print("Press Enter to continue or type 'reset' to update settings: ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("reset")) {
                return loaded;
            }
        } else {
            System.out.println("No valid preferences.json found. Let's set up your profile:");
        }

        UserPreferences created = promptNewPreferences(scanner);
        try {
            created.saveToFile(PREFS_PATH);
            System.out.println("Preferences saved to preferences.json!\n");
        } catch (IOException e) {
            System.err.println("Warning: Could not save preferences.json: " + e.getMessage());
        }
        return created;
    }

    private static UserPreferences promptNewPreferences(Scanner scanner) {
        String wakeUp = promptValidTime(scanner, "Enter wake-up time (HH:mm, e.g., 08:30): ");
        String bedtime = promptValidTime(scanner, "Enter bedtime (HH:mm, e.g., 22:30): ");
        String timezone = promptValidTimezone(scanner, "Enter timezone (e.g., America/Indiana/Indianapolis): ");
        String icsUrl = promptValidUrl(scanner, "Paste your Google Calendar .ics URL: ");
        return new UserPreferences(wakeUp, bedtime, timezone, icsUrl);
    }

    private static String promptValidTime(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.matches("^([01]?\\d|2[0-3]):[0-5]\\d$")) {
                System.out.println("Invalid time format. Please use 24-hour HH:mm (for example, 08:30 or 22:30).");
                continue;
            }
            try {
                LocalTime.parse(input, FLEXIBLE_TIME);
                return input;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid time format. Please use 24-hour HH:mm (for example, 08:30 or 22:30).");
            }
        }
    }

    private static String promptValidTimezone(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                ZoneId.of(input);
                return input;
            } catch (DateTimeException e) {
                System.out.println("Invalid timezone ID. Try an IANA zone like America/Indiana/Indianapolis or America/New_York.");
            }
        }
    }

    private static String promptValidUrl(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                URI uri = URI.create(input);
                if (uri.getScheme() != null && (uri.getScheme().equals("http") || uri.getScheme().equals("https"))
                        && uri.getHost() != null) {
                    return input;
                }
            } catch (IllegalArgumentException ignored) {
            }
            System.out.println("Invalid URL. Please paste the full http:// or https:// .ics link from Google Calendar.");
        }
    }

    private static int promptPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Please enter a positive whole number of minutes (for example, 60 or 90).");
        }
    }

    private static void printAllSlotsGroupedByDate(List<TimeSlot> allSlots, int durationMinutes) {
        if (allSlots.isEmpty()) {
            System.out.println("\nNo uninterrupted slots of " + durationMinutes + " minutes found in the next 14 days.");
            return;
        }

        System.out.println("\nAll available slots (" + durationMinutes + "+ mins):");
        LocalDate currentPrintDate = null;
        for (TimeSlot slot : allSlots) {
            LocalDate slotDate = slot.getStart().toLocalDate();
            if (!slotDate.equals(currentPrintDate)) {
                currentPrintDate = slotDate;
                System.out.println("\n" + slotDate.format(DATE_HEADER_FORMAT) + ":");
            }
            System.out.println("  " + slot.formatReadable());
        }
    }
}
