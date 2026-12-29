package com.blockpilot.server.blockclock;

import java.util.List;

/** Actions run one after another, as one (Composite); it stops at the first that fails. */
public record CommandSequence(List<BlockClockAction> steps) implements BlockClockAction {

    public CommandSequence {
        steps = List.copyOf(steps);
    }

    public static CommandSequence of(BlockClockAction... steps) {
        return new CommandSequence(List.of(steps));
    }

    @Override
    public void runOn(BlockClockClient client) {
        steps.forEach(step -> step.runOn(client));
    }
}
