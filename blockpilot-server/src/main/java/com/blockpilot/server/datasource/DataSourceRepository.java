package com.blockpilot.server.datasource;

import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Keeps data sources in the order they were added; saving one again keeps its place. */
@Repository
class DataSourceRepository {

    private final Map<UUID, DataSource> store = new LinkedHashMap<>();

    synchronized DataSource save(DataSource dataSource) {
        store.put(dataSource.id(), dataSource);
        return dataSource;
    }

    synchronized List<DataSource> findAll() {
        return List.copyOf(store.values());
    }

    synchronized Optional<DataSource> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    synchronized void deleteById(UUID id) {
        store.remove(id);
    }
}
