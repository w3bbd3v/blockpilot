package com.blockpilot.server.datasource;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
class DataSourceRepository {

    private final ConcurrentHashMap<UUID, DataSource> store = new ConcurrentHashMap<>();

    DataSource save(DataSource dataSource) {
        store.put(dataSource.id(), dataSource);
        return dataSource;
    }

    List<DataSource> findAll() {
        return new ArrayList<>(store.values());
    }

    Optional<DataSource> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }
}
