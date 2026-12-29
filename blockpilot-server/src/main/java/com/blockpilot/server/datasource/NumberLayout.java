package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockAction;

import java.math.BigDecimal;

/** Lays a number out on the BlockClock: what to send to show it in a data source's format (Strategy). */
interface NumberLayout {

    BlockClockAction layOut(BigDecimal number, DisplayFormat format);
}
