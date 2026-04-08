package com.lld.design.problems.learn.logger.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.nailyourinterview.lld.logger.enums.LogLevel;

@AllArgsConstructor
@Getter
public class LogMessage {
    private LogLevel level;
    private String message;
    private long timestamp;
}
