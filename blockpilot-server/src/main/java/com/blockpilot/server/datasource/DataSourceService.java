package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockAction;
import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.InvalidDecorationException;
import com.blockpilot.server.blockclock.InvalidDisplayTextException;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class DataSourceService {

    private static final Set<String> ALLOWED_SCHEMES = Set.of("http", "https");

    private final DataSourceRepository repository;
    private final RemoteValueReader reader;
    private final BlockClockClient blockClockClient;

    DataSourceService(DataSourceRepository repository, RemoteValueReader reader, BlockClockClient blockClockClient) {
        this.repository = repository;
        this.reader = reader;
        this.blockClockClient = blockClockClient;
    }

    public DataSource create(CreateDataSourceRequest request) {
        String name = requireNotBlank(request.name(), "Name");
        String fieldPath = requireNotBlank(request.fieldPath(), "Field path");
        URI url = parseRemoteUrl(request.url());
        DisplayFormat format = toDisplayFormat(request);
        return repository.save(new DataSource(UUID.randomUUID(), name, url.toString(), fieldPath, format));
    }

    public List<DataSource> findAll() {
        return repository.findAll();
    }

    public void fetchAndDisplay(UUID id) {
        DataSource source = repository.findById(id).orElseThrow(() -> new DataSourceNotFoundException(id));
        String value = reader.read(source);
        actionFor(source.format(), value).runOn(blockClockClient);
    }

    private static BlockClockAction actionFor(DisplayFormat format, String value) {
        try {
            return format.render(value);
        } catch (InvalidDisplayTextException e) {
            throw new UnusableRemoteValueException(
                "\"" + value + "\" can't be shown on the BlockClock. " + e.getMessage(), e);
        }
    }

    private static DisplayFormat toDisplayFormat(CreateDataSourceRequest request) {
        return new DisplayFormat(toDecoration(request), request.currency(), request.cents());
    }

    private static Decoration toDecoration(CreateDataSourceRequest request) {
        try {
            return Decoration.pair(request.topLabel(), request.bottomLabel())
                .withDescription(request.description())
                .withNote(request.note());
        } catch (InvalidDecorationException e) {
            throw new InvalidDataSourceException(e.getMessage(), e);
        }
    }

    private static String requireNotBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new InvalidDataSourceException(label + " must not be blank");
        }
        return value.trim();
    }

    private static URI parseRemoteUrl(String url) {
        String trimmed = requireNotBlank(url, "URL");
        try {
            URI uri = new URI(trimmed);
            if (uri.getScheme() == null || !ALLOWED_SCHEMES.contains(uri.getScheme().toLowerCase(Locale.ROOT))
                    || uri.getHost() == null) {
                throw new InvalidDataSourceException("URL must be an absolute http or https URL");
            }
            return uri;
        } catch (URISyntaxException e) {
            throw new InvalidDataSourceException("URL is not valid: " + url, e);
        }
    }
}
