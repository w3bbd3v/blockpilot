package com.blockpilot.server.display;

import com.blockpilot.server.blockclock.BlockClockClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class DisplayControllerTest {

    private BlockClockClient blockClockClient;
    private DisplayController controller;

    @BeforeEach
    void setUp() {
        blockClockClient = mock(BlockClockClient.class);
        controller = new DisplayController(blockClockClient);
    }

    @Test
    void setColor_delegatesToClientWithHexColor() {
        controller.setColor(new ColorRequest("FF0000"));

        verify(blockClockClient).setColor("FF0000");
    }

    @Test
    void showText_delegatesToClientWithText() {
        controller.showText(new TextRequest("HODL"));

        verify(blockClockClient).showText("HODL");
    }

    @Test
    void showText_rejectsBlankText() {
        assertThatThrownBy(() -> controller.showText(new TextRequest("  ")))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showText_allowsSpaces() {
        controller.showText(new TextRequest("A pear"));

        verify(blockClockClient).showText("A pear");
    }

    @Test
    void showText_rejectsCharactersTheBlockClockCannotReceive() {
        assertThatThrownBy(() -> controller.showText(new TextRequest("A/B")))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showText_rejectsMissingText() {
        assertThatThrownBy(() -> controller.showText(new TextRequest(null)))
            .isInstanceOf(ResponseStatusException.class);

        verifyNoInteractions(blockClockClient);
    }
}
