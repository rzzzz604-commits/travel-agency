package kz.travel.repository;

import kz.travel.exception.TravelException;

import java.util.List;

// Только чтение. Этого хватает, например, для менеджеров
public interface ReadRepository<T> {
    List<T> findAll() throws TravelException;
}
