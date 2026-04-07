package org.personal.dev.resources;

import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.datafaker.Faker;
import org.glassfish.jersey.media.sse.EventOutput;
import org.glassfish.jersey.media.sse.OutboundEvent;
import org.glassfish.jersey.media.sse.SseBroadcaster;
import org.glassfish.jersey.media.sse.SseFeature;
import org.personal.dev.LogStreamingConfiguration;
import org.personal.dev.views.DeploymentsView;
import org.personal.dev.views.DeploymentDetailView;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Singleton
@Path("/sse")
public class sse {
    
    private static final String DATA_DIR = "data";
    private static final Faker faker = new Faker();
    private static final Random random = new Random();
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private final Semaphore connectionSemaphore;
    private final int maxConnections;
    
    public sse() {
        this(100);
    }
    
    public sse(int maxConnections) {
        this.maxConnections = maxConnections;
        this.connectionSemaphore = new Semaphore(maxConnections);
    }
    
    @GET
    @Path("/deployments")
    @Produces(MediaType.TEXT_HTML)
    public DeploymentsView getDeployments() {
        try {
            java.nio.file.Path dataPath = Paths.get(DATA_DIR);
            
            if (!Files.exists(dataPath)) {
                return new DeploymentsView("Directory 'data' does not exist");
            }
            
            List<String> logFiles = Files.list(dataPath)
                .filter(Files::isRegularFile)
                .filter(p -> p.toString().endsWith(".log"))
                .map(java.nio.file.Path::getFileName)
                .map(java.nio.file.Path::toString)
                .sorted()
                .collect(Collectors.toList());
            
            return new DeploymentsView(logFiles);
        } catch (Exception e) {
            return new DeploymentsView("Error reading data directory: " + e.getMessage());
        }
    }

    @POST
    @Path("/deployments/new")
    @Produces(MediaType.APPLICATION_JSON)
    public Response createDeployment() {
        try {
            java.nio.file.Path dataPath = Paths.get(DATA_DIR);
            
            if (!Files.exists(dataPath)) {
                Files.createDirectories(dataPath);
            }
            
            String deploymentId = faker.number().digits(6);
            String fileName = "deployment_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + "_" + deploymentId + ".log";
            java.nio.file.Path logFile = dataPath.resolve(fileName);
            
            int lineCount = 5 + random.nextInt(6);
            
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile.toFile()))) {
                for (int i = 0; i < lineCount; i++) {
                    String logLine = generateLogLine();
                    writer.write(logLine);
                    writer.newLine();
                }
            }
            
            return Response.ok()
                .entity("{\"status\":\"success\",\"fileName\":\"" + fileName + "\",\"lines\":" + lineCount + "}")
                .build();
        } catch (IOException e) {
            return Response.serverError()
                .entity("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}")
                .build();
        }
    }
    
    @GET
    @Path("/deployment/{depId}")
    @Produces(MediaType.TEXT_HTML)
    public DeploymentDetailView getDeployment(@PathParam("depId") String depId) {
        try {
            java.nio.file.Path dataPath = Paths.get(DATA_DIR);
            
            if (!Files.exists(dataPath)) {
                return new DeploymentDetailView(depId, List.of("Data directory does not exist"));
            }
            
            java.nio.file.Path logFile = Files.list(dataPath)
                .filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().contains(depId))
                .findFirst()
                .orElse(null);
            
            if (logFile == null) {
                return new DeploymentDetailView(depId, List.of("Deployment log not found"));
            }
            
            List<String> logLines = Files.readAllLines(logFile);
            
            return new DeploymentDetailView(depId, logLines);
        } catch (Exception e) {
            return new DeploymentDetailView(depId, List.of("Error reading deployment log: " + e.getMessage()));
        }
    }
    
@GET
    @Path("/deployment/{depId}/stream")
    @Produces(SseFeature.SERVER_SENT_EVENTS)
    public EventOutput streamDeploymentLogs(@PathParam("depId") String depId) {
        final EventOutput eventOutput = new EventOutput();
        final OutboundEvent.Builder eventBuilder = new OutboundEvent.Builder();
        
        boolean acquired = false;
        try {
            acquired = connectionSemaphore.tryAcquire(5, TimeUnit.SECONDS);
            
            if (!acquired) {
                final OutboundEvent errorEvent = eventBuilder
                    .name("error")
                    .data(String.class, "Maximum concurrent connections (" + maxConnections + ") reached. Please try again later.")
                    .build();
                eventOutput.write(errorEvent);
                eventOutput.close();
                return eventOutput;
            }
            
            java.nio.file.Path dataPath = Paths.get(DATA_DIR);
            
            if (!Files.exists(dataPath)) {
                Files.createDirectories(dataPath);
            }
            
            java.nio.file.Path logFile = Files.list(dataPath)
                .filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().contains(depId))
                .findFirst()
                .orElse(null);
            
            Thread.sleep(500);
            
            try (BufferedWriter writer = logFile != null ? 
                new BufferedWriter(new FileWriter(logFile.toFile(), true)) : null) {
                
                for (int i = 0; i < 20; i++) {
                    String logLine = generateLogLine();
                    
                    if (writer != null) {
                        writer.write(logLine);
                        writer.newLine();
                        writer.flush();
                    }
                    
                    final OutboundEvent event = eventBuilder
                        .name("message")
                        .data(String.class, logLine)
                        .build();
                    
                    eventOutput.write(event);
                    
                    Thread.sleep(800);
                }
            }
            
            eventOutput.close();
        } catch (Exception e) {
            try {
                eventOutput.close();
            } catch (IOException ioe) {
                // Ignore
            }
        } finally {
            if (acquired) {
                connectionSemaphore.release();
            }
        }
        
        return eventOutput;
    }
    
    private String generateLogLine() {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String level = faker.options().option("INFO", "WARN", "ERROR", "DEBUG");
        String message = generateDeploymentMessage();
        
        return String.format("%s %s  %s", timestamp, level, message);
    }
    
    private String generateDeploymentMessage() {
        String[] messages = {
            "Starting deployment for " + faker.app().name() + " v" + faker.number().digits(1) + "." + faker.number().digits(1) + "." + faker.number().digits(1),
            "Pulling container image: " + faker.app().name().toLowerCase().replace(" ", "-") + ":v" + faker.number().digits(1) + "." + faker.number().digits(2),
            "Building application artifacts in environment: " + faker.options().option("production", "staging", "development"),
            "Deploying to server cluster: " + faker.options().option("us-east-1", "us-west-2", "eu-west-1"),
            "Service " + faker.app().name() + " successfully deployed on " + faker.number().numberBetween(1, 10) + " nodes",
            "Running health check for deployment ID: " + faker.number().digits(6),
            "Target servers: " + faker.number().numberBetween(2, 5) + " instances",
            "Traffic routing enabled for " + faker.app().name(),
            "Database migration completed successfully",
            "Rolling update finished for deployment: " + faker.number().digits(8),
            "Service mesh configured for " + faker.app().name(),
            "Auto-scaling policy applied: min=" + faker.number().numberBetween(1, 3) + ", max=" + faker.number().numberBetween(5, 20),
            "Secrets and config maps synchronized",
            "Network policies applied for " + faker.app().name().toLowerCase().replace(" ", "-"),
            "Deployment artifacts uploaded to registry: " + faker.internet().url(),
            "Verifying deployment " + faker.number().digits(4) + " on cluster nodes"
        };
        
        return messages[random.nextInt(messages.length)];
    }
}
