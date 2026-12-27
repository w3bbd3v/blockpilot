package com.blockpilot.server.datasource;

import java.util.UUID;

class DataSourceNotFoundException extends RuntimeException {

    DataSourceNotFoundException(UUID id) {
        super("Data source not found: " + id);
    }
}
