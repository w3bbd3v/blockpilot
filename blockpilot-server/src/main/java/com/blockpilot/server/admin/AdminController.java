package com.blockpilot.server.admin;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.UpdateRate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final BlockClockClient blockClockClient;

    public AdminController(BlockClockClient blockClockClient) {
        this.blockClockClient = blockClockClient;
    }

    @PostMapping("/reboot")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reboot() {
        blockClockClient.reboot();
    }

    @PostMapping("/powerdown")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void powerDown() {
        blockClockClient.powerDown();
    }

    @PostMapping("/pause")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pauseUpdates() {
        blockClockClient.pauseUpdates();
    }

    @PostMapping("/resume")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resumeUpdates() {
        blockClockClient.resumeUpdates();
    }

    @PostMapping("/update-rate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setUpdateRate(@RequestBody UpdateRateRequest request) {
        blockClockClient.setUpdateRate(new UpdateRate(request.rateMinutes()));
    }
}
