package kz.travel.database;

import kz.travel.exception.TravelException;
import kz.travel.factory.TourFactory;
import kz.travel.model.Tour;
import kz.travel.model.TourType;
import kz.travel.repository.CrudRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcTourRepository implements CrudRepository<Tour> {
    private final DatabaseConnection database;

    public JdbcTourRepository(DatabaseConnection database) {
        this.database = database;
    }

    @Override
    public List<Tour> findAll() throws TravelException {
        String sql = "SELECT id, title, country, tour_type, start_date, days, base_price, free_places "
                + "FROM tours ORDER BY id";
        List<Tour> tours = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                // Какой именно класс тура создать, решает фабрика
                tours.add(TourFactory.create(
                        TourType.valueOf(result.getString("tour_type")),
                        result.getInt("id"),
                        result.getString("title"),
                        result.getString("country"),
                        result.getDate("start_date").toLocalDate(),
                        result.getInt("days"),
                        result.getLong("base_price"),
                        result.getInt("free_places")));
            }
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
        return tours;
    }

    @Override
    public void add(Tour tour) throws TravelException {
        String sql = "INSERT INTO tours (title, country, tour_type, start_date, days, base_price, free_places) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStatement(statement, tour);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }

    @Override
    public void update(Tour tour) throws TravelException {
        String sql = "UPDATE tours SET title = ?, country = ?, tour_type = ?, start_date = ?, "
                + "days = ?, base_price = ?, free_places = ? WHERE id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStatement(statement, tour);
            statement.setInt(8, tour.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }

    @Override
    public void delete(int id) throws TravelException {
        String sql = "DELETE FROM tours WHERE id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }

    // Первые 7 параметров одинаковые для INSERT и UPDATE
    private void fillStatement(PreparedStatement statement, Tour tour) throws SQLException {
        statement.setString(1, tour.getTitle());
        statement.setString(2, tour.getCountry());
        statement.setString(3, tour.getType().name());
        statement.setDate(4, Date.valueOf(tour.getStartDate()));
        statement.setInt(5, tour.getDays());
        statement.setLong(6, tour.getBasePrice());
        statement.setInt(7, tour.getFreePlaces());
    }
}
