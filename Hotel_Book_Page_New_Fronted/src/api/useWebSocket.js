import { ref } from 'vue';
import { ElNotification } from 'element-plus';

// 1. 定义并导出全局未读数（响应式）
export const unreadMsgCount = ref(0);

export function useNotificationSocket() {
    let socket = null;
    let reconnectTimer = null;
    let currentUserId = null;

    const connect = (userId) => {
        if (!userId) return;
        if (socket && (socket.readyState === WebSocket.OPEN || socket.readyState === WebSocket.CONNECTING)) {
            return;
        }

        currentUserId = userId;
        const wsUrl = `ws://localhost:8088/ws/notification?userId=${userId}`;
        socket = new WebSocket(wsUrl);

        socket.onopen = () => {
            console.log("%c[WebSocket] 连接已建立", "color: #409EFF; font-weight: bold;");
            if (reconnectTimer) {
                clearInterval(reconnectTimer);
                reconnectTimer = null;
            }
        };

        socket.onmessage = (event) => {
            try {
                const data = JSON.parse(event.data);
                
                unreadMsgCount.value++;

                ElNotification({
                    title: data.title || '系统通知',
                    message: data.content,
                    type: 'success',
                    duration: 5000,
                    position: 'bottom-right'
                });
            } catch (e) {
                console.error("解析 WebSocket 消息失败", e);
            }
        };

        socket.onclose = () => {
            console.warn("[WebSocket] 连接断开，10秒后尝试重连...");
            socket = null;
            // 如果不是手动调用的 close()，则尝试重连
            if (!reconnectTimer && currentUserId) {
                reconnectTimer = setInterval(() => {
                    connect(currentUserId);
                }, 10000);
            }
        };

        socket.onerror = (err) => {
            console.error("[WebSocket] 发生错误", err);
            socket?.close();
        };
    };

    const close = () => {
        currentUserId = null;
        if (socket) {
            socket.close();
            socket = null;
        }
        if (reconnectTimer) {
            clearInterval(reconnectTimer);
            reconnectTimer = null;
        }
    };

    return { connect, close };
}