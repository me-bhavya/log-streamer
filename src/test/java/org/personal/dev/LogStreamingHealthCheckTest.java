package org.personal.dev;

import com.codahale.metrics.health.HealthCheck;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogStreamingHealthCheckTest {

    @Test
    void testCheck_WithValidAppName() throws Exception {
        LogStreamingHealthCheck healthCheck = new LogStreamingHealthCheck("Test App");
        
        HealthCheck.Result result = healthCheck.check();
        
        assertTrue(result.isHealthy());
        assertEquals("Application 'Test App' is running", result.getMessage());
    }

    @Test
    void testCheck_WithDifferentAppName() throws Exception {
        LogStreamingHealthCheck healthCheck = new LogStreamingHealthCheck("Production App");
        
        HealthCheck.Result result = healthCheck.check();
        
        assertTrue(result.isHealthy());
        assertTrue(result.getMessage().contains("Production App"));
    }

    @Test
    void testCheck_WithNullAppName() throws Exception {
        LogStreamingHealthCheck healthCheck = new LogStreamingHealthCheck(null);
        
        HealthCheck.Result result = healthCheck.check();
        
        assertFalse(result.isHealthy());
        assertEquals("Application name is not configured", result.getMessage());
    }

    @Test
    void testCheck_WithEmptyAppName() throws Exception {
        LogStreamingHealthCheck healthCheck = new LogStreamingHealthCheck("");
        
        HealthCheck.Result result = healthCheck.check();
        
        assertFalse(result.isHealthy());
        assertEquals("Application name is not configured", result.getMessage());
    }

    @Test
    void testConstructor() {
        String appName = "Test Application";
        
        LogStreamingHealthCheck healthCheck = new LogStreamingHealthCheck(appName);
        
        assertNotNull(healthCheck);
    }
}