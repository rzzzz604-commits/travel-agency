package kz.travel.database;

import kz.travel.exception.TravelException;
import kz.travel.model.Manager;
import kz.travel.repository.ReadRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcManagerRepository implements ReadRepository<Manager> {
    private final DatabaseConnection database;

    public JdbcManagerRepository(DatabaseConnection database) {
        this.database = database;
    }

    @Override
    public List<Manager> findAll() throws TravelException {
        String sql = "SELECT id, full_name, phone, position FROM managers ORDER BY id";
        List<Manager> managers = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                managers.add(new Manager(
                        result.getInt("id"),
                        result.getString("full_name"),
                        result.getString("phone"),
                        result.getString("position")));
            }
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
        return managers;
    }
}
