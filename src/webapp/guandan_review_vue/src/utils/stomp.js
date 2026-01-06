import SockJS from 'sockjs-client';
import Stomp from 'stompjs';
import { ElMessage } from 'element-plus';
import { BASE_URL } from './request';

const WS_BASE_URL = import.meta.env.VITE_WS_BASE_URL ||
  BASE_URL.replace('http://', 'ws://').replace('https://', 'wss://') + '/ws/guandan';

let stompClient = null;
let reconnectTimer = null;
let subscribedRoomId = null;
let roomSubscription = null; // 保存订阅实例
let messageCallback = null;

/**
 * 初始化STOMP连接
 * @param {Function} callback 消息接收回调 (message) => void
 */
export function initStomp(callback) {
  messageCallback = callback;
  if (stompClient && stompClient.connected) {
    disconnectStomp();
  }

  try {
    const socketUrl = `${WS_BASE_URL}`;
    const socket = new SockJS(socketUrl);
    stompClient = Stomp.over(socket);

    stompClient.debug = import.meta.env.DEV
      ? (str) => console.log('STOMP debug:', str)
      : () => {};

    stompClient.connect(
      {token:  localStorage.getItem('token')},
      (frame) => {
        console.log('STOMP连接成功:', frame);
        ElMessage.success('已连接到游戏服务器');
        clearTimeout(reconnectTimer);
        reconnectTimer = null;

        if (subscribedRoomId) {
          subscribeRoom(subscribedRoomId);
        }
      },
      (error) => {
        console.error('STOMP连接失败/断开:', error);
        ElMessage.warning('与游戏服务器断开连接，正在重连...');
        if (!reconnectTimer) {
          reconnectTimer = setTimeout(() => {
            initStomp(messageCallback);
          }, 5000);
        }
      }
    );
  } catch (error) {
    console.error('初始化STOMP失败:', error);
    ElMessage.error('连接游戏服务器失败，请稍后重试');

    if (!reconnectTimer) {
      reconnectTimer = setTimeout(() => {
        initStomp(messageCallback);
      }, 5000);
    }
  }
}

/**
 * 订阅房间消息
 * @param {String} roomId 房间ID
 */
export function subscribeRoom(roomId) {
  const checkAndSubscribe = () => {
    if (stompClient && stompClient.connected) {
      if (roomSubscription) {
        roomSubscription.unsubscribe();
        roomSubscription = null;
      }
      subscribedRoomId = roomId;
      roomSubscription = stompClient.subscribe(`/topic/game/${roomId}`, (message) => {
        try {
          const msg = JSON.parse(message.body);
          console.log('收到房间消息:', msg);
          if (messageCallback) {
            messageCallback(msg);
          }
        } catch (error) {
          console.error('解析房间消息失败:', error);
          ElMessage.warning('收到无效的游戏消息');
        }
      });
      ElMessage.success(`已订阅房间[${roomId}]消息`);
    } else {
      setTimeout(checkAndSubscribe, 100);
    }
  };
  checkAndSubscribe();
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

  try {
    const sendUrl = `/app/game/operation/${roomId}`;
    stompClient.send(
      sendUrl,
      {},
      JSON.stringify(req)
    );
  } catch (error) {
    console.error('发送游戏消息失败:', error);
    ElMessage.error('发送操作失败，请重试');
  }
}

/**
 * 断开STOMP连接
 */
export function disconnectStomp() {
  if (roomSubscription) {
    roomSubscription.unsubscribe();
    roomSubscription = null;
  }
  if (stompClient) {
    stompClient.disconnect(() => {
      console.log('STOMP连接已手动断开');
    });
    stompClient = null;
  }
  // 清除定时器
  if (reconnectTimer) {
    clearTimeout(reconnectTimer);
    reconnectTimer = null;
  }
  // 重置状态
  subscribedRoomId = null;
  messageCallback = null;

  ElMessage.info('已断开与游戏服务器的连接');
}