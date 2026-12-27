package com.blockpilot.server.datasource;

import com.blockpilot.server.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DataSourceExceptionHandlerTest {

    private final DataSourceExceptionHandler handler = new DataSourceExceptionHandler();

    @Test
    void notFound_mapsTo404() {
        UUID id = UUID.randomUUID();

        assertResponse(handler.handleNotFound(new DataSourceNotFoundException(id)),
            HttpStatus.NOT_FOUND, "Data source not found: " + id);
    }

    @Test
    void invalidDataSource_mapsTo400() {
        assertResponse(handler.handleInvalid(new InvalidDataSourceException("Name must not be blank")),
            HttpStatus.BAD_REQUEST, "Name must not be blank");
    }

    @Test
    void unusableValue_mapsTo422() {
        assertResponse(handler.handleUnusableValue(new UnusableRemoteValueException("Field path not found in response: c")),
            HttpStatus.UNPROCESSABLE_CONTENT, "Field path not found in response: c");
    }

    @Test
    void remoteUnavailable_mapsTo502() {
        assertResponse(handler.handleRemoteUnavailable(new RemoteSourceUnavailableException("Failed to fetch Mock: down", null)),
            HttpStatus.BAD_GATEWAY, "Failed to fetch Mock: down");
    }

    private static void assertResponse(ResponseEntity<ErrorResponse> response, HttpStatus status, String message) {
        assertThat(response.getStatusCode()).isEqualTo(status);
        assertThat(response.getBody()).isEqualTo(new ErrorResponse(message));
    }
}
