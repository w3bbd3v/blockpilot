package com.blockpilot.server.blockclock;

public record ShowText(DisplayText text, Decoration decoration) implements BlockClockCommand<Void> {

    // The pair label is drawn over the first character of the text, so it gets a throwaway one.
    private static final String PAIR_PLACEHOLDER = "_";

    public ShowText {
        decoration = decoration == null ? Decoration.NONE : decoration;
        text.requireFits(decoration);
    }

    public ShowText(DisplayText text) {
        this(text, Decoration.NONE);
    }

    @Override
    public String path() {
        String shown = decoration.hasPair() ? PAIR_PLACEHOLDER + text.value() : text.value();
        return "/api/show/text/" + shown + decoration.queryString();
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.DISPLAY;
    }
}
