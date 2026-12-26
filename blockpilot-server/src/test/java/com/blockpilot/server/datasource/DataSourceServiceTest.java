package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockBusyException;
import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.Decoration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DataSourceServiceTest {

    private static final String REMOTE_URL = "https://api.example.com/price";
    private static final UUID SOURCE_ID = UUID.randomUUID();

    private DataSourceRepository repository;
    private BlockClockClient blockClockClient;
    private MockRestServiceServer mockServer;
    private DataSourceService service;

    @BeforeEach
    void setUp() {
        repository = mock(DataSourceRepository.class);
        blockClockClient = mock(BlockClockClient.class);
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        service = new DataSourceService(repository, blockClockClient, builder, new ObjectMapper());
    }

    @Test
    void create_savesDataSourceWithGeneratedId() {
        var saved = new DataSource(UUID.randomUUID(), "MOCK", "https://api.example.com", "price");
        when(repository.save(any())).thenReturn(saved);

        DataSource result = service.create("MOCK", "https://api.example.com", "price", null, null, null, false);

        assertThat(result).isEqualTo(saved);
        verify(repository).save(any(DataSource.class));
    }

    @Test
    void create_rejectsBlankName() {
        assertStatus(() -> service.create(" ", "https://api.example.com", "price", null, null, null, false), HttpStatus.BAD_REQUEST);
    }

    @Test
    void create_rejectsBlankFieldPath() {
        assertStatus(() -> service.create("MOCK", "https://api.example.com", "", null, null, null, false), HttpStatus.BAD_REQUEST);
    }

    @Test
    void create_rejectsNonHttpUrl() {
        assertStatus(() -> service.create("MOCK", "file:///etc/passwd", "price", null, null, null, false), HttpStatus.BAD_REQUEST);
    }

    @Test
    void create_rejectsRelativeUrl() {
        assertStatus(() -> service.create("MOCK", "/price", "price", null, null, null, false), HttpStatus.BAD_REQUEST);
    }

    @Test
    void findAll_delegatesToRepository() {
        var sources = List.of(new DataSource(UUID.randomUUID(), "MOCK", "https://api.example.com", "price"));
        when(repository.findAll()).thenReturn(sources);

        assertThat(service.findAll()).isEqualTo(sources);
    }

    @Test
    void fetchAndDisplay_fetchesRemoteUrlExtractsFieldAndShowsNumber() {
        UUID id = givenDataSource("bitcoin.usd");
        respondWith("{\"bitcoin\":{\"usd\":\"45000\"}}");

        service.fetchAndDisplay(id);

        verify(blockClockClient).showText("45000", Decoration.NONE);
        mockServer.verify();
    }

    @Test
    void fetchAndDisplay_roundsNumbersToFitTheDisplay() {
        UUID id = givenDataSource("bitcoin.usd");
        respondWith("{\"bitcoin\":{\"usd\":97123.456789}}");

        service.fetchAndDisplay(id);

        verify(blockClockClient).showText("97123.46", Decoration.NONE);
    }

    @Test
    void fetchAndDisplay_withLabels_roundsToTheRemainingCells() {
        givenSource(new DataSource(SOURCE_ID, "Mock", REMOTE_URL, "c", "MOCK", "USD", null, false));
        respondWith("{\"c\": 97123.456789}");

        service.fetchAndDisplay(SOURCE_ID);

        verify(blockClockClient).showText("97123.5", new Decoration("MOCK", "USD"));
    }

    @Test
    void fetchAndDisplay_withCents_keepsTwoDecimals() {
        givenSource(new DataSource(SOURCE_ID, "Mock", REMOTE_URL, "c", "MOCK", "USD", null, true));
        respondWith("{\"c\": 157.1}");

        service.fetchAndDisplay(SOURCE_ID);

        verify(blockClockClient).showText("157.10", new Decoration("MOCK", "USD"));
    }

    @Test
    void fetchAndDisplay_withoutCents_dropsTrailingZeros() {
        givenSource(new DataSource(SOURCE_ID, "Mock", REMOTE_URL, "c", "MOCK", "USD", null, false));
        respondWith("{\"c\": 157.10}");

        service.fetchAndDisplay(SOURCE_ID);

        verify(blockClockClient).showText("157.1", new Decoration("MOCK", "USD"));
    }

    @Test
    void fetchAndDisplay_withCurrency_writesItBeforeThePrice() {
        givenSource(new DataSource(SOURCE_ID, "Mock", REMOTE_URL, "c", "MOCK", "USD", "$", true));
        respondWith("{\"c\": 157.05}");

        service.fetchAndDisplay(SOURCE_ID);

        verify(blockClockClient).showText("$157.05", new Decoration("MOCK", "USD"));
    }

    @Test
    void fetchAndDisplay_withCurrency_leavesOneFewerCellForDigits() {
        givenSource(new DataSource(SOURCE_ID, "Mock", REMOTE_URL, "c", "MOCK", "USD", "$", true));
        respondWith("{\"c\": 97123.456789}");

        service.fetchAndDisplay(SOURCE_ID);

        verify(blockClockClient).showText("$97123", new Decoration("MOCK", "USD"));
    }

    @Test
    void fetchAndDisplay_withCurrency_putsTheSignFirst() {
        givenSource(new DataSource(SOURCE_ID, "Mock", REMOTE_URL, "d", "MOCK", "CHG", "$", true));
        respondWith("{\"d\": -3.1}");

        service.fetchAndDisplay(SOURCE_ID);

        verify(blockClockClient).showText("-$3.10", new Decoration("MOCK", "CHG"));
    }

    @Test
    void create_rejectsCurrencyThatIsNotOneCharacter() {
        assertStatus(() -> service.create("Mock", "https://api.example.com", "c", "MOCK", null, "USD", false),
            HttpStatus.BAD_REQUEST);
        assertStatus(() -> service.create("Mock", "https://api.example.com", "c", "MOCK", null, "/", false),
            HttpStatus.BAD_REQUEST);
    }

    @Test
    void create_storesNormalizedLabels() {
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        DataSource result = service.create("Mock", "https://finnhub.io/api/v1/quote?symbol=MOCK", "c", "mock", "usd", " $ ", true);

        assertThat(result.topLabel()).isEqualTo("MOCK");
        assertThat(result.bottomLabel()).isEqualTo("USD");
        assertThat(result.currency()).isEqualTo("$");
        assertThat(result.showCents()).isTrue();
    }

    @Test
    void create_rejectsLabelsTheBlockClockCannotDraw() {
        assertStatus(() -> service.create("Mock", "https://api.example.com", "c", "STOCK", null, null, false),
            HttpStatus.BAD_REQUEST);
        assertStatus(() -> service.create("Mock", "https://api.example.com", "c", null, "SHR", null, false),
            HttpStatus.BAD_REQUEST);
    }

    @Test
    void fetchAndDisplay_returnsNotFoundForUnknownId() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertStatus(() -> service.fetchAndDisplay(id), HttpStatus.NOT_FOUND);
    }

    @Test
    void fetchAndDisplay_returnsUnprocessableWhenFieldIsMissing() {
        UUID id = givenDataSource("bitcoin.eur");
        respondWith("{\"bitcoin\":{\"usd\":45000}}");

        assertStatus(() -> service.fetchAndDisplay(id), HttpStatus.UNPROCESSABLE_CONTENT);
        verifyNoInteractions(blockClockClient);
    }

    @Test
    void fetchAndDisplay_returnsUnprocessableWhenFieldIsAnObject() {
        UUID id = givenDataSource("bitcoin");
        respondWith("{\"bitcoin\":{\"usd\":45000}}");

        assertStatus(() -> service.fetchAndDisplay(id), HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void fetchAndDisplay_returnsBadGatewayWhenRemoteFails() {
        UUID id = givenDataSource("bitcoin.usd");
        mockServer.expect(requestTo(REMOTE_URL)).andRespond(withServerError());

        assertStatus(() -> service.fetchAndDisplay(id), HttpStatus.BAD_GATEWAY);
        verifyNoInteractions(blockClockClient);
    }

    @Test
    void fetchAndDisplay_returnsBadGatewayWhenResponseIsNotJson() {
        UUID id = givenDataSource("bitcoin.usd");
        mockServer.expect(requestTo(REMOTE_URL))
            .andRespond(withSuccess("<html>oops</html>", MediaType.TEXT_HTML));

        assertStatus(() -> service.fetchAndDisplay(id), HttpStatus.BAD_GATEWAY);
    }

    @Test
    void fetchAndDisplay_returnsUnprocessableWhenValueCannotBeSentToTheBlockClock() {
        UUID id = givenDataSource("date");
        respondWith("{\"date\": \"2026/12/25\"}");

        assertStatus(() -> service.fetchAndDisplay(id), HttpStatus.UNPROCESSABLE_CONTENT);
        verifyNoInteractions(blockClockClient);
    }

    @Test
    void fetchAndDisplay_sendsTextValuesWithSpaces() {
        UUID id = givenDataSource("label");
        respondWith("{\"label\": \"A pear\"}");

        service.fetchAndDisplay(id);

        verify(blockClockClient).showText("A pear", Decoration.NONE);
    }

    @Test
    void fetchAndDisplay_letsBlockClockRateLimitThrough() {
        UUID id = givenDataSource("bitcoin.usd");
        respondWith("{\"bitcoin\":{\"usd\":45000}}");
        doThrow(new BlockClockBusyException(Duration.ofSeconds(54))).when(blockClockClient).showText("45000", Decoration.NONE);

        assertThatThrownBy(() -> service.fetchAndDisplay(id)).isInstanceOf(BlockClockBusyException.class);
    }

    private void givenSource(DataSource dataSource) {
        when(repository.findById(dataSource.id())).thenReturn(Optional.of(dataSource));
    }

    private UUID givenDataSource(String fieldPath) {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(new DataSource(id, "MOCK", REMOTE_URL, fieldPath)));
        return id;
    }

    private void respondWith(String json) {
        mockServer.expect(requestTo(REMOTE_URL))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }

    private static void assertStatus(Runnable action, HttpStatusCode expected) {
        assertThatThrownBy(action::run)
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
