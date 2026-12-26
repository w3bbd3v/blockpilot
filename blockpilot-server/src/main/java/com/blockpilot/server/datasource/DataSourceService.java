package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.BlockClockText;
import com.blockpilot.server.blockclock.Decoration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class DataSourceService {

    private static final Set<String> ALLOWED_SCHEMES = Set.of("http", "https");
    private static final int CENTS = 2;

    private final DataSourceRepository repository;
    private final BlockClockClient blockClockClient;
    private final RestClient remoteClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public DataSourceService(DataSourceRepository repository,
                             BlockClockClient blockClockClient,
                             ObjectMapper objectMapper) {
        this(repository, blockClockClient, RestClient.builder(), objectMapper);
    }

    DataSourceService(DataSourceRepository repository,
                      BlockClockClient blockClockClient,
                      RestClient.Builder restClientBuilder,
                      ObjectMapper objectMapper) {
        this.repository = repository;
        this.blockClockClient = blockClockClient;
        this.remoteClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public DataSource create(String name, String url, String fieldPath,
                             String topLabel, String bottomLabel, String currency, boolean showCents) {
        requireNotBlank(name, "Name");
        requireNotBlank(fieldPath, "Field path");
        URI uri = parseRemoteUrl(url);
        Decoration decoration = toDecoration(topLabel, bottomLabel);
        return repository.save(new DataSource(UUID.randomUUID(), name.trim(), uri.toString(), fieldPath.trim(),
            decoration.pairTop(), decoration.pairBottom(), parseCurrency(currency), showCents));
    }

    public List<DataSource> findAll() {
        return repository.findAll();
    }

    public void fetchAndDisplay(UUID id) {
        DataSource dataSource = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Data source not found: " + id));

        Decoration decoration = new Decoration(dataSource.topLabel(), dataSource.bottomLabel());
        String value = extractField(fetch(dataSource), dataSource.fieldPath());
        String text = formatNumber(value, dataSource, decoration.freeCells()).orElse(value);

        if (!BlockClockText.isSupported(text)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                "\"" + text + "\" can't be shown on the BlockClock. " + BlockClockText.UNSUPPORTED_MESSAGE);
        }
        blockClockClient.showText(text, decoration);
    }

    private static Optional<String> formatNumber(String value, DataSource dataSource, int cells) {
        String currency = dataSource.currency();
        int digits = currency != null ? cells - 1 : cells;
        int minDecimals = dataSource.showCents() ? CENTS : 0;
        return DisplayValueFormatter.fitNumber(value, digits, minDecimals)
            .map(number -> currency == null ? number
                : number.startsWith("-") ? "-" + currency + number.substring(1) : currency + number);
    }

    private static Decoration toDecoration(String topLabel, String bottomLabel) {
        try {
            return new Decoration(topLabel, bottomLabel);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    private static String parseCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            return null;
        }
        String trimmed = currency.trim();
        if (trimmed.length() != 1 || !BlockClockText.isSupported(trimmed)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Currency must be a single character such as $");
        }
        return trimmed;
    }

    private String fetch(DataSource dataSource) {
        try {
            return remoteClient.get()
                .uri(URI.create(dataSource.url()))
                .retrieve()
                .body(String.class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                "Failed to fetch " + dataSource.name() + ": " + e.getMessage(), e);
        }
    }

    private String extractField(String json, String fieldPath) {
        JsonNode node;
        try {
            node = objectMapper.readTree(json == null ? "" : json);
        } catch (JacksonException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Data source did not return valid JSON", e);
        }

        for (String part : fieldPath.split("\\.")) {
            node = node.path(part);
        }

        if (node.isMissingNode() || node.isNull()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                "Field path not found in response: " + fieldPath);
        }
        if (node.isObject() || node.isArray()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                "Field path does not point to a single value: " + fieldPath);
        }
        return node.isNumber() ? node.decimalValue().toPlainString() : node.asString();
    }

    private static void requireNotBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " must not be blank");
        }
    }

    private static URI parseRemoteUrl(String url) {
        requireNotBlank(url, "URL");
        try {
            URI uri = new URI(url.trim());
            if (uri.getScheme() == null || !ALLOWED_SCHEMES.contains(uri.getScheme().toLowerCase())
                    || uri.getHost() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL must be an absolute http or https URL");
            }
            return uri;
        } catch (URISyntaxException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL is not valid: " + url, e);
        }
    }
}
