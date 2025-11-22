package org.example;

import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.impl.StdSchedulerFactory;

import java.util.Properties;

/**
 * Utility functions for creating and shutting down schedulers used in the demos.
 */
public final class SchedulerUtils {

    private SchedulerUtils() {
    }

    /**
     * Creates a scheduler with a custom thread pool size.
     */
    public static Scheduler createScheduler(int threadCount) throws SchedulerException {
        if (threadCount <= 0) {
            throw new IllegalArgumentException("threadCount must be positive");
        }
        Properties props = new Properties();
        props.setProperty("org.quartz.threadPool.threadCount", String.valueOf(threadCount));
        return new StdSchedulerFactory(props).getScheduler();
    }

    /**
     * Shutdown helper protected with exception handling so demos can exit cleanly.
     */
    public static void shutdownQuietly(Scheduler scheduler) {
        if (scheduler == null) {
            return;
        }
        try {
            if (!scheduler.isShutdown()) {
                scheduler.shutdown(true);
            }
        } catch (SchedulerException e) {
            System.err.println("Failed to shutdown scheduler: " + e.getMessage());
        }
    }
}


