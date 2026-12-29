package com.blockpilot.server.firmware;

import com.blockpilot.server.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class FirmwareExceptionHandlerTest {

    @Test
    void unavailable_mapsTo502WithTheReason() {
        var response = new FirmwareExceptionHandler()
            .handleUnavailable(new FirmwareCheckUnavailableException("Couldn't read the firmware releases"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody()).isEqualTo(new ErrorResponse("Couldn't read the firmware releases"));
    }
}
