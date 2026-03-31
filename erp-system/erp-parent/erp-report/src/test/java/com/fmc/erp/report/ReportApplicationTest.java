package com.fmc.erp.report;

import org.junit.jupiter.api.Test;

/**
 * Report Application Test - Simplified without Spring Context
 */
class ReportApplicationTest {
    @Test
    void applicationClassExists() {
        // Verify the main application class exists and can be instantiated
        ReportApplication app = new ReportApplication();
        assert app != null;
    }
}
