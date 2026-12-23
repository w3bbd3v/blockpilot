package com.blockpilot.server.blockclock;

public record BlockClockBusyResponse(String message, Long retryAfterSeconds) {}
