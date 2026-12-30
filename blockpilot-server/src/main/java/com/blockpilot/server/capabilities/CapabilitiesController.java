package com.blockpilot.server.capabilities;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Serves the device's limits; it doesn't contact the BlockClock. */
@RestController
@RequestMapping("/api/capabilities")
public class CapabilitiesController {

    @GetMapping
    public DeviceCapabilities capabilities() {
        return DeviceCapabilities.current();
    }
}
