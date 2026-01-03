<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <h2>用户注册</h2>
        <p>创建新账户</p>
      </div>

      <form @submit.prevent="handleRegister" class="register-form">
        <div class="form-group">
          <label for="username">用户名</label>
          <input
            type="text"
            id="username"
            v-model="form.username"
            placeholder="请输入用户名"
            required
            autocomplete="username"
          />
        </div>

        <div class="form-group">
          <label for="email">邮箱</label>
          <input
            type="email"
            id="email"
            v-model="form.email"
            placeholder="请输入邮箱"
            required
            autocomplete="email"
          />
        </div>

        <div class="form-group">
          <label for="password">密码</label>
          <input
            type="password"
            id="password"
            v-model="form.password"
            placeholder="请输入密码（至少6位）"
            required
            autocomplete="new-password"
            minlength="6"
          />
        </div>

        <div class="form-group">
          <label for="confirmPassword">确认密码</label>
          <input
            type="password"
            id="confirmPassword"
            v-model="form.confirmPassword"
            placeholder="请再次输入密码"
            required
            autocomplete="new-password"
            minlength="6"
          />
        </div>

        <div class="form-group">
            <label for="captcha">验证码</label>
            <div class="captcha-input-container">
              <input
                type="text"
                id="captcha"
                v-model="form.captcha"
                placeholder="请输入验证码"
                required
                autocomplete="off"
              />
              <button
                type="button"
                class="captcha-btn"
                :disabled="captchaDisabled"
                @click="sendCaptcha"
              >
                {{ captchaBtnText }}
              </button>
            </div>
          </div>

        <button type="submit" class="register-btn" :disabled="loading">
          <span v-if="loading">注册中...</span>
          <span v-else>注册</span>
        </button>

        <div class="divider">
          <span>已有账号？</span>
        </div>

        <button type="button" class="login-btn" @click="goToLogin">
          返回登录
        </button>
      </form>

      <div v-if="error" class="error-message">
        {{ error }}
      </div>

      <div v-if="success" class="success-message">
        {{ success }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
const router = useRouter()
const emit = defineEmits(['register-success', 'go-to-login'])

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  captcha: ''
})

const loading = ref(false)
const error = ref('')
const success = ref('')

const captchaDisabled = ref(false)
const captchaCountdown = ref(0)
const captchaBtnText = ref('获取验证码')

// 发送验证码方法
const sendCaptcha = async () => {
  if (!form.email) {
    error.value = '请先输入邮箱地址'
    return
  }

  // 邮箱格式验证
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(form.email)) {
    error.value = '请输入有效的邮箱地址'
    return
  }

  try {
    captchaDisabled.value = true
    await request.post('/user/send-code', {
      email: form.email
    })

    ElMessage.success('验证码已发送，请注意查收')

    // 开始倒计时
    captchaCountdown.value = 60
    const countdownTimer = setInterval(() => {
      captchaCountdown.value--
      captchaBtnText.value = `${captchaCountdown.value}秒后重发`

      if (captchaCountdown.value <= 0) {
        clearInterval(countdownTimer)
        captchaBtnText.value = '重新发送'
        captchaDisabled.value = false
      }
    }, 1000)

  } catch (err) {
    error.value = err.msg || '验证码发送失败，请稍后重试'
    captchaDisabled.value = false
  }
}

const validateForm = () => {
  error.value = ''
  success.value = ''

  if (!form.username.trim()) {
    error.value = '请输入用户名'
    return false
  }
  if (form.username.length < 3) {
    error.value = '用户名至少3个字符'
    return false
  }
  if (!form.email.trim()) {
    error.value = '请输入邮箱'
    return false
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(form.email)) {
    error.value = '请输入有效的邮箱地址'
    return false
  }
  if (!form.password.trim()) {
    error.value = '请输入密码'
    return false
  }
  if (form.password.length < 6) {
    error.value = '密码长度至少6位'
    return false
  }
  if (!form.confirmPassword.trim()) {
    error.value = '请再次输入密码'
    return false
  }
  if (form.password !== form.confirmPassword) {
    error.value = '两次输入的密码不一致'
    return false
  }
  if (!form.captcha.trim()) {
    error.value = '请输入验证码'
    return false
  }
  if (form.captcha.length !== 6) {  // 假设验证码是6位数字
    error.value = '验证码格式不正确'
    return false
  }
  return true
}

const handleRegister = async () => {
  if (!validateForm()) return

  loading.value = true

  try {
    const res = await request.post('/user/register?code=' + form.captcha, {
      username: form.username,
      email: form.email,
      password: form.password
    })

    success.value = '注册成功！即将跳转到登录页面...'
    ElMessage.success('注册成功')

    setTimeout(() => {
      router.push({ name: 'login' })
      emit('register-success')
    }, 3000)

  } catch (err) {
    error.value = err.msg || '注册失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  router.push({ name: 'login' })
  emit('go-to-login')
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  padding: 20px;
}

.register-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 400px;
  padding: 40px;
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.register-header h2 {
  color: #333;
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 8px;
}

.register-header p {
  color: #666;
  font-size: 14px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #555;
  font-weight: 500;
  font-size: 14px;
}

.form-group input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 16px;
  transition: all 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #4facfe;
  box-shadow: 0 0 0 3px rgba(79, 172, 254, 0.1);
}

.register-btn, .login-btn {
  width: 100%;
  padding: 14px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 15px;
}

.register-btn {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.register-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 10px 20px rgba(79, 172, 254, 0.3);
}

.register-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.login-btn {
  background: white;
  color: #4facfe;
  border: 2px solid #4facfe;
}

.login-btn:hover {
  background: rgba(79, 172, 254, 0.05);
}

.divider {
  display: flex;
  align-items: center;
  margin: 20px 0;
  color: #999;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #eee;
}

.divider span {
  padding: 0 15px;
  font-size: 14px;
}

.error-message {
  margin-top: 15px;
  padding: 12px;
  background: #fee;
  color: #c33;
  border-radius: 8px;
  text-align: center;
  font-size: 14px;
  animation: shake 0.5s;
}

.success-message {
  margin-top: 15px;
  padding: 12px;
  background: #e8f7e8;
  color: #2a7;
  border-radius: 8px;
  text-align: center;
  font-size: 14px;
}

.captcha-input-container {
  display: flex;
  gap: 10px;
}

.captcha-input-container input {
  flex: 1;
}

.captcha-btn {
  padding: 12px 16px;
  background: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 8px;
  color: #666;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  white-space: nowrap;
}

.captcha-btn:hover:not(:disabled) {
  background: #e8e8e8;
}

.captcha-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  10%, 30%, 50%, 70%, 90% { transform: translateX(-5px); }
  20%, 40%, 60%, 80% { transform: translateX(5px); }
}

@media (max-width: 480px) {
  .register-card {
    padding: 30px 20px;
    margin: 0 10px;
  }
}
</style>