package com.blockpilot.server.datasource;

import java.util.UUID;

public record DataSourceResponse(UUID id, String name, String url, String fieldPath, DisplaySettings display) {

    static DataSourceResponse from(DataSource source) {
        return new DataSourceResponse(source.id(), source.name(), source.url(), source.fieldPath(),
            DisplaySettings.from(source.format()));
    }
}
