import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

//chose to use csv over a database since its easier, and needs no setup, and opens in excel for easy viewing
public class Logger {

    private static final Path LOG_FILE = Path.of("nutrition_log.csv");
    private static final String HEADER = "timestamp,calories,protein,carbs,fat\n";
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void logSession(double calories, double protein, double carbs, double fat) throws IOException {
       if (!Files.exists(LOG_FILE)) {
            Files.writeString(LOG_FILE, HEADER);
        }

        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        String row = timestamp + "," + String.format("%.0f,%.0f,%.0f,%.0f", calories, protein, carbs, fat) + "\n";
        
        Files.writeString(LOG_FILE, row, StandardOpenOption.APPEND);
    }


}