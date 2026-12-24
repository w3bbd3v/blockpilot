package com.blockpilot.server.display;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.BlockClockText;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/display")
public class DisplayController {

    private final BlockClockClient blockClockClient;

    public DisplayController(BlockClockClient blockClockClient) {
        this.blockClockClient = blockClockClient;
    }

    @PostMapping("/color")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setColor(@RequestBody ColorRequest request) {
        blockClockClient.setColor(request.color());
    }

    @PostMapping("/text")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void showText(@RequestBody TextRequest request) {
        if (request.text() == null || request.text().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Text must not be blank");
        }
        if (!BlockClockText.isSupported(request.text())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, BlockClockText.UNSUPPORTED_MESSAGE);
        }
        blockClockClient.showText(request.text());
    }
}
