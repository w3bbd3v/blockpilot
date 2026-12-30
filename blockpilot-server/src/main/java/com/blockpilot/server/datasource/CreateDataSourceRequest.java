package com.blockpilot.server.datasource;

public record CreateDataSourceRequest(String name, String url, String fieldPath,
                                      String topLabel, String bottomLabel, String description,
                                      String currency, CentsStyle cents) {}
