import request from '@/utils/request';

export function createRoom(userId, userName) {
  return request({
    url: '/game/room/create',
    method: 'post',
    params: { userId, userName }
  });
}

export function joinRoom(roomId, userId, userName) {
  return request({
    url: '/game/room/join',
    method: 'post',
    params: { roomId, userId, userName }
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