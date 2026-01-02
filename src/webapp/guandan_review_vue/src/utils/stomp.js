import SockJS from 'sockjs-client';
import { Client } from 'stompjs';
import { ElMessage } from 'element-plus';
import { BASE_URL } from './request';

const WS_BASE_URL = import.meta.env.VITE_WS_BASE_URL ||
  BASE_URL.replace('http://', 'ws://').replace('https://', 'wss://');

// STOMP客户端实例
let stompClient = null;
// 重连定时器
let reconnectTimer = null;
// 订阅的房间ID（用于重连后重新订阅）
let subscribedRoomId = null;
// 消息回调函数（供页面接收消息）
let messageCallback = null;

/**
 * 初始化STOMP连接
 * @param {Function} callback 消息接收回调 (message) => void
 */
export function initStomp(callback) {
  messageCallback = callback;
  if (stompClient?.connected) {
    disconnectStomp();
  }
  const socketUrl = `${WS_BASE_URL}/ws/guandan`;
  const socket = new SockJS(socketUrl);
  stompClient = new Client({
    webSocketFactory: () => socket,
    reconnectDelay: 5000, // 重连延迟
    debug: (str) => {
      if (import.meta.env.DEV) {
        console.log('STOMP debug:', str);
      }
    }
  });

  stompClient.onConnect = (frame) => {
    console.log('STOMP连接成功:', frame);
    ElMessage.success('已连接到游戏服务器');
    clearInterval(reconnectTimer);
    if (subscribedRoomId) {
      subscribeRoom(subscribedRoomId);
    }
  };

  stompClient.onDisconnect = () => {
    console.log('STOMP连接断开');
    ElMessage.warning('与游戏服务器断开连接，正在重连...');
    reconnectTimer = setInterval(() => {
      initStomp(messageCallback);
    }, 5000);
  };

  stompClient.onStompError = (frame) => {
    console.error('STOMP错误:', frame.headers['message']);
    ElMessage.error('游戏连接异常：' + frame.headers['message']);
  };

  stompClient.activate();
}

/**
 * 订阅房间消息
 * @param {String} roomId 房间ID
 */
export function subscribeRoom(roomId) {
  if (!stompClient || !stompClient.connected) {
    ElMessage.error('未连接到游戏服务器');
    return;
  }
  // 取消旧订阅
  if (subscribedRoomId) {
    stompClient.unsubscribe(`/topic/game/${subscribedRoomId}`);
  }
  // 订阅新房间
  subscribedRoomId = roomId;
  stompClient.subscribe(`/topic/game/${roomId}`, (message) => {
    const msg = JSON.parse(message.body);
    console.log('收到房间消息:', msg);
    if (messageCallback) {
      messageCallback(msg);
    }
  });
  ElMessage.success(`已订阅房间[${roomId}]消息`);
}

/**
 * 发送游戏操作消息
 * @param {String} roomId 房间ID
 * @param {Object} req 操作请求
 */
export function sendGameOperation(roomId, req) {
  if (!stompClient || !stompClient.connected) {
    ElMessage.error('未连接到游戏服务器');
    return;
  }
  const sendUrl = `/app/game/operation/${roomId}`;
  stompClient.publish({
    destination: sendUrl,
    body: JSON.stringify(req)
  });
}

/**
 * 断开STOMP连接
 */
export function disconnectStomp() {
  if (stompClient) {
    stompClient.deactivate();
    stompClient = null;
  }
  clearInterval(reconnectTimer);
  subscribedRoomId = null;
  console.log('STOMP连接已手动断开');
}