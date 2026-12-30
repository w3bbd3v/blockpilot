package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.InvalidDecorationException;

/**
 * A data source's display settings as the API sends and receives them, grouped under "display".
 * Converts to and from {@link DisplayFormat}, the domain's view of the same settings (Adapter).
 * Every part is optional; blank parts count as absent.
 */
public record DisplaySettings(String topLabel, String bottomLabel, String description, String note,
                              String currency, CentsStyle cents) {

    static DisplaySettings from(DisplayFormat format) {
        Decoration decoration = format.decoration();
        return new DisplaySettings(decoration.pairTop(), decoration.pairBottom(), decoration.description(),
            decoration.note(), format.currency(), format.cents());
    }

    /** Throws {@link InvalidDataSourceException} when the clock can't show these settings. */
    DisplayFormat toFormat() {
        return new DisplayFormat(decoration(), currency, cents);
    }

    private Decoration decoration() {
        try {
            return Decoration.pair(topLabel, bottomLabel).withDescription(description).withNote(note);
        } catch (InvalidDecorationException e) {
            throw new InvalidDataSourceException(e.getMessage(), e);
        }
    }
}
