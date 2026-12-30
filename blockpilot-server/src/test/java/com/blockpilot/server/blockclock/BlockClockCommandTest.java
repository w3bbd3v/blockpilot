package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class BlockClockCommandTest {

    static Stream<Arguments> commands() {
        return Stream.of(
            arguments(new SetColor("FF0000"), "/api/lights/FF0000", RateLimit.LIGHTS),
            arguments(new FlashLights(), "/api/lights/flash", RateLimit.LIGHTS),
            arguments(new ShowText(new DisplayText("A pear")), "/api/show/text/A pear", RateLimit.DISPLAY),
            arguments(new ShowText(new DisplayText("157.05"), Decoration.pair("MOCK", "USD")),
                "/api/show/text/_157.05?pair=MOCK/USD", RateLimit.DISPLAY),
            arguments(new ShowText(new DisplayText("157.43"), Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price")),
                "/api/show/text/_157.43?pair=MOCK/SHR&tl=MOCK+Share+Price", RateLimit.DISPLAY),
            arguments(new ShowText(new DisplayText("HODL"), Decoration.NONE.withDescription("Hold on")),
                "/api/show/text/HODL?tl=Hold+on", RateLimit.DISPLAY),
            arguments(new ShowText(new DisplayText("157.43"), Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price").withNote("Close")),
                "/api/show/text/_157.43?pair=MOCK/SHR&tl=MOCK+Share+Price&br=Close", RateLimit.DISPLAY),
            arguments(new ShowImage(new ImagePlacement(new CellPosition(5), BlockClockImage.OD_WORDMARK)),
                "/api/image/5/od_wordmark", RateLimit.NONE),
            arguments(new ShowOverUnder(new OverUnderText(CellPosition.LAST, ".90", "")), "/api/ou_text/6/.90/", RateLimit.NONE),
            arguments(new PickTag(new DataTag("coinbase.ETH-USD.spot")), "/api/pick/coinbase.ETH-USD.spot", RateLimit.DISPLAY),
            arguments(new PickNext(), "/api/pick/next", RateLimit.DISPLAY),
            arguments(new Redraw(), "/api/pick/redraw", RateLimit.DISPLAY),
            arguments(new GetStatus(), "/api/status", RateLimit.NONE),
            arguments(new Reboot(), "/api/action/reboot", RateLimit.NONE),
            arguments(new PowerDown(), "/api/action/powerdown", RateLimit.NONE),
            arguments(new PauseUpdates(), "/api/action/pause", RateLimit.NONE),
            arguments(new ResumeUpdates(), "/api/action/update", RateLimit.NONE),
            arguments(new SetUpdateRate(new UpdateRate(15)), "/api/action/update?rate=15", RateLimit.NONE));
    }

    @ParameterizedTest
    @MethodSource("commands")
    void knowsItsPathAndRateLimit(BlockClockCommand<?> command, String path, RateLimit rateLimit) {
        assertThat(command.path()).isEqualTo(path);
        assertThat(command.rateLimit()).isEqualTo(rateLimit);
    }

    @Test
    void flashLights_readsWhetherTheLightsFlashed() {
        assertThat(new FlashLights().readReply("{\"status\": \"Flashed some lights\"}")).isEqualTo(FlashResult.FLASHED);
        assertThat(new FlashLights().readReply("{\"status\": \"Flashing disabled\"}")).isEqualTo(FlashResult.DISABLED);
    }

    @Test
    void commandsThatOnlySayDone_readNothing() {
        assertThat(new Reboot().readReply("{\"action\": \"reboot\"}")).isNull();
    }

    @Test
    void showText_withoutADecoration_hasNoLabel() {
        assertThat(new ShowText(new DisplayText("HODL"), null)).isEqualTo(new ShowText(new DisplayText("HODL")));
    }

    @Test
    void showText_rejectsTextThatDoesNotFitBesideTheLabel() {
        assertThatThrownBy(() -> new ShowText(new DisplayText("1234567"), Decoration.pair("MOCK", "USD")))
            .isInstanceOf(InvalidDisplayTextException.class)
            .hasMessage("Text must fit the 6 cells left beside the label");
    }

    @Test
    void setColor_rejectsValuesThatWouldChangeTheUrl() {
        assertThatThrownBy(() -> new SetColor("FF/00")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new SetColor(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void runOn_executesTheCommand() {
        BlockClockClient client = mock(BlockClockClient.class);

        new Reboot().runOn(client);

        verify(client).execute(new Reboot());
    }
}
