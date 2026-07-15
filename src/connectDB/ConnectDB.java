package connectDB;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnectDB {

    private static final String DEFAULT_CONFIG_PATH = "config/db.properties";
    private static final String CONFIG_PATH_PROPERTY = "cinema.db.config";

    private ConnectDB() {
    }

    public static Connection openConnection() throws SQLException {
        Properties properties = loadLocalProperties();
        String url = requiredSetting(properties, "db.url", "DB_URL");
        String user = requiredSetting(properties, "db.username", "DB_USERNAME");
        String password = requiredSetting(properties, "db.password", "DB_PASSWORD");

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "SQL Server JDBC driver was not found. Check the project dependencies.", e
            );
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadLocalProperties() {
        Properties properties = new Properties();
        Path configPath = Paths.get(
            System.getProperty(CONFIG_PATH_PROPERTY, DEFAULT_CONFIG_PATH)
        );

        if (!Files.isRegularFile(configPath)) {
            return properties;
        }

        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException(
                "Could not read database config: " + configPath.toAbsolutePath(), e
            );
        }
    }

    private static String requiredSetting(
        Properties properties,
        String propertyName,
        String environmentName
    ) {
        String environmentValue = System.getenv(environmentName);
        String value = environmentValue != null
            ? environmentValue
            : properties.getProperty(propertyName);

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(
                "Missing database setting " + propertyName
                + ". Copy config/db.properties.example to config/db.properties "
                + "or set " + environmentName + "."
            );
        }
        return value.trim();
    }

}
