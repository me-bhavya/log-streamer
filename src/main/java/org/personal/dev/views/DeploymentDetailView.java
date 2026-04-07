package org.personal.dev.views;

import io.dropwizard.views.common.View;
import java.util.List;

public class DeploymentDetailView extends View {
    private final String deploymentId;
    private final List<String> logLines;

    public DeploymentDetailView(String deploymentId, List<String> logLines) {
        super("deployment-detail.ftl");
        this.deploymentId = deploymentId;
        this.logLines = logLines;
    }

    public String getDeploymentId() {
        return deploymentId;
    }

    public List<String> getLogLines() {
        return logLines;
    }
    
    public String getLogLevel(String line) {
        if (line == null || line.isEmpty()) {
            return "INFO";
        }
        if (line.contains(" ERROR ")) {
            return "ERROR";
        }
        if (line.contains(" WARN ")) {
            return "WARN";
        }
        if (line.contains(" DEBUG ")) {
            return "DEBUG";
        }
        return "INFO";
    }
}