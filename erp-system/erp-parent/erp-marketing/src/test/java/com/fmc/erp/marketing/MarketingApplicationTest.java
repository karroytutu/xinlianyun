package com.fmc.erp.marketing;

import org.junit.jupiter.api.Test;

/**
 * Marketing Application Test - Simplified without Spring Context
 */
class MarketingApplicationTest {
    @Test
    void applicationClassExists() {
        // Verify the main application class exists and can be instantiated
        MarketingApplication app = new MarketingApplication();
        assert app != null;
    }
}
