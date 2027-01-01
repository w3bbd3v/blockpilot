package com.blockpilot.server.datasource;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class DataSourceRepositoryTest {

    private final DataSourceRepository repository = new DataSourceRepository();

    @Test
    void findAll_returnsSourcesInTheOrderTheyWereAdded() {
        List<DataSource> added = IntStream.rangeClosed(1, 20)
            .mapToObj(number -> repository.save(source(UUID.randomUUID(), "Mock " + number)))
            .toList();

        assertThat(repository.findAll()).containsExactlyElementsOf(added);
    }

    @Test
    void save_whenTheSourceExists_replacesItInPlace() {
        DataSource first = repository.save(source(UUID.randomUUID(), "First"));
        DataSource second = repository.save(source(UUID.randomUUID(), "Second"));

        DataSource renamed = repository.save(source(first.id(), "Renamed"));

        assertThat(repository.findAll()).containsExactly(renamed, second);
    }

    @Test
    void deleteById_removesOnlyThatSource() {
        DataSource first = repository.save(source(UUID.randomUUID(), "First"));
        DataSource second = repository.save(source(UUID.randomUUID(), "Second"));

        repository.deleteById(first.id());

        assertThat(repository.findAll()).containsExactly(second);
        assertThat(repository.findById(first.id())).isEmpty();
    }

    private static DataSource source(UUID id, String name) {
        return new DataSource(id, name, "https://api.example.com/price", "c", DisplayFormat.PLAIN);
    }
}
