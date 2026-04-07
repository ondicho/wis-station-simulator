package techvoyage.co.ke.Weather_Station_Simulator.config;

import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;
import java.io.File;

@Configuration
public class SQLiteDataSourceConfig {

    @PostConstruct
    public void ensureDataDirectory() {
        File dir = new File(System.getProperty("user.home") + "/.wss");
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}