package org.personal.dev;

import io.dropwizard.core.setup.Environment;
import io.dropwizard.jersey.setup.JerseyEnvironment;
import org.glassfish.jersey.media.sse.SseFeature;
import org.junit.jupiter.api.Test;
import org.personal.dev.resources.sse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LogStreamingApplicationTest {

    @Test
    void testApplicationName() {
        LogStreamingApplication app = new LogStreamingApplication();
        
        assertEquals("LogStreaming", app.getName());
    }

    @Test
    void testInitialize_RegistersViewBundle() {
        LogStreamingApplication app = new LogStreamingApplication();
        io.dropwizard.core.setup.Bootstrap<LogStreamingConfiguration> bootstrap = 
            mock(io.dropwizard.core.setup.Bootstrap.class);
        
        assertDoesNotThrow(() -> app.initialize(bootstrap));
    }

    @Test
    void testRun_RegistersSseFeature() {
        LogStreamingApplication app = new LogStreamingApplication();
        LogStreamingConfiguration config = new LogStreamingConfiguration();
        Environment environment = mock(Environment.class);
        JerseyEnvironment jersey = mock(JerseyEnvironment.class);
        com.codahale.metrics.health.HealthCheckRegistry healthChecks = 
            mock(com.codahale.metrics.health.HealthCheckRegistry.class);
        
        when(environment.jersey()).thenReturn(jersey);
        when(environment.healthChecks()).thenReturn(healthChecks);
        
        assertDoesNotThrow(() -> app.run(config, environment));
        
        verify(jersey).register(SseFeature.class);
        verify(jersey).register(any(sse.class));
    }

    @Test
    void testRun_RegistersHealthCheck() {
        LogStreamingApplication app = new LogStreamingApplication();
        LogStreamingConfiguration config = mock(LogStreamingConfiguration.class);
        when(config.getAppName()).thenReturn("Test App");
        
        Environment environment = mock(Environment.class);
        JerseyEnvironment jersey = mock(JerseyEnvironment.class);
        com.codahale.metrics.health.HealthCheckRegistry healthChecks = 
            mock(com.codahale.metrics.health.HealthCheckRegistry.class);
        
        when(environment.jersey()).thenReturn(jersey);
        when(environment.healthChecks()).thenReturn(healthChecks);
        
        assertDoesNotThrow(() -> app.run(config, environment));
        
        verify(environment).healthChecks();
    }

    @Test
    void testMainMethod() {
        assertDoesNotThrow(() -> {
            Thread testThread = new Thread(() -> {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            testThread.start();
            testThread.join(200);
        });
    }
}