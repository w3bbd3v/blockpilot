package com.blockpilot.server.firmware;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.BlockClockStatus;
import com.blockpilot.server.blockclock.GetStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class FirmwareCheckerTest {

    private static final String BASE = "https://blockclockmini.com/firmware/";

    private MockRestServiceServer coinkite;
    private BlockClockClient blockClockClient;
    private FirmwareChecker checker;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        coinkite = MockRestServiceServer.bindTo(builder).build();
        blockClockClient = mock(BlockClockClient.class);
        checker = new FirmwareChecker(builder.build(), blockClockClient, BASE);
    }

    @Test
    void upToDate() {
        clockReports("1.2.3");
        coinkitePublishes(FirmwareReleaseTest.SIGNATURES);

        assertThat(checker.check()).isEqualTo(
            new FirmwareCheck("1.2.3", "1.2.3", "2024-12-11", false, BASE + "ChangeLog.html"));
        coinkite.verify();
    }

    @Test
    void newerFirmwareAvailable() {
        clockReports("1.2.2");
        coinkitePublishes(FirmwareReleaseTest.SIGNATURES);

        FirmwareCheck check = checker.check();

        assertThat(check.updateAvailable()).isTrue();
        assertThat(check.latest()).isEqualTo("1.2.3");
        assertThat(check.installed()).isEqualTo("1.2.2");
    }

    @Test
    void clockWithoutAVersion_isNotToldToUpdate() {
        clockReports(null);
        coinkitePublishes(FirmwareReleaseTest.SIGNATURES);

        FirmwareCheck check = checker.check();

        assertThat(check.installed()).isNull();
        assertThat(check.latest()).isEqualTo("1.2.3");
        assertThat(check.updateAvailable()).isFalse();
    }

    @Test
    void releasesThatCannotBeRead_areReportedAsUnavailable() {
        clockReports("1.2.3");
        coinkite.expect(requestTo(BASE + "signatures.txt")).andRespond(withServerError());

        assertThatThrownBy(() -> checker.check())
            .isInstanceOf(FirmwareCheckUnavailableException.class)
            .hasMessage("Couldn't read the firmware releases at " + BASE + "signatures.txt");
    }

    @Test
    void aListWithoutMiniFirmware_isReportedAsUnavailable() {
        clockReports("1.2.3");
        coinkitePublishes("ChangeLog.md");

        assertThatThrownBy(() -> checker.check())
            .isInstanceOf(FirmwareCheckUnavailableException.class)
            .hasMessageContaining("No BlockClock mini firmware is listed");
    }

    private void clockReports(String version) {
        when(blockClockClient.execute(new GetStatus()))
            .thenReturn(new BlockClockStatus(version, "static.api", null, List.of(), false, false, List.of(), null, null));
    }

    private void coinkitePublishes(String signatures) {
        coinkite.expect(requestTo(BASE + "signatures.txt")).andRespond(withSuccess(signatures, MediaType.TEXT_PLAIN));
    }
}
