package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.Decoration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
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
    void create_returnsTheCreatedSourceWithItsDisplaySettings() {
        var display = new DisplaySettings("MOCK", "USD", "MOCK Share Price", "Close", "$", CentsStyle.ALWAYS);
        var request = new DataSourceRequest("MOCK Share Price", "https://api.example.com", "MOCK.usd", display);
        var created = new DataSource(UUID.randomUUID(), "MOCK Share Price", "https://api.example.com", "MOCK.usd",
            new DisplayFormat(Decoration.pair("MOCK", "USD").withDescription("MOCK Share Price").withNote("Close"), "$", CentsStyle.ALWAYS));
        when(service.create(request)).thenReturn(created);

        DataSourceResponse response = controller.create(request);

        assertThat(response).isEqualTo(new DataSourceResponse(created.id(), "MOCK Share Price", "https://api.example.com",
            "MOCK.usd", display));
    }

    @Test
    void list_returnsEverySource_aPlainOneWithEmptyDisplaySettings() {
        var source = new DataSource(UUID.randomUUID(), "MOCK", "https://api.example.com", "price", DisplayFormat.PLAIN);
        when(service.findAll()).thenReturn(List.of(source));

        assertThat(controller.list()).containsExactly(new DataSourceResponse(source.id(), "MOCK",
            "https://api.example.com", "price", new DisplaySettings(null, null, null, null, null, CentsStyle.TRIM)));
    }

    @Test
    void update_returnsTheUpdatedSource() {
        UUID id = UUID.randomUUID();
        var request = new DataSourceRequest("MOCK", "https://api.example.com", "price", null);
        when(service.update(id, request))
            .thenReturn(new DataSource(id, "MOCK", "https://api.example.com", "price", DisplayFormat.PLAIN));

        assertThat(controller.update(id, request)).isEqualTo(new DataSourceResponse(id, "MOCK",
            "https://api.example.com", "price", new DisplaySettings(null, null, null, null, null, CentsStyle.TRIM)));
    }

    @Test
    void delete_delegatesIdToService() {
        UUID id = UUID.randomUUID();

        controller.delete(id);

        verify(service).delete(id);
    }

    @Test
    void display_delegatesIdToService() {
        UUID id = UUID.randomUUID();

        controller.display(id);

        verify(service).fetchAndDisplay(id);
    }
}
