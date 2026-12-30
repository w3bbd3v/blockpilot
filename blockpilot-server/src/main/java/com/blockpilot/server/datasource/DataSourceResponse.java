package com.blockpilot.server.datasource;

import java.util.UUID;

public record DataSourceResponse(UUID id, String name, String url, String fieldPath,
                                 String topLabel, String bottomLabel, String description, String note,
                                 String currency, CentsStyle cents) {

    static DataSourceResponse from(DataSource source) {
        DisplayFormat format = source.format();
        return new DataSourceResponse(source.id(), source.name(), source.url(), source.fieldPath(),
            format.decoration().pairTop(), format.decoration().pairBottom(), format.decoration().description(),
            format.decoration().note(), format.currency(), format.cents());
    }
}
