package kz.travel.database;

import kz.travel.exception.TravelException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Паттерн Singleton: настройки базы читаются один раз на всё приложение
public class DatabaseConnection {
    private static DatabaseConnection instance;

    private final String url;
    private final String user;
    private final String password;

    private DatabaseConnection() throws TravelException {
        Properties properties = new Properties();
        try (InputStream input = getClass().getResourceAsStream("/db.properties")) {
            if (input == null) {
                throw new TravelException("Не найден файл db.properties");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new TravelException("Не удалось прочитать db.properties", e);
        }
        url = properties.getProperty("db.url");
        user = properties.getProperty("db.user");
        password = properties.getProperty("db.password");
    }

    public static synchronized DatabaseConnection getInstance() throws TravelException {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    // Каждая операция берёт своё соединение, поэтому потоки не мешают друг другу
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
