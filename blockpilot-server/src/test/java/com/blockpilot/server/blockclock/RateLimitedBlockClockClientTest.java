package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RateLimitedBlockClockClientTest {

    private static final ShowText HODL = new ShowText(new DisplayText("HODL"));
    private static final ShowText PEAR = new ShowText(new DisplayText("A pear"));

    private final BlockClockClient device = mock(BlockClockClient.class);
    private final MovableClock clock = new MovableClock();
    private final RateLimitedBlockClockClient client = new RateLimitedBlockClockClient(device, clock);

    @Test
    void passesCommandsToTheDeviceAndReturnsItsReply() {
        when(device.execute(new FlashLights())).thenReturn(FlashResult.DISABLED);

        assertThat(client.execute(new FlashLights())).isEqualTo(FlashResult.DISABLED);
    }

    @Test
    void afterTheDeviceSaysItIsBusy_refusesTheSameLimitWithoutSending() {
        deviceIsBusyFor(HODL, 54);
        clock.advance(Duration.ofMillis(10_500));

        assertThatThrownBy(() -> client.execute(PEAR))
            .isInstanceOfSatisfying(BlockClockBusyException.class,
                e -> assertThat(e.retryAfter()).contains(Duration.ofSeconds(44)));
        verify(device, never()).execute(PEAR);
    }

    @Test
    void sendsAgainOnceTheWaitIsOver() {
        deviceIsBusyFor(HODL, 54);
        clock.advance(Duration.ofSeconds(54));

        client.execute(PEAR);

        verify(device).execute(PEAR);
    }

    @Test
    void keepsLightsImagesAndActionsUsableWhileTheDisplayIsBusy() {
        deviceIsBusyFor(HODL, 54);

        client.execute(new SetColor("00FF00"));
        client.execute(new ShowOverUnder(new OverUnderText(CellPosition.LAST, ".90", "")));
        client.execute(new ShowImage(new ImagePlacement(CellPosition.LAST, BlockClockImage.BITCOIN)));
        client.execute(new Reboot());

        verify(device).execute(new SetColor("00FF00"));
        verify(device).execute(new ShowImage(new ImagePlacement(CellPosition.LAST, BlockClockImage.BITCOIN)));
        verify(device).execute(new Reboot());
    }

    @Test
    void doesNotRememberABusyReplyWithoutAWait() {
        doThrow(new BlockClockBusyException(null)).when(device).execute(HODL);
        assertThatThrownBy(() -> client.execute(HODL)).isInstanceOf(BlockClockBusyException.class);

        client.execute(PEAR);

        verify(device).execute(PEAR);
    }

    @Test
    void doesNotRememberOtherFailures() {
        doThrow(new BlockClockException("BlockClock responded 500")).when(device).execute(HODL);
        assertThatThrownBy(() -> client.execute(HODL)).isInstanceOf(BlockClockException.class);

        client.execute(PEAR);

        verify(device).execute(PEAR);
    }

    @Test
    void aLaterWaitFromTheDeviceReplacesTheEarlierOne() {
        deviceIsBusyFor(HODL, 5);
        clock.advance(Duration.ofSeconds(5));
        doThrow(new BlockClockBusyException(Duration.ofSeconds(30))).when(device).execute(PEAR);
        assertThatThrownBy(() -> client.execute(PEAR)).isInstanceOf(BlockClockBusyException.class);

        assertThatThrownBy(() -> client.execute(PEAR))
            .isInstanceOfSatisfying(BlockClockBusyException.class,
                e -> assertThat(e.retryAfter()).contains(Duration.ofSeconds(30)));
        verify(device, times(1)).execute(PEAR);
    }

    private void deviceIsBusyFor(ShowText command, int seconds) {
        doThrow(new BlockClockBusyException(Duration.ofSeconds(seconds))).when(device).execute(command);
        assertThatThrownBy(() -> client.execute(command)).isInstanceOf(BlockClockBusyException.class);
    }

    private static final class MovableClock extends Clock {
        private Instant now = Instant.parse("2026-12-29T14:00:00Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
