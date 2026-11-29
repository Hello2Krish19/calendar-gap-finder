public class Main {
    public static void main(String[] args) throws Exception {
        IcsCalendarClient client = new IcsCalendarClient();
        String rawIcs = client.fetchRawIcs(args[0]);
        System.out.println("Downloaded " + rawIcs.length() + " characters.");
        System.out.println("Starts with: " + rawIcs.substring(0, Math.min(80, rawIcs.length())));

        ZoneId zone = ZoneId.of("America/Indiana/Indianapolis");
        ZonedDateTime now = ZonedDateTime.now(zone);

        IcsCalendarClient client = new IcsCalendarClient();
        List<CalendarEvent> events = client.fetchEvents(args[0], now, now.plusDays(14), zone);
        System.out.println("Parsed " + events.size() + " event occurrences in the next 14 days.");
        for (CalendarEvent e : events) {
            System.out.println("Busy: " + e.getStart() + " -> " + e.getEnd());
        }
    }
}