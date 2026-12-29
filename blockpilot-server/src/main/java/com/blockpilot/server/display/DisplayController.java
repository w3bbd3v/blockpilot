package com.blockpilot.server.display;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.BlockClockImage;
import com.blockpilot.server.blockclock.CellPosition;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.FlashResult;
import com.blockpilot.server.blockclock.ImagePlacement;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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

    @PostMapping("/flash")
    public FlashResponse flashLights() {
        return new FlashResponse(blockClockClient.flashLights() == FlashResult.FLASHED);
    }

    @PostMapping("/text")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void showText(@RequestBody TextRequest request) {
        blockClockClient.showText(new DisplayText(request.text()));
    }

    @PostMapping("/image")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void showImage(@RequestBody ImageRequest request) {
        blockClockClient.showImage(new ImagePlacement(CellPosition.of(request.position()), BlockClockImage.fromApiName(request.image())));
    }
}
