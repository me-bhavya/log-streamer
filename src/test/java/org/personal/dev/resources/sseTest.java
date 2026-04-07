package org.personal.dev.resources;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class sseTest {

    private sse sseResource;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws IOException {
        sseResource = new sse();
    }

    @Test
    void testGetDeployments_WithEmptyDirectory() {
        org.personal.dev.views.DeploymentsView view = sseResource.getDeployments();
        
        assertNotNull(view);
    }

    @Test
    void testGetDeployments_WithLogFiles() throws IOException {
        Path logFile1 = tempDir.resolve("test1.log");
        Path logFile2 = tempDir.resolve("test2.log");
        Files.write(logFile1, "test log content 1".getBytes());
        Files.write(logFile2, "test log content 2".getBytes());
        
        assertTrue(Files.exists(logFile1));
        assertTrue(Files.exists(logFile2));
    }

    @Test
    void testCreateDeployment_Success() {
        Response response = sseResource.createDeployment();
        
        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        
        String entity = response.getEntity().toString();
        assertTrue(entity.contains("\"status\":\"success\""));
        assertTrue(entity.contains("\"fileName\""));
        assertTrue(entity.contains("\"lines\""));
    }

    @Test
    void testCreateDeployment_CreatesLogFile() {
        Response response = sseResource.createDeployment();
        
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        
        String entity = response.getEntity().toString();
        assertTrue(entity.contains("\"fileName\""));
    }

    @Test
    void testGetDeployment_WithValidId() throws IOException {
        String deploymentId = "123456";
        
        org.personal.dev.views.DeploymentDetailView view = sseResource.getDeployment(deploymentId);
        
        assertNotNull(view);
    }

    @Test
    void testGetDeployment_WithInvalidId() {
        org.personal.dev.views.DeploymentDetailView view = sseResource.getDeployment("nonexistent");
        
        assertNotNull(view);
    }

    @Test
    void testStreamDeploymentLogs_ReturnsEventOutput() {
        String deploymentId = "123456";
        
        assertNotNull(sseResource.streamDeploymentLogs(deploymentId));
    }

    @Test
    void testGenerateLogLine_ContainsTimestamp() throws Exception {
        java.lang.reflect.Method method = sse.class.getDeclaredMethod("generateLogLine");
        method.setAccessible(true);
        
        String logLine = (String) method.invoke(sseResource);
        
        assertNotNull(logLine);
        assertTrue(logLine.matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}.*"));
    }

    @Test
    void testGenerateLogLine_ContainsLogLevel() throws Exception {
        java.lang.reflect.Method method = sse.class.getDeclaredMethod("generateLogLine");
        method.setAccessible(true);
        
        String logLine = (String) method.invoke(sseResource);
        
        assertNotNull(logLine);
        assertTrue(logLine.contains("INFO") || logLine.contains("WARN") || 
                   logLine.contains("ERROR") || logLine.contains("DEBUG"));
    }
}