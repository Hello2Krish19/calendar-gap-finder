# Calendar Gap Finder

A Java application that connects to Google Calendar and finds the earliest available uninterrupted time slot based on user-defined scheduling preferences

## The Problem

Finding an open, uninterrupted block of time in a packed schedule usually requires manually scanning across classes, meetings, and recurring events while accounting for wake-up and bedtime boundaries. Calendar Gap Finder automates that search directly from the terminal so you can immediately see when you have enough contiguous free time for deep work, studying, or errands.

## How It Works

On first launch, `Main.java` prompts you for your wake-up time, bedtime, timezone, and read-only Google Calendar `.ics` feed URL, saving those settings locally to `preferences.json` via Gson so you do not have to re-enter them on future runs. Each time you search for availability, `IcsCalendarClient` fetches your live `.ics` feed over HTTPS, parses events (including recurring weekly events) with `ical4j`, and passes them to `AvailabilityFinder.java`. Depending on your chosen mode, `AvailabilityFinder` calculates either the earliest available slot or every open time window across the next 14 days that fits your requested duration.

![System Flowchart](flowchart.png)

## Tech Stack

- **Language:** Java 21
- **Libraries:**
  - `ical4j` for parsing `.ics` feeds and expanding recurring events
  - `Gson` for saving and loading local user preferences
  - `java.net.http.HttpClient` for fetching live calendar data over HTTPS
  - `java.time` for timezone-aware date, time, and duration calculations
- **External Tools:** Maven, Git, VS Code
- **Local Storage:** `preferences.json`

## Setup and Usage

### Prerequisites
- Java 21 or newer
- Apache Maven 3.8+

### 1. Get Your Read-Only Google Calendar `.ics` Link
1. Open Google Calendar on a web browser.
2. Go to **Settings** by clicking the gear icon in the top-right corner and selecting **Settings**.
3. Select your calendar on the left sidebar under **Settings for my calendars**.
4. Scroll to **Integrate calendar** on the calendar's settings page.
5. Copy the iCal link:
   - **Secret address in iCal format:** Gives read-only access to a private calendar without making it public. Keep this link private.
        - For the purposes of this project, I recommend you copy this link.
   - **Public address in iCal format:** Works only if you make the calendar public under **Access permissions for events**.

### 2. Clone and Run
```bash
git clone [https://github.com/Hello2Krish19/calendar-gap-finder.git](https://github.com/Hello2Krish19/calendar-gap-finder.git)
cd calendar-gap-finder
mvn clean compile exec:java -Dexec.mainClass="Main"
```
Follow the instructions in terminal.

## Roadmap

- [x] Set up Maven project structure, dependencies (`ical4j`, `Gson`), and `.gitignore`
- [x] Fetch live Google Calendar `.ics` feed via `HttpClient` and parse events
- [x] Create `CalendarEvent` and `TimeSlot` domain classes using `java.time`
- [x] Implement user scheduling preferences (wake-up time, bedtime, timezone, duration)
- [x] Build the earliest-availability algorithm in `AvailabilityFinder`
- [x] Verify algorithm against overlapping events, consecutive events, all-day events, and full schedules
- [x] Build interactive CLI prompts and formatted terminal output
- [x] Persist and load user settings and `.ics` URL via `preferences.json`
- [x] Add input validation, network error handling, and past-time boundary checks
- [x] **Schedule Feature:** Display all open time windows across a 14-day range

## Demo

TBD
