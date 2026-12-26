package com.blockpilot.server.datasource;

import java.util.UUID;

public record DataSource(UUID id, String name, String url, String fieldPath,
                         String topLabel, String bottomLabel, String currency, boolean showCents) {

    public DataSource(UUID id, String name, String url, String fieldPath) {
        this(id, name, url, fieldPath, null, null, null, false);
    }
}
