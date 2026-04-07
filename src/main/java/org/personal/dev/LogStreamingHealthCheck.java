package org.personal.dev;

import com.codahale.metrics.health.HealthCheck;

public class LogStreamingHealthCheck extends HealthCheck {
    private final String appName;

    public LogStreamingHealthCheck(String appName) {
        this.appName = appName;
    }

    @Override
    protected Result check() throws Exception {
        if (appName == null || appName.isEmpty()) {
            return Result.unhealthy("Application name is not configured");
        }
        return Result.healthy("Application '%s' is running", appName);
    }
}