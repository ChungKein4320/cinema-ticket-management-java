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

public class ConnectDB {

    private static final String DEFAULT_CONFIG_PATH = "config/db.properties";
    private static final String CONFIG_PATH_PROPERTY = "cinema.db.config";

    private static Connection con = null;
    private static final ConnectDB INSTANCE = new ConnectDB();

    public static ConnectDB getInstance() {
        return INSTANCE;
    }

    public static Connection getConnection() {
        try {
            if (con == null || con.isClosed()) {
                getInstance().connect();
            }
            return con;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not inspect the database connection", e);
        }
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

    public synchronized void connect() {
        try {
            if (con != null && !con.isClosed()) {
                return;
            }

            con = openConnection();
        } catch (SQLException e) {
            throw new IllegalStateException(
                "Database connection failed. Check the local URL and credentials.", e
            );
        }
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

    public synchronized void disconnect() {
        if (con == null) {
            return;
        }

        try {
            if (!con.isClosed()) {
                con.close();
            }
            con = null;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not close the database connection", e);
        }
    }
}
