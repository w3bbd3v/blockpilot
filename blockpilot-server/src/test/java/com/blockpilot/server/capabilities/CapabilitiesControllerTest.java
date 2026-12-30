package com.blockpilot.server.capabilities;

import com.blockpilot.server.capabilities.DeviceCapabilities.Image;
import com.blockpilot.server.capabilities.DeviceCapabilities.UpdateRateRange;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CapabilitiesControllerTest {

    private final DeviceCapabilities capabilities = new CapabilitiesController().capabilities();

    @Test
    void servesTheDisplayLimits() {
        assertThat(capabilities.cells()).isEqualTo(7);
        assertThat(capabilities.updateRate()).isEqualTo(new UpdateRateRange(5, 60));
        assertThat(capabilities.pairLabelMaxLength()).isEqualTo(4);
        assertThat(capabilities.currencyLength()).isEqualTo(1);
        assertThat(capabilities.descriptionCharsPerCell()).isEqualTo(16);
        assertThat(capabilities.noteMaxLength()).isEqualTo(16);
    }

    @Test
    void servesEveryBuiltInImageWithItsLabel_inOrder() {
        assertThat(capabilities.images()).hasSize(10);
        assertThat(capabilities.images().getFirst()).isEqualTo(new Image("bitcoin", "Bitcoin"));
        assertThat(capabilities.images()).contains(new Image("honey", "Honey badger"), new Image("dot", "Dot"));
    }
}
