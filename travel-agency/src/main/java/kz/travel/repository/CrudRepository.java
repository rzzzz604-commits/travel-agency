package kz.travel.repository;

import kz.travel.exception.TravelException;

// Чтение + добавление, изменение, удаление
public interface CrudRepository<T> extends ReadRepository<T> {
    void add(T item) throws TravelException;

    void update(T item) throws TravelException;

    void delete(int id) throws TravelException;
}
