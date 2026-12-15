package com.company.andy.common.utils;

import lombok.extern.slf4j.Slf4j;

// Mainly used by places where multiple operations should be executed independently

@Slf4j
public class SilentExecutor {

    public static void execute(Runnable runnable) {
        try {
            runnable.run();
        } catch (Exception ex) {
            log.error("Failed to execute: ", ex);
        }
    }
}
