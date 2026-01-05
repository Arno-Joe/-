import request from '@/utils/request';

export function createRoom(userId, userName, avatar) {
  return request({
    url: '/game/room/create',
    method: 'post',
    params: { userId, userName, avatar }
  });
}

export function joinRoom(roomId, userId, userName, avatar) {
  return request({
    url: '/game/room/join',
    method: 'post',
    params: { roomId, userId, userName, avatar }
  });
}

export function getRoomList(onlyNotFull = false) {
  return request({
    url: '/game/room/list',
    method: 'get',
    params: { onlyNotFull }
  });
}

export function getRoomInfo(roomId) {
  return request({
    url: '/game/room/info',
    method: 'get',
    params: { roomId }
  });
}

export function updateReady(roomId, userId, isReady) {
  return request({
    url: '/game/room/ready',
    method: 'post',
    params: { roomId, userId, isReady}
  });
}

/**
 * 开始游戏（仅创建者可调用）
 * @param {String} roomId 房间ID
 * @returns {Promise}
 */
export function startGame(roomId) {
  return request({
    url: '/game/room/start',
    method: 'post',
    params: { roomId }
  });
}