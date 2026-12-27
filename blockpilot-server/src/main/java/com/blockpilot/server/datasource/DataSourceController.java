package com.blockpilot.server.datasource;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/data-sources")
public class DataSourceController {

    private final DataSourceService service;

    public DataSourceController(DataSourceService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DataSourceResponse create(@RequestBody CreateDataSourceRequest request) {
        return DataSourceResponse.from(service.create(request));
    }

    @GetMapping
    public List<DataSourceResponse> list() {
        return service.findAll().stream().map(DataSourceResponse::from).toList();
    }

    @PostMapping("/{id}/display")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void display(@PathVariable UUID id) {
        service.fetchAndDisplay(id);
    }
}
