package com.blockpilot.server.blockclock;

/**
 * Picks a data tag only if the clock lists it in its status. An unknown tag would blank the display
 * to "-------" and still use up the minute, so this checks first; the status read isn't rate limited.
 */
public record PickListedTag(DataTag tag) implements BlockClockAction {

    @Override
    public void runOn(BlockClockClient client) {
        if (!client.execute(new GetStatus()).tags().contains(tag.value())) {
            throw new InvalidDataTagException("The BlockClock doesn't list the data tag " + tag);
        }
        client.execute(new PickTag(tag));
    }
}
