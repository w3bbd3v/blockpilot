package com.blockpilot.server.blockclock;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * What the BlockClock says it's showing, from {@code /api/status}.
 *
 * @param version    firmware version, e.g. "1.2.3"
 * @param showing    the clock's own data tag on screen (e.g. "cm.markets.price"), or null
 * @param label      a description of what's shown (e.g. "Market price of Bitcoin"), or null
 * @param cells      one entry per cell, left to right: a character such as "4" or "7.", a label
 *                   pair written "/TOP/BOTTOM", or an image written "=name" (e.g. "=honey")
 * @param error      the clock is showing an error
 * @param menuActive the clock's on-screen menu is open
 * @param tags        the clock's own data tags, in its programmed sequence
 * @param description the tiny text along the top left (the device's {@code tl_text}), or null
 * @param note        the tiny text at the bottom right (the device's {@code br_text}), or null
 */
public record BlockClockStatus(String version, String showing, String label, List<String> cells,
                               boolean error, boolean menuActive, List<String> tags,
                               String description, String note) {

    private static final ObjectMapper JSON = new ObjectMapper();

    public BlockClockStatus {
        cells = List.copyOf(cells);
        tags = tags == null ? List.of() : List.copyOf(tags);
    }

    static BlockClockStatus fromJson(String body) {
        JsonNode root;
        try {
            root = JSON.readTree(body);
        } catch (JacksonException e) {
            throw new BlockClockException("The BlockClock's status isn't valid JSON", e);
        }
        JsonNode rendered = root.path("rendered");
        JsonNode contents = rendered.path("contents");
        List<String> cells = new ArrayList<>();
        for (int i = 0; i < contents.size(); i++) {
            String cell = textOrNull(contents.path(i));
            cells.add(cell == null ? "" : cell);
        }
        List<String> tags = new ArrayList<>();
        for (JsonNode tag : root.path("tags")) {
            if (tag.isString()) {
                tags.add(tag.stringValue());
            }
        }
        return new BlockClockStatus(
            textOrNull(root.path("version")),
            textOrNull(root.path("showing")),
            textOrNull(rendered.path("label")),
            cells,
            rendered.path("is_error").asBoolean(false),
            root.path("menu_active").asBoolean(false),
            tags,
            textOrNull(rendered.path("tl_text")),
            textOrNull(rendered.path("br_text")));
    }

    private static String textOrNull(JsonNode node) {
        return node.isString() ? node.stringValue() : null;
    }
}
