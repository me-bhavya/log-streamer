package org.personal.dev;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogStreamingConfigurationTest {

    @Test
    void testDefaultAppName() {
        LogStreamingConfiguration config = new LogStreamingConfiguration();
        
        assertEquals("Log Streaming", config.getAppName());
    }

    @Test
    void testDefaultMaxConnections() {
        LogStreamingConfiguration config = new LogStreamingConfiguration();
        
        assertEquals(100, config.getMaxConnections());
    }

    @Test
    void testSetAppName() {
        LogStreamingConfiguration config = new LogStreamingConfiguration();
        
        config.setAppName("Test App");
        
        assertEquals("Test App", config.getAppName());
    }

    @Test
    void testSetMaxConnections() {
        LogStreamingConfiguration config = new LogStreamingConfiguration();
        
        config.setMaxConnections(50);
        
        assertEquals(50, config.getMaxConnections());
    }

    @Test
    void testSetNullAppName() {
        LogStreamingConfiguration config = new LogStreamingConfiguration();
        
        config.setAppName(null);
        
        assertNull(config.getAppName());
    }

    @Test
    void testSetZeroMaxConnections() {
        LogStreamingConfiguration config = new LogStreamingConfiguration();
        
        config.setMaxConnections(0);
        
        assertEquals(0, config.getMaxConnections());
    }
}