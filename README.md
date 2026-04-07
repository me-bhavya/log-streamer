# Log Streamer - Server-Sent Events (SSE) POC

This project is a **Proof of Concept (POC)** demonstrating how to implement **Server-Sent Events (SSE)** in Java using a log streaming service as an example.

## Overview

This application simulates a deployment log streaming service that uses SSE to push real-time log updates to connected clients. It showcases how to implement real-time, one-way server-to-client communication in Java applications.

## Technology Stack

- **Framework**: Dropwizard (JAX-RS based)
- **SSE Implementation**: Jersey SSE Support
- **Template Engine**: FreeMarker
- **Build Tool**: Maven

## Features

- Real-time log streaming via SSE endpoints
- Web interface to view deployments
- Create new simulated deployments with generated logs
- Connection pooling with configurable maximum concurrent connections
- Streaming logs line by line to connected clients

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/sse/deployments` | View all deployment logs (HTML page) |
| POST | `/sse/deployments/new` | Create a new deployment log file |
| GET | `/sse/deployment/{depId}` | View a specific deployment log (HTML page) |
| GET | `/sse/deployment/{depId}/stream` | Stream deployment logs via SSE |

## How to Run

1. Build the application:
   ```bash
   mvn clean install
   ```

2. Start the server:
   ```bash
   java -jar target/log-streamer-*.jar server config.yml
   ```

3. Access the application:
   - Main UI: `http://localhost:8080/sse/deployments`
   - Health Check: `http://localhost:8081/healthcheck`

## SSE Implementation Details

The SSE implementation uses Jersey's `SseFeature` and `EventOutput` classes to stream events to clients:

- Connection management via `Semaphore` to limit concurrent connections
- Real-time log generation and streaming
- Proper resource cleanup on connection close

## Configuration

Connection limit can be configured in `config.yml`:

```yaml
maxConnections: 100
```

## Use Case

This POC demonstrates a practical use case for SSE where deployment logs are streamed in real-time to a client interface, allowing developers to monitor application deployments as they happen.