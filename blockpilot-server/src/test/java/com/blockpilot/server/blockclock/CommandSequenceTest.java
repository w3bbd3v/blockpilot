package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class CommandSequenceTest {

    private static final ShowText PRICE = new ShowText(new DisplayText("$1557"), Decoration.pair("MOCK", "USD"));
    private static final ShowOverUnder CENTS = new ShowOverUnder(new OverUnderText(CellPosition.LAST, ".90", ""));

    private final BlockClockClient client = mock(BlockClockClient.class);

    @Test
    void runsEachStepInOrder() {
        CommandSequence.of(PRICE, CENTS).runOn(client);

        InOrder order = inOrder(client);
        order.verify(client).execute(PRICE);
        order.verify(client).execute(CENTS);
    }

    @Test
    void stopsAtTheFirstStepThatFails() {
        doThrow(new BlockClockBusyException(null)).when(client).execute(PRICE);

        assertThatThrownBy(() -> CommandSequence.of(PRICE, CENTS).runOn(client))
            .isInstanceOf(BlockClockBusyException.class);
        verify(client, never()).execute(CENTS);
    }

    @Test
    void sequencesCanHoldSequences() {
        CommandSequence.of(new SetColor("00FF00"), CommandSequence.of(PRICE, CENTS)).runOn(client);

        InOrder order = inOrder(client);
        order.verify(client).execute(new SetColor("00FF00"));
        order.verify(client).execute(PRICE);
        order.verify(client).execute(CENTS);
    }

    @Test
    void cannotBeChangedAfterItIsMade() {
        List<BlockClockAction> steps = new ArrayList<>(List.of(PRICE));
        CommandSequence sequence = new CommandSequence(steps);
        steps.add(CENTS);

        assertThat(sequence.steps()).containsExactly(PRICE);
        verify(client, never()).execute(any());
    }
}
