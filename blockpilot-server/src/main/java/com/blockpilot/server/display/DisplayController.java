package com.blockpilot.server.display;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.BlockClockImage;
import com.blockpilot.server.blockclock.BlockClockStatus;
import com.blockpilot.server.blockclock.CellPosition;
import com.blockpilot.server.blockclock.DataTag;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.FlashLights;
import com.blockpilot.server.blockclock.FlashResult;
import com.blockpilot.server.blockclock.GetStatus;
import com.blockpilot.server.blockclock.ImagePlacement;
import com.blockpilot.server.blockclock.InvalidDataTagException;
import com.blockpilot.server.blockclock.PickNext;
import com.blockpilot.server.blockclock.PickTag;
import com.blockpilot.server.blockclock.Redraw;
import com.blockpilot.server.blockclock.SetColor;
import com.blockpilot.server.blockclock.ShowImage;
import com.blockpilot.server.blockclock.ShowText;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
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

    @GetMapping("/status")
    public BlockClockStatus status() {
        return blockClockClient.execute(new GetStatus());
    }

    @PostMapping("/color")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setColor(@RequestBody ColorRequest request) {
        blockClockClient.execute(new SetColor(request.color()));
    }

    @PostMapping("/flash")
    public FlashResponse flashLights() {
        return new FlashResponse(blockClockClient.execute(new FlashLights()) == FlashResult.FLASHED);
    }

    @PostMapping("/text")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void showText(@RequestBody TextRequest request) {
        blockClockClient.execute(new ShowText(new DisplayText(request.text())));
    }

    @PostMapping("/image")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void showImage(@RequestBody ImageRequest request) {
        ImagePlacement placement =
            new ImagePlacement(CellPosition.of(request.position()), BlockClockImage.fromApiName(request.image()));
        blockClockClient.execute(new ShowImage(placement));
    }

    /** Only tags the clock lists: an unknown one blanks the display and still uses up the minute. */
    @PostMapping("/pick")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pickTag(@RequestBody PickRequest request) {
        DataTag tag = new DataTag(request.tag());
        if (!blockClockClient.execute(new GetStatus()).tags().contains(tag.value())) {
            throw new InvalidDataTagException("The BlockClock doesn't list the data tag " + tag);
        }
        blockClockClient.execute(new PickTag(tag));
    }

    @PostMapping("/pick/next")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pickNext() {
        blockClockClient.execute(new PickNext());
    }

    @PostMapping("/pick/redraw")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void redraw() {
        blockClockClient.execute(new Redraw());
    }
}
