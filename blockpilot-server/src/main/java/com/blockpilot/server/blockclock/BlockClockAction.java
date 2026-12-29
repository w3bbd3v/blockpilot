package com.blockpilot.server.blockclock;

/**
 * Something BlockPilot does on the BlockClock: a single {@link BlockClockCommand} or a
 * {@link CommandSequence} of them (Composite).
 */
public interface BlockClockAction {

    void runOn(BlockClockClient client);
}
