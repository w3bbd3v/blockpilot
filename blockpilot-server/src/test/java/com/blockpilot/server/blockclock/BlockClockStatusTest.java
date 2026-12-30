package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BlockClockStatusTest {

    private static final String MARKET_PRICE = """
        {"tags": ["cm.markets.price", "coinbase.ETH-USD.spot"], "is_micro": false, "showing": "cm.markets.price",
         "version": "1.2.3", "rendered": {"number": 48190.0, "pair": ["BTC", "USD"], "omit_line": false,
         "tl_text": "Market price of Bitcoin", "label": "Market price of Bitcoin",
         "contents": ["/BTC/USD", "$", "4", "8", "1", "9", "0"], "string": null, "br_text": null,
         "is_error": false, "tag": "cm.markets.price"}, "menu_active": false}
        """;

    @Test
    void readsWhatTheClockIsShowing() {
        assertThat(BlockClockStatus.fromJson(MARKET_PRICE)).isEqualTo(new BlockClockStatus(
            "1.2.3", "cm.markets.price", "Market price of Bitcoin",
            List.of("/BTC/USD", "$", "4", "8", "1", "9", "0"), false, false,
            List.of("cm.markets.price", "coinbase.ETH-USD.spot"), "Market price of Bitcoin", null));
    }

    @Test
    void readsTextSentFromBlockPilot() {
        String sentText = """
            {"tags": ["cm.markets.price", "coinbase.ETH-USD.spot"], "is_micro": false, "showing": "static.api",
             "version": "1.2.3", "rendered": {"number": null, "pair": null, "omit_line": null, "tl_text": null,
             "label": null, "contents": ["H", "i", " ", "P", "h", "i", "l"], "string": null, "br_text": null,
             "is_error": false, "tag": "static.api"}, "menu_active": false}
            """;

        assertThat(BlockClockStatus.fromJson(sentText)).isEqualTo(new BlockClockStatus(
            "1.2.3", "static.api", null, List.of("H", "i", " ", "P", "h", "i", "l"), false, false,
            List.of("cm.markets.price", "coinbase.ETH-USD.spot"), null, null));
    }

    @Test
    void passesImageCellsThroughAsTheDeviceNamesThem() {
        String withImages = """
            {"showing": "static.api", "version": "1.2.3", "rendered": {"label": null,
             "contents": ["H", "=register", " ", "=yellow_1", "h", "i", "=honey"], "is_error": false}, "menu_active": false}
            """;

        assertThat(BlockClockStatus.fromJson(withImages).cells())
            .containsExactly("H", "=register", " ", "=yellow_1", "h", "i", "=honey");
    }

    @Test
    void treatsMissingAndNullFieldsAsUnknown() {
        assertThat(BlockClockStatus.fromJson("{\"showing\": null, \"rendered\": {\"contents\": [\"7.\", null]}}"))
            .isEqualTo(new BlockClockStatus(null, null, null, List.of("7.", ""), false, false, List.of(), null, null));
    }

    @Test
    void readsErrorsAndTheMenu() {
        var status = BlockClockStatus.fromJson("{\"menu_active\": true, \"rendered\": {\"is_error\": true}}");

        assertThat(status.error()).isTrue();
        assertThat(status.menuActive()).isTrue();
        assertThat(status.cells()).isEmpty();
    }

    @Test
    void readsTheClocksDataTagsInOrder() {
        var status = BlockClockStatus.fromJson("{\"tags\": [\"cm.markets.price\", \"coinbase.ETH-USD.spot\", 7]}");

        assertThat(status.tags()).containsExactly("cm.markets.price", "coinbase.ETH-USD.spot");
    }

    @Test
    void readsTheDescriptionSentWithText() {
        var status = BlockClockStatus.fromJson("""
            {"showing": "static.api", "rendered": {"tl_text": "MOCK Share Price", "label": null,
             "contents": ["/MOCK/SHR", "1", "5", "7.", "4", "3", " "], "br_text": null}}
            """);

        assertThat(status.description()).isEqualTo("MOCK Share Price");
        assertThat(status.label()).isNull();
    }

    @Test
    void readsTheNoteSentWithText() {
        var status = BlockClockStatus.fromJson("""
            {"rendered": {"number": null, "pair": null, "omit_line": false,
             "tl_text": "MOCK Share Price on a much longer line", "label": null,
             "contents": ["/MOCK/SHR", "1", "5", "7.", "4", "3", " "], "string": null, "br_text": "Close",
             "is_error": false, "tag": "static.api"}, "status": "Worked"}
            """);

        assertThat(status.note()).isEqualTo("Close");
        assertThat(status.description()).isEqualTo("MOCK Share Price on a much longer line");
    }

    @Test
    void rejectsAReplyThatIsNotJson() {
        assertThatThrownBy(() -> BlockClockStatus.fromJson("<html>"))
            .isInstanceOf(BlockClockException.class)
            .hasMessage("The BlockClock's status isn't valid JSON");
    }
}
