<!DOCTYPE html>
<html>
<head>
    <title>Deployment ${deploymentId}</title>
    <style>
        body {
            font-family: 'Courier New', monospace;
            margin: 40px;
            background-color: #f5f5f5;
        }
        h1 {
            color: #333;
            font-family: Arial, sans-serif;
        }
        .log-container {
            background-color: #1e1e1e;
            color: #d4d4d4;
            padding: 20px;
            border-radius: 5px;
            overflow-x: auto;
            max-height: 80vh;
            overflow-y: auto;
        }
        .log-line {
            margin: 2px 0;
            white-space: pre-wrap;
            word-wrap: break-word;
        }
        .log-line.INFO {
            color: #4ec9b0;
        }
        .log-line.WARN {
            color: #dcdcaa;
        }
        .log-line.ERROR {
            color: #f48771;
        }
        .log-line.DEBUG {
            color: #808080;
        }
        .controls {
            margin-bottom: 20px;
            font-family: Arial, sans-serif;
        }
        .btn {
            background-color: #007bff;
            color: white;
            padding: 8px 16px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            margin-right: 10px;
        }
        .btn:hover {
            background-color: #0056b3;
        }
        .btn-stop {
            background-color: #dc3545;
        }
        .btn-stop:hover {
            background-color: #a71d2a;
        }
        #status {
            margin-left: 10px;
            font-size: 14px;
        }
        .success {
            color: #28a745;
        }
        .error {
            color: #dc3545;
        }
    </style>
</head>
<body>
    <h1>Deployment: ${deploymentId}</h1>
    
    <div class="controls">
        <button class="btn" id="startStreamBtn" onclick="startStream()">Start Real-time Logs</button>
        <button class="btn btn-stop" id="stopStreamBtn" onclick="stopStream()" style="display: none;">Stop Stream</button>
        <span id="status"></span>
        <a href="/sse/deployments" class="btn" style="text-decoration: none;">Back to List</a>
    </div>
    
    <div class="log-container" id="logContainer">
        <#if logLines?has_content>
            <#list logLines as line>
                <div class="log-line ${getLogLevel(line)}">${line}</div>
            </#list>
        <#else>
            <div class="log-line">No logs available for this deployment.</div>
        </#if>
    </div>
    
    <script>
        let eventSource = null;
        let isStreaming = false;
        
        function getLogLevel(line) {
            if (line.includes(' ERROR ')) return 'ERROR';
            if (line.includes(' WARN ')) return 'WARN';
            if (line.includes(' INFO ')) return 'INFO';
            if (line.includes(' DEBUG ')) return 'DEBUG';
            return 'INFO';
        }
        
        function startStream() {
            if (isStreaming) return;
            
            const startBtn = document.getElementById('startStreamBtn');
            const stopBtn = document.getElementById('stopStreamBtn');
            const status = document.getElementById('status');
            
            startBtn.style.display = 'none';
            stopBtn.style.display = 'inline-block';
            status.textContent = 'Streaming logs...';
            status.className = 'success';
            
            isStreaming = true;
            
            const deploymentId = '${deploymentId}';
            eventSource = new EventSource('/sse/deployment/' + deploymentId + '/stream');
            
            eventSource.onmessage = function(event) {
                const logLine = event.data;
                const container = document.getElementById('logContainer');
                const lineDiv = document.createElement('div');
                lineDiv.className = 'log-line ' + getLogLevel(logLine);
                lineDiv.textContent = logLine;
                container.appendChild(lineDiv);
                container.scrollTop = container.scrollHeight;
            };
            
            eventSource.onerror = function(event) {
                console.error('SSE error:', event);
                status.textContent = 'Connection error. Retrying...';
                status.className = 'error';
            };
        }
        
        function stopStream() {
            if (eventSource) {
                eventSource.close();
                eventSource = null;
            }
            
            isStreaming = false;
            
            const startBtn = document.getElementById('startStreamBtn');
            const stopBtn = document.getElementById('stopStreamBtn');
            const status = document.getElementById('status');
            
            startBtn.style.display = 'inline-block';
            stopBtn.style.display = 'none';
            status.textContent = 'Stream stopped';
            status.className = '';
        }
        
        function autoScroll() {
            const container = document.getElementById('logContainer');
            container.scrollTop = container.scrollHeight;
        }
    </script>
</body>
</html>