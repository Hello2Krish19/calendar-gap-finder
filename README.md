# Calendar Gap Finder

A Java application that connects to Google Calendar and finds the earliest available uninterrupted time slot based on user-defined scheduling preferences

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

## Demo

TBD
