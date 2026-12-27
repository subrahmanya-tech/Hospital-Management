package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/hospital_db";

    public static Connection getConnection() {
        String url = getEnvironmentValue("HOSPITAL_DB_URL", DEFAULT_URL);
        String user = getRequiredEnvironmentValue("HOSPITAL_DB_USER");
        String password = getRequiredEnvironmentValue("HOSPITAL_DB_PASSWORD");

        try {
            Connection connection =
                    DriverManager.getConnection(url, user, password);

            System.out.println("Database Connected Successfully!");
            return connection;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    getConnectionFailureMessage(e),
                    e
            );
        }
    }

    private static String getEnvironmentValue(String name, String defaultValue) {
        String value = System.getenv(name);

        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value.trim();
    }

    private static String getRequiredEnvironmentValue(String name) {
        String value = System.getenv(name);

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Required environment variable '" + name +
                    "' is missing or empty."
            );
        }

        return value;
    }

    private static String getConnectionFailureMessage(SQLException e) {
        String sqlState = e.getSQLState();
        int errorCode = e.getErrorCode();

        if ("28000".equals(sqlState) || errorCode == 1045) {
            return "Database authentication failed. Check the HOSPITAL_DB_USER " +
                   "and HOSPITAL_DB_PASSWORD environment variables.";
        }

        if ("42000".equals(sqlState) && errorCode == 1049) {
            return "Database 'hospital_db' was not found. Check MySQL configuration.";
        }

        if (sqlState != null && sqlState.startsWith("08")) {
            return "Could not reach MySQL at the configured HOSPITAL_DB_URL.";
        }

        return "Could not connect to MySQL. Check HOSPITAL_DB_URL, " +
               "HOSPITAL_DB_USER, and HOSPITAL_DB_PASSWORD.";
    }
}