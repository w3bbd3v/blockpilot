package com.blockpilot.server.display;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.BlockClockImage;
import com.blockpilot.server.blockclock.BlockClockStatus;
import com.blockpilot.server.blockclock.CellPosition;
import com.blockpilot.server.blockclock.DataTag;
import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.InvalidDecorationException;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.FlashLights;
import com.blockpilot.server.blockclock.FlashResult;
import com.blockpilot.server.blockclock.GetStatus;
import com.blockpilot.server.blockclock.ImagePlacement;
import com.blockpilot.server.blockclock.InvalidCellPositionException;
import com.blockpilot.server.blockclock.InvalidDataTagException;
import com.blockpilot.server.blockclock.InvalidDisplayTextException;
import com.blockpilot.server.blockclock.InvalidImageException;
import com.blockpilot.server.blockclock.PickNext;
import com.blockpilot.server.blockclock.PickTag;
import com.blockpilot.server.blockclock.Redraw;
import com.blockpilot.server.blockclock.SetColor;
import com.blockpilot.server.blockclock.ShowImage;
import com.blockpilot.server.blockclock.ShowText;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DisplayControllerTest {

    private BlockClockClient blockClockClient;
    private DisplayController controller;

    @BeforeEach
    void setUp() {
        blockClockClient = mock(BlockClockClient.class);
        controller = new DisplayController(blockClockClient);
    }

    @Test
    void setColor_delegatesToClientWithHexColor() {
        controller.setColor(new ColorRequest("FF0000"));

        verify(blockClockClient).execute(new SetColor("FF0000"));
    }

    @Test
    void showText_delegatesToClientWithText() {
        controller.showText(new TextRequest("HODL", null, null));

        verify(blockClockClient).execute(new ShowText(new DisplayText("HODL")));
    }

    @Test
    void showText_sendsTheDescriptionAsTopLeftText() {
        controller.showText(new TextRequest("HODL", "Hold on for dear life", null));

        verify(blockClockClient).execute(new ShowText(new DisplayText("HODL"), new Decoration(null, null, "Hold on for dear life")));
    }

    @Test
    void showText_sendsTheNoteAsBottomRightText() {
        controller.showText(new TextRequest("HODL", null, "Since 2013"));

        verify(blockClockClient).execute(new ShowText(new DisplayText("HODL"), new Decoration(null, null, null, "Since 2013")));
    }

    @Test
    void showText_rejectsADescriptionTheClockCannotDraw() {
        assertThatThrownBy(() -> controller.showText(new TextRequest("HODL", "Café", null)))
            .isInstanceOf(InvalidDecorationException.class);

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showText_allowsSpaces() {
        controller.showText(new TextRequest("A pear", null, null));

        verify(blockClockClient).execute(new ShowText(new DisplayText("A pear")));
    }

    @Test
    void showText_rejectsBlankText() {
        assertThatThrownBy(() -> controller.showText(new TextRequest("  ", null, null)))
            .isInstanceOf(InvalidDisplayTextException.class);

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showText_rejectsCharactersTheBlockClockCannotReceive() {
        assertThatThrownBy(() -> controller.showText(new TextRequest("A/B", null, null)))
            .isInstanceOf(InvalidDisplayTextException.class);

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showText_rejectsMissingText() {
        assertThatThrownBy(() -> controller.showText(new TextRequest(null, null, null)))
            .isInstanceOf(InvalidDisplayTextException.class);

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showText_rejectsTextLongerThanTheDisplay() {
        assertThatThrownBy(() -> controller.showText(new TextRequest("HODL HODL", null, null)))
            .isInstanceOf(InvalidDisplayTextException.class)
            .hasMessage("Text must fit the BlockClock's 7 cells");

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void flashLights_reportsThatTheLightsFlashed() {
        when(blockClockClient.execute(new FlashLights())).thenReturn(FlashResult.FLASHED);

        assertThat(controller.flashLights()).isEqualTo(new FlashResponse(true));
    }

    @Test
    void flashLights_reportsWhenFlashingIsTurnedOffOnTheBlockClock() {
        when(blockClockClient.execute(new FlashLights())).thenReturn(FlashResult.DISABLED);

        assertThat(controller.flashLights()).isEqualTo(new FlashResponse(false));
    }

    @Test
    void showImage_placesTheImageInTheCell() {
        controller.showImage(new ImageRequest(3, "bitcoin"));

        verify(blockClockClient).execute(new ShowImage(new ImagePlacement(new CellPosition(3), BlockClockImage.BITCOIN)));
    }

    @Test
    void showImage_rejectsAnImageTheBlockClockDoesNotHave() {
        assertThatThrownBy(() -> controller.showImage(new ImageRequest(3, "dogecoin")))
            .isInstanceOf(InvalidImageException.class)
            .hasMessageContaining("bitcoin, litecoin");

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showImage_rejectsAPositionOffTheDisplay() {
        assertThatThrownBy(() -> controller.showImage(new ImageRequest(7, "bitcoin")))
            .isInstanceOf(InvalidCellPositionException.class)
            .hasMessage("Position must be between 0 and 6");

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void status_returnsWhatTheBlockClockIsShowing() {
        var status = new BlockClockStatus("1.2.3", null, null, List.of("/MOCK/USD", "$", "1", "5", "7.", "0", "5"), false, false, List.of(), null, null);
        when(blockClockClient.execute(new GetStatus())).thenReturn(status);

        assertThat(controller.status()).isEqualTo(status);
    }

    @Test
    void pickTag_showsATagTheClockLists() {
        listTags("cm.markets.price", "coinbase.ETH-USD.spot");

        controller.pickTag(new PickRequest("coinbase.ETH-USD.spot"));

        verify(blockClockClient).execute(new PickTag(new DataTag("coinbase.ETH-USD.spot")));
    }

    @Test
    void pickTag_rejectsAnInvalidTagWithoutAskingTheClock() {
        assertThatThrownBy(() -> controller.pickTag(new PickRequest("next")))
            .isInstanceOf(InvalidDataTagException.class);

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void pickNext_movesToTheNextTag() {
        controller.pickNext();

        verify(blockClockClient).execute(new PickNext());
    }

    @Test
    void redraw_redrawsTheCurrentTag() {
        controller.redraw();

        verify(blockClockClient).execute(new Redraw());
    }

    private void listTags(String... tags) {
        when(blockClockClient.execute(new GetStatus()))
            .thenReturn(new BlockClockStatus("1.2.3", tags[0], null, List.of(), false, false, List.of(tags), null, null));
    }
}
