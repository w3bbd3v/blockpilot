package com.blockpilot.server.datasource;

import java.util.UUID;

public record DataSource(UUID id, String name, String url, String fieldPath, DisplayFormat format) {}
