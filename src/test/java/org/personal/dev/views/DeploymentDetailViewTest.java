package org.personal.dev.views;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeploymentDetailViewTest {

    @Test
    void testConstructor_WithLogLines() {
        List<String> logLines = Arrays.asList(
            "2024-04-04 10:00:00 INFO  Test message 1",
            "2024-04-04 10:00:01 ERROR Test message 2"
        );
        
        DeploymentDetailView view = new DeploymentDetailView("dep123", logLines);
        
        assertNotNull(view);
        assertEquals("dep123", view.getDeploymentId());
        assertEquals(logLines, view.getLogLines());
    }

    @Test
    void testGetDeploymentId_ReturnsCorrectId() {
        List<String> logLines = Arrays.asList("log line 1");
        
        DeploymentDetailView view = new DeploymentDetailView("deployment-456", logLines);
        
        String result = view.getDeploymentId();
        
        assertEquals("deployment-456", result);
    }

    @Test
    void testGetLogLines_ReturnsCorrectList() {
        List<String> logLines = Arrays.asList(
            "2024-04-04 10:00:00 INFO  Starting deployment",
            "2024-04-04 10:00:05 INFO  Deployment complete"
        );
        
        DeploymentDetailView view = new DeploymentDetailView("abc123", logLines);
        
        List<String> result = view.getLogLines();
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("2024-04-04 10:00:00 INFO  Starting deployment"));
        assertTrue(result.contains("2024-04-04 10:00:05 INFO  Deployment complete"));
    }

    @Test
    void testGetLogLevel_ReturnsInfo() {
        DeploymentDetailView view = new DeploymentDetailView("test", Arrays.asList("log"));
        
        String result = view.getLogLevel("2024-04-04 10:00:00 INFO  Test message");
        
        assertEquals("INFO", result);
    }

    @Test
    void testGetLogLevel_ReturnsError() {
        DeploymentDetailView view = new DeploymentDetailView("test", Arrays.asList("log"));
        
        String result = view.getLogLevel("2024-04-04 10:00:00 ERROR Test error message");
        
        assertEquals("ERROR", result);
    }

    @Test
    void testGetLogLevel_ReturnsWarn() {
        DeploymentDetailView view = new DeploymentDetailView("test", Arrays.asList("log"));
        
        String result = view.getLogLevel("2024-04-04 10:00:00 WARN  Warning message");
        
        assertEquals("WARN", result);
    }

    @Test
    void testGetLogLevel_ReturnsDebug() {
        DeploymentDetailView view = new DeploymentDetailView("test", Arrays.asList("log"));
        
        String result = view.getLogLevel("2024-04-04 10:00:00 DEBUG Debug message");
        
        assertEquals("DEBUG", result);
    }

    @Test
    void testGetLogLevel_WithNullLine_ReturnsInfo() {
        DeploymentDetailView view = new DeploymentDetailView("test", Arrays.asList("log"));
        
        String result = view.getLogLevel(null);
        
        assertEquals("INFO", result);
    }

    @Test
    void testGetLogLevel_WithEmptyLine_ReturnsInfo() {
        DeploymentDetailView view = new DeploymentDetailView("test", Arrays.asList("log"));
        
        String result = view.getLogLevel("");
        
        assertEquals("INFO", result);
    }

    @Test
    void testGetLogLevel_WithNoLogLevel_ReturnsInfo() {
        DeploymentDetailView view = new DeploymentDetailView("test", Arrays.asList("log"));
        
        String result = view.getLogLevel("This is a plain message without log level");
        
        assertEquals("INFO", result);
    }
}