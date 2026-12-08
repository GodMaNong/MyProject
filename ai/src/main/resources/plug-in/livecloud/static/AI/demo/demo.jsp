<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AI聊天助手</title>

    <style>
        /* 基础样式 */
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: 'Inter', system-ui, -apple-system, sans-serif;
        }

        body {
            background-color: #f9fafb;
            color: #1f2937;
            line-height: 1.5;
        }

        .container {
            max-width: 64rem;
            margin: 0 auto;
            padding: 2rem 1rem;
        }

        /* 头部样式 */
        header {
            text-align: center;
            margin-bottom: 1.5rem;
        }

        h1 {
            font-size: clamp(1.8rem, 4vw, 2.5rem);
            font-weight: 700;
            margin-bottom: 0.5rem;
            color: #1f2937;
        }

        .header-subtitle {
            color: #6b7280;
        }

        /* 聊天容器样式 */
        .chat-container {
            background-color: white;
            border-radius: 0.75rem;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
            overflow: hidden;
            display: flex;
            flex-direction: column;
            height: 70vh;
            max-height: 600px;
        }

        /* 聊天消息区域 */
        #chat-messages {
            flex: 1;
            padding: 1rem;
            overflow-y: auto;
            space-y: 1rem;
        }

        .message {
            display: flex;
            align-items: flex-start;
            margin-bottom: 1rem;
            animation: fadeIn 0.3s ease-in-out;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(10px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .avatar {
            flex-shrink: 0;
            width: 2rem;
            height: 2rem;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 0.75rem;
        }

        .chat-bubble-user {
            background-color: #3b82f6;
            color: white;
            border-radius: 0.5rem;
            border-top-right-radius: 0;
            padding: 1rem;
            max-width: 80%;
            margin-left: auto;
        }

        .chat-bubble-ai {
            background-color: #f3f4f6;
            color: #1f2937;
            border-radius: 0.5rem;
            border-top-left-radius: 0;
            padding: 1rem;
            max-width: 80%;
            margin-right: auto;
        }

        /* 输入区域样式 */
        .input-area {
            border-top: 1px solid #e5e7eb;
            padding: 1rem;
            background-color: #f9fafb;
        }

        .chat-form {
            display: flex;
            gap: 0.5rem;
        }

        #message-input {
            flex: 1;
            border: 1px solid #d1d5db;
            border-radius: 0.5rem;
            padding: 0.75rem;
            outline: none;
            resize: none;
            transition: all 0.2s;
        }

        #message-input:focus {
            border-color: #3b82f6;
            box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.25);
        }

        .send-button {
            background-color: #3b82f6;
            color: white;
            border: none;
            border-radius: 0.5rem;
            padding: 0 1rem;
            cursor: pointer;
            transition: all 0.2s;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .send-button:hover {
            background-color: #2563eb;
            transform: scale(1.05);
        }

        .send-button:disabled {
            opacity: 0.5;
            cursor: not-allowed;
            transform: none;
        }

        /* 连接状态样式 */
        .connection-status {
            margin-top: 1rem;
            font-size: 0.875rem;
            color: #6b7280;
            display: flex;
            align-items: center;
        }

        .status-indicator {
            width: 0.5rem;
            height: 0.5rem;
            border-radius: 50%;
            margin-right: 0.5rem;
        }

        /* 正在输入指示器 */
        .typing-indicator-container {
            display: flex;
            align-items: flex-start;
            margin-bottom: 1rem;
        }

        .typing-indicator {
            display: flex;
            align-items: center;
            gap: 0.25rem;
        }

        .typing-indicator span {
            width: 0.5rem;
            height: 0.5rem;
            background-color: #9ca3af;
            border-radius: 50%;
            animation: bounce 1.4s infinite ease-in-out both;
        }

        .typing-indicator span:nth-child(2) {
            animation-delay: 0.2s;
        }

        .typing-indicator span:nth-child(3) {
            animation-delay: 0.4s;
        }

        @keyframes bounce {
            0%, 80%, 100% { transform: scale(0); }
            40% { transform: scale(1); }
        }

        /* 链接样式 */
        a {
            color: #3b82f6;
            text-decoration: underline;
        }
    </style>
</head>
<body>
<div class="container">
    <header>
        <h1>
            <span class="icon">💬</span> AI聊天助手
        </h1>
        <p class="header-subtitle">通过WebSocket实时与AI助手对话</p>
    </header>

    <!-- 聊天容器 -->
    <div class="chat-container">
        <!-- 聊天记录区域 -->
        <div id="chat-messages">
            <!-- 系统提示消息 -->
            <div class="message">
                <div class="avatar" style="background-color: #d1d5db; color: #6b7280;">
                    <span>ⓘ</span>
                </div>
                <div class="chat-bubble-ai">
                    <p>您好！我是AI助手，有什么可以帮助您的吗？</p>
                </div>
            </div>
            <!-- 聊天消息会动态添加到这里 -->
        </div>

        <!-- 输入区域 -->
        <div class="input-area">
            <form id="chat-form" class="chat-form">
                    <textarea
                            id="message-input"
                            placeholder="请输入消息..."
                            rows="2"
                    ></textarea>
                <button
                        type="submit"
                        class="send-button"
                        disabled
                >
                    <span>发送</span>
                </button>
            </form>
        </div>
    </div>

    <!-- 连接状态信息 -->
    <div id="connection-status" class="connection-status">
        <span id="status-indicator" class="status-indicator" style="background-color: #ef4444;"></span>
        <span>未连接</span>
    </div>
</div>

<script>
    // WebSocket连接对象
    let websocket;
    // 连接状态
    let isConnected = false;
    // 聊天消息容器
    const chatMessages = document.getElementById('chat-messages');
    // 消息输入框
    const messageInput = document.getElementById('message-input');
    // 聊天表单
    const chatForm = document.getElementById('chat-form');
    // 连接状态指示器
    const statusIndicator = document.getElementById('status-indicator');
    const statusText = document.querySelector('#connection-status span:last-child');

    // 初始化WebSocket连接
    function initWebSocket() {
        // 关闭现有连接
        if (websocket) {
            websocket.close();
        }

        // 构建WebSocket连接URL (根据实际情况修改)
        const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const wsUri = `${wsProtocol}//${window.location.host}/ai-chat-websocket`;

        try {
            websocket = new WebSocket(wsUri);

            // 连接成功
            websocket.onopen = function() {
                isConnected = true;
                updateConnectionStatus(true, '已连接');
                console.log('WebSocket连接已建立');
            };

            // 接收消息
            websocket.onmessage = function(event) {
                const message = event.data;
                console.log('收到消息:', message);
                addMessageToChat('ai', message);

                // 移除正在输入指示器
                removeTypingIndicator();
            };

            // 连接关闭
            websocket.onclose = function(event) {
                isConnected = false;
                updateConnectionStatus(false, `连接已关闭 (代码: ${event.code})`);
                console.log('WebSocket连接已关闭');

                // 自动重连
                setTimeout(initWebSocket, 3000);
            };

            // 连接错误
            websocket.onerror = function(error) {
                console.error('WebSocket错误:', error);
                updateConnectionStatus(false, '连接错误');
            };
        } catch (e) {
            console.error('WebSocket初始化失败:', e);
            updateConnectionStatus(false, '连接失败');
        }
    }

    // 更新连接状态显示
    function updateConnectionStatus(connected, text) {
        if (connected) {
            statusIndicator.style.backgroundColor = '#10b981';
            chatForm.querySelector('button').disabled = false;
        } else {
            statusIndicator.style.backgroundColor = '#ef4444';
            chatForm.querySelector('button').disabled = true;
        }
        statusText.textContent = text;
    }

    // 添加消息到聊天窗口
    function addMessageToChat(sender, content) {
        const messageDiv = document.createElement('div');
        messageDiv.className = 'message';

        let avatarHtml, bubbleClass;

        if (sender === 'user') {
            avatarHtml = '<div class="avatar" style="background-color: #3b82f6; color: white;"><span>👤</span></div>';
            bubbleClass = 'chat-bubble-user';
        } else {
            avatarHtml = '<div class="avatar" style="background-color: #10b981; color: white;"><span>🤖</span></div>';
            bubbleClass = 'chat-bubble-ai';
        }

        messageDiv.innerHTML = `
                ${avatarHtml}
                <div class="${bubbleClass}">
                    <p>${formatMessage(content)}</p>
                </div>
            `;

        chatMessages.appendChild(messageDiv);
        // 滚动到底部
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    // 格式化消息内容
    function formatMessage(content) {
        // 简单处理换行
        return content
            .replace(/\n/g, '<br>')
            // 处理链接
            .replace(/(https?:\/\/[^\s]+)/g, '<a href="$1" target="_blank">$1</a>');
    }

    // 显示"正在输入"指示器
    function showTypingIndicator() {
        // 先移除已有的指示器
        removeTypingIndicator();

        const indicatorDiv = document.createElement('div');
        indicatorDiv.className = 'typing-indicator-container';
        indicatorDiv.innerHTML = `
                <div class="avatar" style="background-color: #10b981; color: white;">
                    <span>🤖</span>
                </div>
                <div class="chat-bubble-ai">
                    <div class="typing-indicator">
                        <span></span>
                        <span></span>
                        <span></span>
                    </div>
                </div>
            `;

        chatMessages.appendChild(indicatorDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    // 移除"正在输入"指示器
    function removeTypingIndicator() {
        const indicator = document.querySelector('.typing-indicator-container');
        if (indicator) {
            indicator.remove();
        }
    }

    // 发送消息
    function sendMessage(message) {
        if (!isConnected || !message.trim()) {
            return false;
        }

        try {
            // 添加用户消息到聊天窗口
            addMessageToChat('user', message);

            // 发送消息到服务器
            websocket.send(message);

            // 显示正在输入指示器
            showTypingIndicator();

            // 清空输入框
            messageInput.value = '';
            // 调整输入框高度
            adjustTextareaHeight();

            return true;
        } catch (e) {
            console.error('发送消息失败:', e);
            return false;
        }
    }

    // 调整文本框高度以适应内容
    function adjustTextareaHeight() {
        messageInput.style.height = 'auto';
        messageInput.style.height = (messageInput.scrollHeight < 100 ? messageInput.scrollHeight : 100) + 'px';
    }

    // 表单提交事件
    chatForm.addEventListener('submit', function(e) {
        e.preventDefault();
        const message = messageInput.value.trim();
        sendMessage(message);
    });

    // 输入框事件监听
    messageInput.addEventListener('input', adjustTextareaHeight);

    // 支持按Enter发送消息，Shift+Enter换行
    messageInput.addEventListener('keydown', function(e) {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            const message = messageInput.value.trim();
            sendMessage(message);
        }
    });

    // 页面加载时初始化WebSocket连接
    window.addEventListener('load', function() {
        initWebSocket();
        adjustTextareaHeight();
    });

    // 页面关闭时关闭WebSocket连接
    window.addEventListener('beforeunload', function() {
        if (websocket) {
            websocket.close();
        }
    });
</script>
</body>
</html>
