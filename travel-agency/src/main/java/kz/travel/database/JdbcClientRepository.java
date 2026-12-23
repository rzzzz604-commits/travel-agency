package kz.travel.database;

import kz.travel.exception.TravelException;
import kz.travel.model.Client;
import kz.travel.repository.CrudRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcClientRepository implements CrudRepository<Client> {
    private final DatabaseConnection database;

    public JdbcClientRepository(DatabaseConnection database) {
        this.database = database;
    }

    @Override
    public List<Client> findAll() throws TravelException {
        String sql = "SELECT id, full_name, phone, email FROM clients ORDER BY id";
        List<Client> clients = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                clients.add(new Client(
                        result.getInt("id"),
                        result.getString("full_name"),
                        result.getString("phone"),
                        result.getString("email")));
            }
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
        return clients;
    }

    @Override
    public void add(Client client) throws TravelException {
        String sql = "INSERT INTO clients (full_name, phone, email) VALUES (?, ?, ?)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, client.getFullName());
            statement.setString(2, client.getPhone());
            statement.setString(3, client.getEmail());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }

    @Override
    public void update(Client client) throws TravelException {
        String sql = "UPDATE clients SET full_name = ?, phone = ?, email = ? WHERE id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, client.getFullName());
            statement.setString(2, client.getPhone());
            statement.setString(3, client.getEmail());
            statement.setInt(4, client.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }

    @Override
    public void delete(int id) throws TravelException {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw SqlErrors.convert(e);
        }
    }
}
