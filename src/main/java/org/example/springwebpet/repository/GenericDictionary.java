package org.example.springwebpet.repository;

import org.example.springwebpet.model.HasId;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

class GenericDictionary<E extends HasId<Long>> {

    private final AtomicLong idGenerator = new AtomicLong(0);
    private final ConcurrentMap<Long, E> data = new ConcurrentHashMap<>();

    public List<E> findAll() {
        return data.values()
                .stream()
                .sorted(Comparator.comparingLong(HasId::getId))
                .toList();
    }

    public Optional<E> findById(Long id) {
        if (id == null || id == 0) {
            return Optional.empty();
        }
        return Optional.ofNullable(data.get(id));
    }

    public E add(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        if (entity.getId() != null) {
            throw new IllegalArgumentException("Entity id must be null for creation");
        }
        entity.setId(idGenerator.incrementAndGet());
        data.put(entity.getId(), entity);
        return entity;
    }

    public boolean deleteById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        if (!data.containsKey(id)) {
            return false;
        }
        data.remove(id);
        return true;
    }

    public void clean() {
        data.clear();
        idGenerator.set(0);
    }
}
