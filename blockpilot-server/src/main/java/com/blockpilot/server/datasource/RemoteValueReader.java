package com.blockpilot.server.datasource;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.SocketTimeoutException;
import java.net.URI;

/** Fetches a data source's URL and reads the value at its JSON field path. */
@Component
class RemoteValueReader {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    RemoteValueReader(RestClient remoteValueRestClient, ObjectMapper objectMapper) {
        this.restClient = remoteValueRestClient;
        this.objectMapper = objectMapper;
    }

    String read(DataSource source) {
        return extractField(fetch(source), source.fieldPath());
    }

    private String fetch(DataSource source) {
        try {
            return restClient.get()
                .uri(URI.create(source.url()))
                .retrieve()
                .body(String.class);
        } catch (RestClientException e) {
            if (e.contains(SocketTimeoutException.class)) {
                throw new RemoteSourceUnavailableException(source.name() + " took too long to respond", e);
            }
            throw new RemoteSourceUnavailableException("Failed to fetch " + source.name() + ": " + e.getMessage(), e);
        }
    }

    private String extractField(String json, String fieldPath) {
        JsonNode node;
        try {
            node = objectMapper.readTree(json == null ? "" : json);
        } catch (JacksonException e) {
            throw new RemoteSourceUnavailableException("Data source did not return valid JSON", e);
        }

        for (String part : fieldPath.split("\\.")) {
            node = node.path(part);
        }

        if (node.isMissingNode() || node.isNull()) {
            throw new UnusableRemoteValueException("Field path not found in response: " + fieldPath);
        }
        if (node.isObject() || node.isArray()) {
            throw new UnusableRemoteValueException("Field path does not point to a single value: " + fieldPath);
        }
        return node.isNumber() ? node.decimalValue().toPlainString() : node.asString();
    }
}
