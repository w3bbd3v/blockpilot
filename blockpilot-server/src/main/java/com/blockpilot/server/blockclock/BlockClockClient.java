package com.blockpilot.server.blockclock;

/** Sends commands to the BlockClock (Facade over its HTTP API). */
public interface BlockClockClient {

    <R> R execute(BlockClockCommand<R> command);
}
