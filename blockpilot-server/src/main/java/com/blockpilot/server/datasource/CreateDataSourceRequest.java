package com.blockpilot.server.datasource;

public record CreateDataSourceRequest(String name, String url, String fieldPath,
                                      String topLabel, String bottomLabel, String currency, boolean showCents,
                                      boolean smallCents) {}
