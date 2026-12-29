package com.blockpilot.server.admin;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.PauseUpdates;
import com.blockpilot.server.blockclock.PowerDown;
import com.blockpilot.server.blockclock.Reboot;
import com.blockpilot.server.blockclock.ResumeUpdates;
import com.blockpilot.server.blockclock.SetUpdateRate;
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
        blockClockClient.execute(new Reboot());
    }

    @PostMapping("/powerdown")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void powerDown() {
        blockClockClient.execute(new PowerDown());
    }

    @PostMapping("/pause")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pauseUpdates() {
        blockClockClient.execute(new PauseUpdates());
    }

    @PostMapping("/resume")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resumeUpdates() {
        blockClockClient.execute(new ResumeUpdates());
    }

    @PostMapping("/update-rate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setUpdateRate(@RequestBody UpdateRateRequest request) {
        blockClockClient.execute(new SetUpdateRate(new UpdateRate(request.rateMinutes())));
    }
}
