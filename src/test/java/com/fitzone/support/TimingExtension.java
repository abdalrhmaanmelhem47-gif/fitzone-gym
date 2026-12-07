package com.fitzone.support;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Custom JUnit 5 extension: measures how long each test takes and publishes it as a report entry. */
public class TimingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {

    private static final String START = "start";

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        store(context).put(START, System.nanoTime());
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        long start = store(context).remove(START, long.class);
        long micros = (System.nanoTime() - start) / 1_000;
        context.publishReportEntry("duration-us", String.valueOf(micros));
    }

    private static ExtensionContext.Store store(ExtensionContext context) {
        return context.getStore(ExtensionContext.Namespace.create(TimingExtension.class, context.getRequiredTestMethod()));
    }
}
