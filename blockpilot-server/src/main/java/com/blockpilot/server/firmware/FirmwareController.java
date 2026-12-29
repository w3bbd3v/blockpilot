package com.blockpilot.server.firmware;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class FirmwareController {

    private final FirmwareChecker checker;

    public FirmwareController(FirmwareChecker checker) {
        this.checker = checker;
    }

    @GetMapping("/firmware")
    public FirmwareCheck check() {
        return checker.check();
    }
}
