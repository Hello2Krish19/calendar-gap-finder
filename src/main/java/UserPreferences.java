import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

//Reads preferences from a JSON file and provides access to them in a structured way
public class UserPreferences {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final DateTimeFormatter FLEXIBLE_TIME = DateTimeFormatter.ofPattern("H:mm");

    private String wakeUpTime;
    private String bedtime;
    private String timezone;
    private String icsUrl;

    // Transient field because doesn't need to be saved to the json
    private transient int desiredDurationMinutes;

    public UserPreferences(String wakeUpTime, String bedtime, String timezone, String icsUrl) {
        this.wakeUpTime = wakeUpTime;
        this.bedtime = bedtime;
        this.timezone = timezone;
        this.icsUrl = icsUrl;
    }

    public static Optional<UserPreferences> loadFromFile(Path filePath) {
        if (!Files.exists(filePath)) {
            return Optional.empty();
        }
        try {
            String json = Files.readString(filePath);
            return Optional.ofNullable(GSON.fromJson(json, UserPreferences.class))
                    .filter(UserPreferences::isValid);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public void saveToFile(Path filePath) throws IOException {
        Files.writeString(filePath, GSON.toJson(this));
    }

    //check if a given UserPreferences object is valid (i.e., all fields are non-null and correctly formatted)
    public boolean isValid() {
        if (wakeUpTime == null || bedtime == null || timezone == null || icsUrl == null) {
            return false;
        }
        try {
            LocalTime.parse(wakeUpTime, FLEXIBLE_TIME);
            LocalTime.parse(bedtime, FLEXIBLE_TIME);
            ZoneId.of(timezone);
            URI uri = URI.create(icsUrl);
            return uri.getScheme() != null && (uri.getScheme().equals("http") || uri.getScheme().equals("https"));
        } catch (Exception e) {
            return false;
        }
    }

    public String getWakeUpTime() { 
        return wakeUpTime; 
    }

    public String getBedtime() { 
        return bedtime; 
    }
    public String getTimezone() { 
        return timezone; 
    }
    public String getIcsUrl() { 
        return icsUrl; 
    }

    public int getDesiredDurationMinutes() { 
        return desiredDurationMinutes; 
    }
    public void setDesiredDurationMinutes(int desiredDurationMinutes) {
        this.desiredDurationMinutes = desiredDurationMinutes;
    }

    public LocalTime getWakeUpLocalTime() { 
        return LocalTime.parse(wakeUpTime); 
    }

    public LocalTime getBedtimeLocalTime() { 
        return LocalTime.parse(bedtime); 
    }

    
    public ZoneId getZoneId() { 
        return ZoneId.of(timezone); 
    }


    public Duration getDesiredDuration() { 
        return Duration.ofMinutes(desiredDurationMinutes); 
    }
}