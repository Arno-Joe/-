export const parseJwt = (token) => {
  try {
    if (!token) return { exp: 0, isValid: false }
    const pureToken = token.startsWith('Bearer ') ? token.substring(7) : token
    const payload = JSON.parse(atob(pureToken.split('.')[1]))
    const expTime = payload.exp * 1000
    return {
      exp: expTime,
      isValid: expTime > Date.now()
    }
  } catch (error) {
    return { exp: 0, isValid: false }
  }
}