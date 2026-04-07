package org.personal.dev.views;

import io.dropwizard.views.common.View;
import java.util.List;

public class DeploymentsView extends View {
    private final List<String> logFiles;
    private final String error;

    public DeploymentsView(List<String> logFiles) {
        super("deployments.ftl");
        this.logFiles = logFiles;
        this.error = null;
    }

    public DeploymentsView(String errorMessage) {
        super("deployments.ftl");
        this.logFiles = null;
        this.error = errorMessage;
    }

    public List<String> getLogFiles() {
        return logFiles;
    }

    public String getError() {
        return error;
    }
    
    public String extractDeploymentId(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        String name = fileName.replace(".log", "");
        String[] parts = name.split("_");
        if (parts.length >= 3) {
            return parts[parts.length - 1];
        }
        return name;
    }
}