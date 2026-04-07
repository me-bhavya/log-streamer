<!DOCTYPE html>
<html>
<head>
    <title>Deployments</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 40px;
        }
        h1 {
            color: #333;
        }
        ul {
            list-style-type: none;
            padding: 0;
        }
        li {
            padding: 10px;
            margin: 5px 0;
            background-color: #f4f4f4;
            border-left: 4px solid #007bff;
        }
        li:hover {
            background-color: #e9ecef;
        }
        li a {
            color: #007bff;
            text-decoration: none;
            display: block;
        }
        li a:hover {
            color: #0056b3;
        }
        .error {
            color: #dc3545;
        }
        .btn {
            background-color: #007bff;
            color: white;
            padding: 10px 20px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            margin-bottom: 20px;
        }
        .btn:hover {
            background-color: #0056b3;
        }
        .btn:disabled {
            background-color: #cccccc;
            cursor: not-allowed;
        }
        #status {
            margin-left: 10px;
            font-size: 14px;
        }
        .success {
            color: #28a745;
        }
    </style>
</head>
<body>
    <h1>Deployments</h1>
    
    <button class="btn" id="createDeploymentBtn" onclick="createNewDeployment()">Create New Deployment</button>
    <span id="status"></span>
    
    <#if error??>
        <p class="error">${error}</p>
    <#elseif logFiles?has_content>
        <ul>
            <#list logFiles as file>
                <li><a href="/sse/deployment/${extractDeploymentId(file)}">${file}</a></li>
            </#list>
        </ul>
    <#else>
        <p>No deployments found.</p>
    </#if>
    
    <script>
        function createNewDeployment() {
            const btn = document.getElementById('createDeploymentBtn');
            const status = document.getElementById('status');
            
            btn.disabled = true;
            status.textContent = 'Creating deployment...';
            status.className = '';
            
            fetch('/sse/deployments/new', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                }
            })
            .then(response => response.json())
            .then(data => {
                if (data.status === 'success') {
                    status.textContent = 'Created: ' + data.fileName + ' (' + data.lines + ' lines)';
                    status.className = 'success';
                    setTimeout(() => {
                        window.location.reload();
                    }, 1000);
                } else {
                    status.textContent = 'Error: ' + data.message;
                    status.className = 'error';
                    btn.disabled = false;
                }
            })
            .catch(error => {
                status.textContent = 'Error: ' + error;
                status.className = 'error';
                btn.disabled = false;
            });
        }
    </script>
</body>
</html>