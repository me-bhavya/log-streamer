package org.personal.dev.views;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeploymentsViewTest {

    @Test
    void testConstructor_WithLogFiles() {
        List<String> logFiles = Arrays.asList("test1.log", "test2.log");
        
        DeploymentsView view = new DeploymentsView(logFiles);
        
        assertNotNull(view);
        assertEquals(logFiles, view.getLogFiles());
        assertNull(view.getError());
    }

    @Test
    void testConstructor_WithErrorMessage() {
        String errorMessage = "Error reading directory";
        
        DeploymentsView view = new DeploymentsView(errorMessage);
        
        assertNotNull(view);
        assertEquals(errorMessage, view.getError());
        assertNull(view.getLogFiles());
    }

    @Test
    void testGetLogFiles_ReturnsCorrectList() {
        List<String> logFiles = Arrays.asList("deployment1.log", "deployment2.log", "deployment3.log");
        
        DeploymentsView view = new DeploymentsView(logFiles);
        
        List<String> result = view.getLogFiles();
        
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("deployment1.log"));
        assertTrue(result.contains("deployment2.log"));
        assertTrue(result.contains("deployment3.log"));
    }

    @Test
    void testGetError_ReturnsCorrectMessage() {
        String errorMessage = "File not found";
        
        DeploymentsView view = new DeploymentsView(errorMessage);
        
        String result = view.getError();
        
        assertNotNull(result);
        assertEquals("File not found", result);
    }

    @Test
    void testExtractDeploymentId_WithValidFileName() {
        DeploymentsView view = new DeploymentsView(Arrays.asList("test.log"));
        
        String result = view.extractDeploymentId("deployment_20240404_123456.log");
        
        assertEquals("123456", result);
    }

    @Test
    void testExtractDeploymentId_WithSimpleFileName() {
        DeploymentsView view = new DeploymentsView(Arrays.asList("test.log"));
        
        String result = view.extractDeploymentId("simple.log");
        
        assertEquals("simple", result);
    }

    @Test
    void testExtractDeploymentId_WithNullFileName() {
        DeploymentsView view = new DeploymentsView(Arrays.asList("test.log"));
        
        String result = view.extractDeploymentId(null);
        
        assertEquals("", result);
    }

    @Test
    void testExtractDeploymentId_WithEmptyFileName() {
        DeploymentsView view = new DeploymentsView(Arrays.asList("test.log"));
        
        String result = view.extractDeploymentId("");
        
        assertEquals("", result);
    }
}