package application;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String CONFIG_FILE = "db.properties";

    public static Connection getConnection() throws SQLException {
        Properties config = new Properties();

        try (InputStream input = Files.newInputStream(Path.of(CONFIG_FILE))) {
            config.load(input);
        } catch (IOException e) {
            throw new SQLException("Cannot read db.properties in the project folder.", "08001", e);
        }

        String url = config.getProperty("db.url");
        String user = config.getProperty("db.user");
        String password = config.getProperty("db.password");

        if (url == null || user == null || password == null) {
            throw new SQLException("db.properties is missing db.url, db.user or db.password.", "08001");
        }

        return DriverManager.getConnection(url, user, password);
    }
}