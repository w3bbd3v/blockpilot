package com.blockpilot.server.datasource;

public record CreateDataSourceRequest(String name, String url, String fieldPath) {}
