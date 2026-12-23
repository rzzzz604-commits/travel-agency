package kz.travel.database;

import kz.travel.exception.NoPlacesException;
import kz.travel.exception.TravelException;
import kz.travel.factory.TourFactory;
import kz.travel.model.Booking;
import kz.travel.model.BookingStatus;
import kz.travel.model.Client;
import kz.travel.model.Manager;
import kz.travel.model.Tour;
import kz.travel.model.TourType;
import kz.travel.repository.BookingRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcBookingRepository implements BookingRepository {
    private final DatabaseConnection database;

    public JdbcBookingRepository(DatabaseConnection database) {
        this.database = database;
    }

    @Override
    public List<Booking> findAll() throws TravelException {
        String sql = "SELECT b.id, b.people_count, b.price_per_person, b.discount_percent, "
                + "b.status, b.booking_date, "
                + "c.id AS client_id, c.full_name AS client_name, c.phone AS client_phone, c.email, "
                + "m.id AS manager_id, m.full_name AS manager_name, m.phone AS manager_phone, m.position, "
                + "t.id AS tour_id, t.title, t.country, t.tour_type, t.start_date, t.days, "
                + "t.base_price, t.free_places "
                + "FROM bookings b "
                + "JOIN clients c ON b.client_id = c.id "
                + "JOIN managers m ON b.manager_id = m.id "
                + "JOIN tours t ON b.tour_id = t.id "
                + "ORDER BY b.id";
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                bookings.add(readBooking(result));
            }
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
        return bookings;
    }

    private Booking readBooking(ResultSet result) throws SQLException {
        Client client = new Client(
                result.getInt("client_id"), result.getString("client_name"),
                result.getString("client_phone"), result.getString("email"));
        Manager manager = new Manager(
                result.getInt("manager_id"), result.getString("manager_name"),
                result.getString("manager_phone"), result.getString("position"));
        Tour tour = TourFactory.create(
                TourType.valueOf(result.getString("tour_type")),
                result.getInt("tour_id"), result.getString("title"), result.getString("country"),
                result.getDate("start_date").toLocalDate(), result.getInt("days"),
                result.getLong("base_price"), result.getInt("free_places"));
        return new Booking(
                result.getInt("id"), client, tour, manager, result.getInt("people_count"),
                result.getLong("price_per_person"), result.getInt("discount_percent"),
                BookingStatus.valueOf(result.getString("status")),
                result.getDate("booking_date").toLocalDate());
    }

    // Транзакция: места уменьшаются и бронь создаётся вместе, либо не происходит ничего
    @Override
    public void create(Booking booking) throws TravelException {
        String placesSql = "UPDATE tours SET free_places = free_places - ? WHERE id = ? AND free_places >= ?";
        String bookingSql = "INSERT INTO bookings (client_id, tour_id, manager_id, people_count, "
                + "price_per_person, discount_percent, status, booking_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        // Если выйти из блока без commit, изменения отменяются методом rollback
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement places = connection.prepareStatement(placesSql);
                 PreparedStatement insert = connection.prepareStatement(bookingSql)) {
                places.setInt(1, booking.getPeopleCount());
                places.setInt(2, booking.getTour().getId());
                places.setInt(3, booking.getPeopleCount());
                if (places.executeUpdate() == 0) {
                    throw new NoPlacesException();
                }

                insert.setInt(1, booking.getClient().getId());
                insert.setInt(2, booking.getTour().getId());
                insert.setInt(3, booking.getManager().getId());
                insert.setInt(4, booking.getPeopleCount());
                insert.setLong(5, booking.getInvoice().getPricePerPerson());
                insert.setInt(6, booking.getInvoice().getDiscountPercent());
                insert.setString(7, booking.getStatus().name());
                insert.setDate(8, Date.valueOf(booking.getBookingDate()));
                insert.executeUpdate();
                connection.commit();
            } catch (SQLException | TravelException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }

    @Override
    public void pay(int bookingId) throws TravelException {
        String sql = "UPDATE bookings SET status = 'PAID' WHERE id = ? AND status = 'NEW'";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            if (statement.executeUpdate() == 0) {
                throw new TravelException("Оплатить можно только новую бронь");
            }
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }

    // При отмене места возвращаются в тур, тоже в одной транзакции
    @Override
    public void cancel(int bookingId) throws TravelException {
        String statusSql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ? AND status <> 'CANCELLED'";
        String placesSql = "UPDATE tours SET free_places = free_places + "
                + "(SELECT people_count FROM bookings WHERE id = ?) "
                + "WHERE id = (SELECT tour_id FROM bookings WHERE id = ?)";
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement status = connection.prepareStatement(statusSql);
                 PreparedStatement places = connection.prepareStatement(placesSql)) {
                status.setInt(1, bookingId);
                if (status.executeUpdate() == 0) {
                    throw new TravelException("Эта бронь уже отменена");
                }
                places.setInt(1, bookingId);
                places.setInt(2, bookingId);
                places.executeUpdate();
                connection.commit();
            } catch (SQLException | TravelException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }

    @Override
    public int countByClient(int clientId) throws TravelException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE client_id = ? AND status <> 'CANCELLED'";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }
}
