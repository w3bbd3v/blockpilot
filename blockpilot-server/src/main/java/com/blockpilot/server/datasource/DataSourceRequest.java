package com.blockpilot.server.datasource;

/** A data source to create or to replace an existing one with; {@code display} is optional, and without it values are shown plainly. */
public record DataSourceRequest(String name, String url, String fieldPath, DisplaySettings display) {}
