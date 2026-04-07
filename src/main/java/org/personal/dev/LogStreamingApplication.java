package org.personal.dev;

import io.dropwizard.core.Application;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.views.common.ViewBundle;
import io.dropwizard.views.freemarker.FreemarkerViewRenderer;
import org.glassfish.jersey.media.sse.SseFeature;
import org.personal.dev.resources.sse;

import java.util.Set;

public class LogStreamingApplication extends Application<LogStreamingConfiguration> {

    public static void main(final String[] args) throws Exception {
        new LogStreamingApplication().run(args);
    }

    @Override
    public String getName() {
        return "LogStreaming";
    }

    @Override
    public void initialize(final Bootstrap<LogStreamingConfiguration> bootstrap) {
        bootstrap.addBundle(new ViewBundle<LogStreamingConfiguration>(Set.of(new FreemarkerViewRenderer())));
    }

    @Override
    public void run(final LogStreamingConfiguration configuration,
                    final Environment environment) {
        environment.jersey().register(SseFeature.class);
        environment.jersey().register(new sse(configuration.getMaxConnections()));

        final LogStreamingHealthCheck healthCheck = new LogStreamingHealthCheck(
            configuration.getAppName()
        );
        environment.healthChecks().register("application", healthCheck);
    }

}
