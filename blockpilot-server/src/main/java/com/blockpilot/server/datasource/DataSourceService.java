package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockAction;
import com.blockpilot.server.blockclock.BlockClockClient;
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

    public DataSource create(DataSourceRequest request) {
        return repository.save(toDataSource(UUID.randomUUID(), request));
    }

    public DataSource update(UUID id, DataSourceRequest request) {
        requireExisting(id);
        return repository.save(toDataSource(id, request));
    }

    public void delete(UUID id) {
        requireExisting(id);
        repository.deleteById(id);
    }

    public List<DataSource> findAll() {
        return repository.findAll();
    }

    public void fetchAndDisplay(UUID id) {
        DataSource source = requireExisting(id);
        String value = reader.read(source);
        actionFor(source.format(), value).runOn(blockClockClient);
    }

    private DataSource requireExisting(UUID id) {
        return repository.findById(id).orElseThrow(() -> new DataSourceNotFoundException(id));
    }

    private static DataSource toDataSource(UUID id, DataSourceRequest request) {
        String name = requireNotBlank(request.name(), "Name");
        String fieldPath = requireNotBlank(request.fieldPath(), "Field path");
        URI url = parseRemoteUrl(request.url());
        DisplayFormat format = toDisplayFormat(request);
        return new DataSource(id, name, url.toString(), fieldPath, format);
    }

    private static BlockClockAction actionFor(DisplayFormat format, String value) {
        try {
            return format.render(value);
        } catch (InvalidDisplayTextException e) {
            throw new UnusableRemoteValueException(
                "\"" + value + "\" can't be shown on the BlockClock. " + e.getMessage(), e);
        }
    }

    private static DisplayFormat toDisplayFormat(DataSourceRequest request) {
        return request.display() == null ? DisplayFormat.PLAIN : request.display().toFormat();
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
