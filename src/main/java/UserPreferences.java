import java.time.Duration;
import java.time.LocalTime;
import java.time.ZoneId;

public class UserPreferences {

    private String wakeUpTime;
    private String bedtime;
    private String timezone;
    private String icsUrl;

    // Transient so Gson won't serialize a one-off session duration into preferences.json later
    private transient int desiredDurationMinutes;

    public UserPreferences(String wakeUpTime, String bedtime, String timezone, String icsUrl) {
        this.wakeUpTime = wakeUpTime;
        this.bedtime = bedtime;
        this.timezone = timezone;
        this.icsUrl = icsUrl;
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