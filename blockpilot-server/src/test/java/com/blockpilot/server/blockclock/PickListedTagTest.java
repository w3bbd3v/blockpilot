package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PickListedTagTest {

    private static final DataTag ETH = new DataTag("coinbase.ETH-USD.spot");

    private final BlockClockClient client = mock(BlockClockClient.class);

    @Test
    void readsTheStatusThenPicksAListedTag() {
        listTags("cm.markets.price", "coinbase.ETH-USD.spot");

        new PickListedTag(ETH).runOn(client);

        InOrder order = inOrder(client);
        order.verify(client).execute(new GetStatus());
        order.verify(client).execute(new PickTag(ETH));
    }

    @Test
    void refusesATagTheClockDoesNotList() {
        listTags("cm.markets.price");

        assertThatThrownBy(() -> new PickListedTag(ETH).runOn(client))
            .isInstanceOf(InvalidDataTagException.class)
            .hasMessage("The BlockClock doesn't list the data tag coinbase.ETH-USD.spot");
        verify(client, never()).execute(any(PickTag.class));
    }

    @Test
    void refusesEveryTagWhenTheClockListsNone() {
        listTags();

        assertThatThrownBy(() -> new PickListedTag(ETH).runOn(client)).isInstanceOf(InvalidDataTagException.class);
        verify(client, never()).execute(any(PickTag.class));
    }

    private void listTags(String... tags) {
        when(client.execute(new GetStatus()))
            .thenReturn(new BlockClockStatus("1.2.3", null, null, List.of(), false, false, List.of(tags), null, null));
    }
}
