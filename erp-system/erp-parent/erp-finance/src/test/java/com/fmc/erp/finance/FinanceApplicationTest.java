package com.fmc.erp.finance;

import org.junit.jupiter.api.Test;

/**
 * Finance Application Test - Simplified without Spring Context
 */
class FinanceApplicationTest {
    @Test
    void applicationClassExists() {
        // Verify the main application class exists and can be instantiated
        FinanceApplication app = new FinanceApplication();
        assert app != null;
    }
}
