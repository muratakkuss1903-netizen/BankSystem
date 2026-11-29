package com.banka.sistem.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T,ID> {
T save(T entity);
Optional<T> findById(ID id);
List<T> findAll();
boolean existsById(ID id);
boolean deleteById(ID id);
}
