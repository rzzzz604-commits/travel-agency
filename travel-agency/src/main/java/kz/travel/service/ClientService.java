package kz.travel.service;

import kz.travel.exception.TravelException;
import kz.travel.model.Client;
import kz.travel.repository.CrudRepository;

import java.util.List;

public class ClientService {
    private final CrudRepository<Client> repository;

    // DIP: сервис знает только интерфейс, а не класс с SQL
    public ClientService(CrudRepository<Client> repository) {
        this.repository = repository;
    }

    public List<Client> getAll() throws TravelException {
        return repository.findAll();
    }

    public void save(Client client) throws TravelException {
        check(client);
        if (client.getId() == 0) {
            repository.add(client);
        } else {
            repository.update(client);
        }
    }

    public void delete(int id) throws TravelException {
        repository.delete(id);
    }

    private void check(Client client) throws TravelException {
        if (client.getFullName().isBlank()) {
            throw new TravelException("Введите ФИО клиента");
        }
        if (!client.getPhone().matches("\\+7\\d{10}")) {
            throw new TravelException("Телефон должен быть в виде +77001234567");
        }
        if (!client.getEmail().matches("\\S+@\\S+\\.\\S+")) {
            throw new TravelException("Неправильный email");
        }
    }
}
