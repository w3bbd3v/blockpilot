package com.blockpilot.server.datasource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DataSourceControllerTest {

    private DataSourceService service;
    private DataSourceController controller;

    @BeforeEach
    void setUp() {
        service = mock(DataSourceService.class);
        controller = new DataSourceController(service);
    }

    @Test
    void create_delegatesToServiceAndReturnsCreatedSource() {
        var request = new CreateDataSourceRequest("ANT Share Price", "https://api.example.com", "ANT.usd", "ANT", "USD", "$", true);
        var created = new DataSource(UUID.randomUUID(), "ANT Share Price", "https://api.example.com", "ANT.usd", "ANT", "USD", "$", true);
        when(service.create(any(), any(), any(), any(), any(), any(), anyBoolean())).thenReturn(created);

        DataSource result = controller.create(request);

        assertThat(result).isEqualTo(created);
        verify(service).create("ANT Share Price", "https://api.example.com", "ANT.usd", "ANT", "USD", "$", true);
    }

    @Test
    void list_returnsAllDataSourcesFromService() {
        var sources = List.of(new DataSource(UUID.randomUUID(), "ANT", "https://api.example.com", "price"));
        when(service.findAll()).thenReturn(sources);

        assertThat(controller.list()).isEqualTo(sources);
    }

    @Test
    void display_delegatesIdToService() {
        UUID id = UUID.randomUUID();

        controller.display(id);

        verify(service).fetchAndDisplay(id);
    }
}
