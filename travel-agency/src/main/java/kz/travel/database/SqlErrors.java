package kz.travel.database;

import kz.travel.exception.TravelException;

import java.sql.SQLException;

// Превращает ошибку базы в понятное сообщение
class SqlErrors {
    static TravelException convert(SQLException e) {
        String code = e.getSQLState();
        if ("23505".equals(code)) {
            return new TravelException("Такой номер телефона уже есть в базе", e);
        }
        if ("23503".equals(code)) {
            return new TravelException("Нельзя удалить: есть связанные бронирования", e);
        }
        return new TravelException("Ошибка базы данных: " + e.getMessage(), e);
    }
}
