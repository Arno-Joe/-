export const parseJwt = (token) => {
  try {
    if (!token) return { exp: 0, isValid: false, payload: null, role: null }

    const pureToken = token.startsWith('Bearer ') ? token.substring(7) : token
    const payload = JSON.parse(atob(pureToken.split('.')[1]))
    const expTime = payload.exp * 1000
    return {
      exp: expTime,
      isValid: expTime > Date.now(),
      payload: payload,
      role: payload.role || payload.userRole,
      userId: payload.userId || payload.sub,
      username: payload.username
    }
  } catch (error) {
    return { exp: 0, isValid: false, payload: null, role: null }
  }
}
