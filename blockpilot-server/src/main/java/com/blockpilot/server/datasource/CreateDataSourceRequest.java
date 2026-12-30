package com.blockpilot.server.datasource;

/** A new data source; {@code display} is optional, and without it values are shown plainly. */
public record CreateDataSourceRequest(String name, String url, String fieldPath, DisplaySettings display) {}
