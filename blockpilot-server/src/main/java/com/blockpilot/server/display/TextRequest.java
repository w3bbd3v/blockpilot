package com.blockpilot.server.display;

/** Text for the cells, with an optional description (tiny, top left) and note (tiny, bottom right). */
public record TextRequest(String text, String description, String note) {}
