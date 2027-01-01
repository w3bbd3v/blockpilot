package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockBusyException;
import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.CellPosition;
import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.OverUnderText;
import com.blockpilot.server.blockclock.ShowOverUnder;
import com.blockpilot.server.blockclock.ShowText;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DataSourceServiceTest {

    private static final String REMOTE_URL = "https://api.example.com/price";

    private DataSourceRepository repository;
    private RemoteValueReader reader;
    private BlockClockClient blockClockClient;
    private DataSourceService service;

    @BeforeEach
    void setUp() {
        repository = mock(DataSourceRepository.class);
        reader = mock(RemoteValueReader.class);
        blockClockClient = mock(BlockClockClient.class);
        service = new DataSourceService(repository, reader, blockClockClient);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void create_savesANormalizedDataSourceWithAGeneratedId() {
        DataSource result = service.create(
            new DataSourceRequest(" Mock ", " https://finnhub.io/api/v1/quote?symbol=MOCK ", " c ",
                new DisplaySettings("mock", "usd", null, null, " $ ", CentsStyle.SMALL)));

        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo("Mock");
        assertThat(result.url()).isEqualTo("https://finnhub.io/api/v1/quote?symbol=MOCK");
        assertThat(result.fieldPath()).isEqualTo("c");
        assertThat(result.format()).isEqualTo(DisplayFormat.of("MOCK", "USD", "$", CentsStyle.SMALL));
        verify(repository).save(result);
    }

    @Test
    void create_keepsTheDescriptionAndNoteWithTheLabels() {
        DataSource result = service.create(request("Mock", "https://api.example.com", "c",
            new DisplaySettings("MOCK", "SHR", " MOCK Share Price ", " Close ", "$", CentsStyle.ALWAYS)));

        assertThat(result.format().decoration()).isEqualTo(Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price").withNote("Close"));
    }

    @Test
    void create_rejectsDisplaySettingsTheClockCannotShow() {
        var request = request("Mock", "https://api.example.com", "c",
            new DisplaySettings("MOCK", "SHR", null, "Close", "$", CentsStyle.SMALL));

        assertThatThrownBy(() -> service.create(request))
            .isInstanceOf(InvalidDataSourceException.class)
            .hasMessage("A note can't be shown with small cents: both use the last cell");
    }

    @Test
    void fetchAndDisplay_sendsTheDescriptionWithTheValue() {
        var format = new DisplayFormat(Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price"), "$", CentsStyle.ALWAYS);
        DataSource source = given(source(format), "157.05");

        service.fetchAndDisplay(source.id());

        verify(blockClockClient).execute(new ShowText(new DisplayText("$157.05"), Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price")));
    }

    @Test
    void create_rejectsBlankName() {
        assertInvalid(request(" ", "https://api.example.com", "price"));
    }

    @Test
    void create_rejectsBlankFieldPath() {
        assertInvalid(request("Mock", "https://api.example.com", ""));
    }

    @Test
    void create_rejectsNonHttpUrl() {
        assertInvalid(request("Mock", "file:///etc/passwd", "price"));
    }

    @Test
    void create_rejectsRelativeUrl() {
        assertInvalid(request("Mock", "/price", "price"));
    }

    @Test
    void create_withoutDisplaySettings_showsValuesPlainly() {
        DataSource result = service.create(request("Mock", "https://api.example.com", "c"));

        assertThat(result.format()).isEqualTo(DisplayFormat.PLAIN);
    }

    @Test
    void update_replacesEverythingButTheId() {
        DataSource existing = existing(source(DisplayFormat.of("MOCK", "USD", "$", CentsStyle.ALWAYS)));

        DataSource result = service.update(existing.id(), request(" Renamed ", "https://api.example.com/v2", " p "));

        assertThat(result)
            .isEqualTo(new DataSource(existing.id(), "Renamed", "https://api.example.com/v2", "p", DisplayFormat.PLAIN));
        verify(repository).save(result);
    }

    @Test
    void update_withInvalidValues_keepsTheSourceAsItWas() {
        DataSource existing = existing(source(DisplayFormat.PLAIN));

        assertThatThrownBy(() -> service.update(existing.id(), request("Mock", "/price", "c")))
            .isInstanceOf(InvalidDataSourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void update_unknownId_throwsNotFoundWithoutSaving() {
        UUID id = UUID.randomUUID();

        assertThatThrownBy(() -> service.update(id, request("Mock", REMOTE_URL, "c")))
            .isInstanceOf(DataSourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_removesTheSource() {
        DataSource existing = existing(source(DisplayFormat.PLAIN));

        service.delete(existing.id());

        verify(repository).deleteById(existing.id());
    }

    @Test
    void delete_unknownId_throwsNotFound() {
        UUID id = UUID.randomUUID();

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(DataSourceNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void findAll_delegatesToRepository() {
        var sources = List.of(source(DisplayFormat.PLAIN));
        when(repository.findAll()).thenReturn(sources);

        assertThat(service.findAll()).isEqualTo(sources);
    }

    @Test
    void fetchAndDisplay_showsTheFormattedValueWithItsLabels() {
        DataSource source = given(source(DisplayFormat.of("MOCK", "USD", "$", CentsStyle.ALWAYS)), "157.05");

        service.fetchAndDisplay(source.id());

        verify(blockClockClient).execute(new ShowText(new DisplayText("$157.05"), Decoration.pair("MOCK", "USD")));
    }

    @Test
    void fetchAndDisplay_showsTextValuesAsIs() {
        DataSource source = given(source(DisplayFormat.PLAIN), "A pear");

        service.fetchAndDisplay(source.id());

        verify(blockClockClient).execute(new ShowText(new DisplayText("A pear"), Decoration.NONE));
    }

    @Test
    void fetchAndDisplay_withSmallCents_sendsTheCentsAfterThePrice() {
        DataSource source = given(source(DisplayFormat.of("MOCK", "USD", "$", CentsStyle.SMALL)), "1557.9");

        service.fetchAndDisplay(source.id());

        var order = inOrder(blockClockClient);
        order.verify(blockClockClient).execute(new ShowText(new DisplayText("$1557"), Decoration.pair("MOCK", "USD")));
        order.verify(blockClockClient).execute(new ShowOverUnder(new OverUnderText(new CellPosition(6), ".90", "")));
    }

    @Test
    void fetchAndDisplay_withoutSmallCents_leavesTheLastCellAlone() {
        DataSource source = given(source(DisplayFormat.of("MOCK", "USD", "$", CentsStyle.ALWAYS)), "157.05");

        service.fetchAndDisplay(source.id());

        verify(blockClockClient, never()).execute(any(ShowOverUnder.class));
    }

    @Test
    void fetchAndDisplay_unknownId_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.fetchAndDisplay(id)).isInstanceOf(DataSourceNotFoundException.class);
        verifyNoInteractions(reader, blockClockClient);
    }

    @Test
    void fetchAndDisplay_valueTheClockCannotShow_throwsUnusableValue() {
        DataSource source = given(source(DisplayFormat.PLAIN), "2026/12/25");

        assertThatThrownBy(() -> service.fetchAndDisplay(source.id()))
            .isInstanceOf(UnusableRemoteValueException.class)
            .hasMessageContaining("2026/12/25");
        verifyNoInteractions(blockClockClient);
    }

    @Test
    void fetchAndDisplay_textTooLongForTheClock_throwsUnusableValue() {
        DataSource source = given(source(DisplayFormat.of("MOCK", null, null, CentsStyle.TRIM)), "Bitcoin");

        assertThatThrownBy(() -> service.fetchAndDisplay(source.id()))
            .isInstanceOf(UnusableRemoteValueException.class)
            .hasMessage("\"Bitcoin\" can't be shown on the BlockClock. Text must fit the 6 cells left beside the label");
        verifyNoInteractions(blockClockClient);
    }

    @Test
    void fetchAndDisplay_remoteFailure_doesNotTouchTheClock() {
        DataSource source = source(DisplayFormat.PLAIN);
        when(repository.findById(source.id())).thenReturn(Optional.of(source));
        when(reader.read(source)).thenThrow(new RemoteSourceUnavailableException("down", null));

        assertThatThrownBy(() -> service.fetchAndDisplay(source.id())).isInstanceOf(RemoteSourceUnavailableException.class);
        verify(blockClockClient, never()).execute(any());
    }

    @Test
    void fetchAndDisplay_letsBlockClockRateLimitThrough() {
        DataSource source = given(source(DisplayFormat.PLAIN), "45000");
        doThrow(new BlockClockBusyException(Duration.ofSeconds(54)))
            .when(blockClockClient).execute(new ShowText(new DisplayText("45000"), Decoration.NONE));

        assertThatThrownBy(() -> service.fetchAndDisplay(source.id())).isInstanceOf(BlockClockBusyException.class);
    }

    private DataSource existing(DataSource source) {
        when(repository.findById(source.id())).thenReturn(Optional.of(source));
        return source;
    }

    private DataSource given(DataSource source, String remoteValue) {
        existing(source);
        when(reader.read(source)).thenReturn(remoteValue);
        return source;
    }

    private static DataSource source(DisplayFormat format) {
        return new DataSource(UUID.randomUUID(), "Mock", REMOTE_URL, "c", format);
    }

    private static DataSourceRequest request(String name, String url, String fieldPath) {
        return request(name, url, fieldPath, null);
    }

    private static DataSourceRequest request(String name, String url, String fieldPath, DisplaySettings display) {
        return new DataSourceRequest(name, url, fieldPath, display);
    }

    private void assertInvalid(DataSourceRequest request) {
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(InvalidDataSourceException.class);
    }
}
