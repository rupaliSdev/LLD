package com.lld.design.problems.learn.logger.appenders;

import org.nailyourinterview.lld.logger.formatter.LogFormatter;
import org.nailyourinterview.lld.logger.model.LogMessage;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class FileAppender implements LogAppender {
    private final LogFormatter formatter;
    private final BufferedWriter writer;

    public FileAppender(LogFormatter formatter, String fileName) {
        this.formatter = formatter;

        try {
            this.writer = new BufferedWriter(new FileWriter(fileName, true));
        } catch (IOException e) {
            throw new RuntimeException("Failed to open log file", e);
        }
    }

    // t1, t2, t3,
    @Override
    public synchronized void append(LogMessage message) {
        // t4, t5

        // blocking queue -> worker threads
        try {
            writer.write(formatter.format(message));
            writer.newLine();
            writer.flush(); // flush can be batched or delayed
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // t1 t2 t3

    // blocking queue of cap = 3
    // 3 worker threads

    public synchronized void close() {
        try {
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
