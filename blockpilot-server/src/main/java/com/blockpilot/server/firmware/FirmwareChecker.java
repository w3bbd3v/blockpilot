package com.blockpilot.server.firmware;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.GetStatus;
import com.blockpilot.server.http.OutboundHttp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Compares the BlockClock's firmware with the newest release Coinkite lists in the firmware
 * folder's signatures.txt. It only checks: installing is done from the BlockClock's own settings page.
 */
@Service
public class FirmwareChecker {

    private final RestClient restClient;
    private final BlockClockClient blockClockClient;
    private final String baseUrl;

    @Autowired
    public FirmwareChecker(BlockClockClient blockClockClient,
                           @Value("${blockclock.firmware.base-url}") String baseUrl,
                           @Value("${blockclock.firmware.timeout}") @DurationUnit(ChronoUnit.SECONDS) Duration timeout) {
        this(OutboundHttp.restClient(timeout), blockClockClient, baseUrl);
    }

    FirmwareChecker(RestClient restClient, BlockClockClient blockClockClient, String baseUrl) {
        this.restClient = restClient;
        this.blockClockClient = blockClockClient;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    public FirmwareCheck check() {
        String installed = blockClockClient.execute(new GetStatus()).version();
        FirmwareRelease latest = FirmwareRelease.latestMini(publishedReleases())
            .orElseThrow(() -> new FirmwareCheckUnavailableException(
                "No BlockClock mini firmware is listed at " + releasesUrl()));
        boolean newer = FirmwareVersion.parse(installed)
            .map(current -> latest.version().compareTo(current) > 0)
            .orElse(false);
        return new FirmwareCheck(installed, latest.version().toString(), latest.released().toString(), newer,
            baseUrl + "ChangeLog.html");
    }

    private String publishedReleases() {
        try {
            return Optional.ofNullable(restClient.get().uri(URI.create(releasesUrl())).retrieve().body(String.class))
                .orElse("");
        } catch (RestClientException e) {
            throw new FirmwareCheckUnavailableException("Couldn't read the firmware releases at " + releasesUrl(), e);
        }
    }

    private String releasesUrl() {
        return baseUrl + "signatures.txt";
    }
}
