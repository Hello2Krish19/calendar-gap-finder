import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.ParserException;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Component;
import net.fortuna.ical4j.model.DateTime;
import net.fortuna.ical4j.model.Period;
import net.fortuna.ical4j.model.PeriodList;
import net.fortuna.ical4j.model.component.CalendarComponent;
import net.fortuna.ical4j.model.component.VEvent;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

//Mainly just reads the ICS URL and parses the events into CalendarEvent objects, which are easier to work with
public class IcsCalendarClient {

    private final HttpClient httpClient;

    public IcsCalendarClient() {
        this.httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    //Checks if the ICS URL is reachable and returns the raw ICS data as a string
    public String fetchRawIcs(String icsUrl) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(icsUrl))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Calendar server returned HTTP status " + response.statusCode());
        }
        return response.body();
    }

    // Fetches and parses events from the ICS URL within the specified time window, returning a list of CalendarEvent objects
    public List<CalendarEvent> fetchEvents(String icsUrl, ZonedDateTime windowStart, ZonedDateTime windowEnd, ZoneId userZone)
            throws IOException, ParserException, InterruptedException {
        String rawIcs = fetchRawIcs(icsUrl);
        return parseEvents(rawIcs, windowStart, windowEnd, userZone);
    }

    // Parses the raw ICS data and extracts events that fall within the specified time window, returning a list of CalendarEvent objects
    public List<CalendarEvent> parseEvents(String rawIcs, ZonedDateTime windowStart, ZonedDateTime windowEnd, ZoneId userZone)
            throws IOException, ParserException {
        // Google Calendar .ics feeds might include non-standard metadata that causes errors and nothing to lose from relaxed parsing
        System.setProperty("ical4j.parsing.relaxed", "true");

        CalendarBuilder builder = new CalendarBuilder();
        Calendar calendar = builder.build(new StringReader(rawIcs));

        Period searchWindow = new Period(
                new DateTime(Date.from(windowStart.toInstant())),
                new DateTime(Date.from(windowEnd.toInstant()))
        );

        List<CalendarEvent> events = new ArrayList<>();
        for (CalendarComponent component : calendar.getComponents(Component.VEVENT)) {
            if (!(component instanceof VEvent)) {
                continue;
            }
            VEvent event = (VEvent) component;
            if (event.getStartDate() == null) {
                continue;
            }
            // All-day events lack a time-of-day component; anchor them to midnight 
            boolean isAllDay = !(event.getStartDate().getDate() instanceof DateTime);

            PeriodList occurrences = event.calculateRecurrenceSet(searchWindow);
            for (Period period : occurrences) {
                ZonedDateTime start;
                ZonedDateTime end;
                if (isAllDay) {
                    LocalDate startDate = LocalDate.parse(
                            period.getStart().toString().substring(0, 8), DateTimeFormatter.BASIC_ISO_DATE);
                    LocalDate endDate = LocalDate.parse(
                            period.getEnd().toString().substring(0, 8), DateTimeFormatter.BASIC_ISO_DATE);
                    start = startDate.atStartOfDay(userZone);
                    end = endDate.atStartOfDay(userZone);
                } else {
                    start = period.getStart().toInstant().atZone(userZone);
                    end = period.getEnd().toInstant().atZone(userZone);
                }
                events.add(new CalendarEvent(start, end));
            }
        }
        return events;
    }
}
