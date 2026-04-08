package com.lld.design.problems.logger.handlers;

import org.nailyourinterview.lld.logger.enums.LogLevel;

public class DebugHandler extends LogHandler {
    @Override
    protected boolean canHandle(LogLevel level) {
        return level == LogLevel.DEBUG;
    }
}