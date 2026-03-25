<template>
  <div class="login-container">
    <!-- 左侧装饰背景 -->
    <div class="left-decoration"></div>
    
    <!-- 右侧装饰背景 -->
    <div class="right-decoration"></div>
    
    <!-- 主背景粒子效果 -->
    <div class="particles-bg">
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
    </div>
    
    <!-- 返回首页按钮 -->
    <router-link to="/" class="back-home">
      ← 返回首页
    </router-link>
    
    <div class="login-wrapper">
      <!-- 左侧品牌展示区域 -->
      <div class="brand-side">
        <div class="brand-content">
          <div class="logo">
            <div class="logo-icon">🎮</div>
            <h1>三角洲账号</h1>
            <h1>租赁平台</h1>
          </div>
          
          <div class="brand-features">
            <div class="feature">
              <div class="feature-icon">🔐</div>
              <div class="feature-text">
                <h3>安全可靠</h3>
                <p>多重加密保护，账号安全有保障</p>
              </div>
            </div>
            
            <div class="feature">
              <div class="feature-icon">⚡</div>
              <div class="feature-text">
                <h3>快速登录</h3>
                <p>一键登录，即刻体验游戏乐趣</p>
              </div>
            </div>
            
            <div class="feature">
              <div class="feature-icon">🎯</div>
              <div class="feature-text">
                <h3>优质账号</h3>
                <p>精选高等级账号，装备齐全</p>
              </div>
            </div>
          </div>
          
          <div class="testimonial">
            <p>"这个平台让我的游戏体验直接起飞！"</p>
            <span>—— 用户评价</span>
          </div>
        </div>
      </div>
      
      <!-- 右侧登录表单区域 -->
      <div class="form-side">
        <div class="form-box">
          <div class="form-header">
            <h2>欢迎回来</h2>
            <p>请登录您的账户</p>
          </div>
          
          <form @submit.prevent="handleLogin">
            <div class="form-group">
              <label for="username">
                <span class="label-icon">👤</span>
                用户名
              </label>
              <input 
                type="text" 
                id="username" 
                v-model="loginForm.username" 
                required
                placeholder="请输入用户名"
                :disabled="loading"
              />
              <div class="input-underline"></div>
            </div>
            
            <div class="form-group">
              <label for="password">
                <span class="label-icon">🔑</span>
                密码
              </label>
              <input 
                type="password" 
                id="password" 
                v-model="loginForm.password" 
                required
                placeholder="请输入密码"
                :disabled="loading"
              />
              <div class="input-underline"></div>
              <button 
                type="button" 
                class="show-password"
                @click="togglePassword('password')"
              >
                👁️
              </button>
            </div>
            
            <div class="form-group">
              <label for="phone">
                <span class="label-icon">📱</span>
                手机号
              </label>
              <input 
                type="tel" 
                id="phone" 
                v-model="loginForm.phone" 
                required
                placeholder="请输入手机号"
                :disabled="loading"
              />
              <div class="input-underline"></div>
            </div>
            
            <!-- 记住登录选项 -->
            <div class="form-options">
              <label class="remember-me">
                <input type="checkbox" v-model="rememberMe" />
                <span>记住我</span>
              </label>
            </div>
            
            <button 
              type="submit" 
              :disabled="loading" 
              class="login-btn"
            >
              <span v-if="loading" class="btn-loading"></span>
              <span v-else>{{ loading ? '登录中...' : '登录' }}</span>
            </button>
            
            
            <div class="form-footer">
              还没有账号？<router-link to="/register" class="register-link">立即注册</router-link>
            </div>
          </form>
        </div>
        
        <!-- 公告信息 -->
        <div class="notice-box">
          <div class="notice-icon">📢</div>
          <p>平台近期上线了 <strong>100+</strong> 个高等级账号，快来体验！</p>
        </div>
      </div>
    </div>
    
    <!-- 错误提示弹窗 -->
    <div v-if="errorMessage" class="error-toast" @click="errorMessage = ''">
      <div class="toast-content">
        <div class="toast-icon">❌</div>
        <div>{{ errorMessage }}</div>
      </div>
    </div>
    
    <!-- 成功提示弹窗 -->
    <div v-if="successMessage" class="success-toast">
      <div class="toast-content">
        <div class="toast-icon">✅</div>
        <div>{{ successMessage }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/account'

const router = useRouter()

const loginForm = ref({
  username: '',
  password: '',
  phone: ''
})

const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const rememberMe = ref(false)
const showPassword = ref(false)

// 从本地存储恢复记住的登录信息
onMounted(() => {
  const savedUsername = localStorage.getItem('rememberedUsername')
  if (savedUsername) {
    loginForm.value.username = savedUsername
    rememberMe.value = true
  }
})

const togglePassword = (fieldId) => {
  const input = document.getElementById(fieldId)
  if (input) {
    input.type = input.type === 'password' ? 'text' : 'password'
  }
}

const handleLogin = async () => {
  loading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    const response = await login({
      username: loginForm.value.username,
      password: loginForm.value.password,
      phone: loginForm.value.phone
    })
    
    if (response.success) {
      successMessage.value = response.message
      
      // 保存记住我选项
      if (rememberMe.value) {
        localStorage.setItem('rememberedUsername', loginForm.value.username)
      } else {
        localStorage.removeItem('rememberedUsername')
      }
      
      // 保存token
      localStorage.setItem('token', response.data.token)
      
      // 显示成功消息后跳转
      setTimeout(() => {
        router.push('/')
      }, 1500)
    }
  } catch (error) {
    errorMessage.value = error.message || '登录失败，请检查用户名、密码和手机号'
    
    // 自动隐藏错误消息
    setTimeout(() => {
      errorMessage.value = ''
    }, 3000)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, 
    #1a1d23 0%, 
    #2d3748 20%, 
    #4a5568 40%, 
    #2d3748 60%, 
    #1a1d23 80%, 
    #0f1117 100%);
  background-size: 400% 400%;
  animation: gradientBG 15s ease infinite;
  position: relative;
  overflow: hidden;
  padding: 2rem;
}

@keyframes gradientBG {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

/* 装饰背景 */
.left-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 35%;
  height: 100%;
  background: linear-gradient(45deg, 
    rgba(139, 115, 85, 0.1) 0%, 
    rgba(139, 115, 85, 0) 100%);
  clip-path: polygon(0 0, 100% 0, 0 100%);
  z-index: 0;
}

.right-decoration {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 40%;
  height: 60%;
  background: linear-gradient(45deg, 
    rgba(212, 175, 55, 0.1) 0%, 
    rgba(212, 175, 55, 0) 100%);
  clip-path: polygon(100% 0, 100% 100%, 0 100%);
  z-index: 0;
}

/* 粒子背景 */
.particles-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.particle {
  position: absolute;
  background: rgba(139, 115, 85, 0.2);
  border-radius: 50%;
  animation: float 20s infinite linear;
}

.particle:nth-child(1) {
  width: 20px;
  height: 20px;
  top: 10%;
  left: 20%;
  animation-delay: 0s;
}

.particle:nth-child(2) {
  width: 15px;
  height: 15px;
  top: 30%;
  right: 15%;
  animation-delay: 2s;
}

.particle:nth-child(3) {
  width: 25px;
  height: 25px;
  bottom: 20%;
  left: 10%;
  animation-delay: 4s;
}

.particle:nth-child(4) {
  width: 18px;
  height: 18px;
  top: 60%;
  right: 25%;
  animation-delay: 6s;
}

.particle:nth-child(5) {
  width: 12px;
  height: 12px;
  bottom: 40%;
  right: 40%;
  animation-delay: 8s;
}

.particle:nth-child(6) {
  width: 22px;
  height: 22px;
  top: 20%;
  left: 40%;
  animation-delay: 10s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  25% {
    transform: translateY(-20px) rotate(90deg);
  }
  50% {
    transform: translateY(0) rotate(180deg);
  }
  75% {
    transform: translateY(20px) rotate(270deg);
  }
}

/* 返回首页按钮 */
.back-home {
  position: absolute;
  top: 2rem;
  left: 2rem;
  color: #e8e6e3;
  text-decoration: none;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.8rem 1.5rem;
  background: rgba(40, 44, 52, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 4px;
  border: 1px solid rgba(139, 115, 85, 0.3);
  transition: all 0.3s;
  z-index: 10;
  text-transform: uppercase;
  letter-spacing: 1px;
  font-size: 0.9rem;
}

.back-home:hover {
  background: rgba(139, 115, 85, 0.2);
  transform: translateX(-5px);
  color: #d4af37;
  border-color: #d4af37;
}

/* 登录包装器 */
.login-wrapper {
  display: flex;
  max-width: 1200px;
  width: 100%;
  background: linear-gradient(135deg, 
    rgba(40, 44, 52, 0.9) 0%, 
    rgba(30, 34, 40, 0.9) 100%);
  backdrop-filter: blur(20px);
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.5);
  border: 1px solid rgba(139, 115, 85, 0.3);
  position: relative;
  z-index: 1;
}

/* 左侧品牌区域 */
.brand-side {
  flex: 1;
  background: linear-gradient(135deg, 
    rgba(30, 34, 40, 0.9) 0%, 
    rgba(20, 24, 28, 0.9) 100%);
  padding: 3rem;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  border-right: 1px solid rgba(139, 115, 85, 0.2);
}

.brand-side::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1000 1000'%3E%3Cpath d='M0,0 H1000 V1000 H0 Z' fill='none' stroke='%238b7355' stroke-width='2' stroke-opacity='0.1'/%3E%3C/svg%3E");
  background-size: 50px 50px;
  opacity: 0.3;
}

.brand-content {
  text-align: center;
  color: #e8e6e3;
  position: relative;
  z-index: 1;
}

.logo {
  margin-bottom: 3rem;
}

.logo-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  animation: bounce 2s infinite;
  text-shadow: 0 0 10px rgba(212, 175, 55, 0.5);
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.logo h1 {
  font-size: 2.5rem;
  margin: 0.5rem 0;
  color: #d4af37;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
  text-transform: uppercase;
  letter-spacing: 2px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}

.brand-features {
  margin: 3rem 0;
}

.feature {
  display: flex;
  align-items: center;
  margin: 1.5rem 0;
  text-align: left;
  gap: 1rem;
  padding: 1rem;
  background: rgba(20, 24, 28, 0.6);
  border-radius: 4px;
  border: 1px solid rgba(139, 115, 85, 0.2);
  transition: all 0.3s;
}

.feature:hover {
  border-color: #d4af37;
  transform: translateX(5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.feature-icon {
  font-size: 2rem;
  min-width: 50px;
  color: #d4af37;
}

.feature-text h3 {
  margin: 0;
  font-size: 1.2rem;
  font-weight: 600;
  color: #d4af37;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.feature-text p {
  margin: 0.3rem 0 0;
  color: #b0b0b0;
  font-size: 0.9rem;
  letter-spacing: 0.5px;
}

.testimonial {
  background: rgba(20, 24, 28, 0.6);
  backdrop-filter: blur(10px);
  padding: 1.5rem;
  border-radius: 4px;
  border: 1px solid rgba(139, 115, 85, 0.3);
  font-style: italic;
  margin-top: 3rem;
  position: relative;
}

.testimonial:before {
  content: '"';
  position: absolute;
  top: -10px;
  left: 20px;
  font-size: 4rem;
  color: rgba(212, 175, 55, 0.2);
  font-family: serif;
  line-height: 1;
}

.testimonial p {
  font-size: 1.1rem;
  margin: 0 0 0.5rem 0;
  color: #e8e6e3;
  font-weight: 500;
}

.testimonial span {
  color: #8b7355;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* 右侧表单区域 */
.form-side {
  flex: 1;
  background: rgba(30, 34, 40, 0.9);
  padding: 3rem;
  display: flex;
  flex-direction: column;
  justify-content: center;
  border-left: 1px solid rgba(139, 115, 85, 0.2);
}

.form-box {
  max-width: 400px;
  margin: 0 auto;
  width: 100%;
}

.form-header {
  text-align: center;
  margin-bottom: 3rem;
  position: relative;
  padding-bottom: 1.5rem;
}

.form-header:after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, #8b7355, #d4af37);
  border-radius: 1.5px;
}

.form-header h2 {
  font-size: 2.5rem;
  color: #d4af37;
  margin: 0 0 0.5rem 0;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
  text-transform: uppercase;
  letter-spacing: 2px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}

.form-header p {
  color: #b0b0b0;
  font-size: 1.1rem;
  margin: 0;
  letter-spacing: 0.5px;
}

/* 表单样式 */
.form-group {
  margin-bottom: 2rem;
  position: relative;
}

.form-group label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #e8e6e3;
  font-weight: 600;
  margin-bottom: 0.8rem;
  font-size: 0.95rem;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.label-icon {
  font-size: 1.1rem;
  color: #8b7355;
}

.form-group input {
  width: 100%;
  padding: 0.8rem 0;
  background: transparent;
  border: none;
  border-bottom: 2px solid rgba(100, 100, 100, 0.5);
  font-size: 1rem;
  color: #e8e6e3;
  transition: all 0.3s;
  letter-spacing: 0.5px;
}

.form-group input:focus {
  outline: none;
  border-bottom-color: #8b7355;
}

.form-group input:focus + .input-underline {
  width: 100%;
  background: linear-gradient(90deg, #8b7355, #d4af37);
}

.form-group input::placeholder {
  color: rgba(176, 176, 176, 0.5);
}

.input-underline {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background: #8b7355;
  transition: width 0.3s;
}

.show-password {
  position: absolute;
  right: 0;
  bottom: 0.8rem;
  background: none;
  border: none;
  color: rgba(100, 100, 100, 0.8);
  cursor: pointer;
  font-size: 1.1rem;
  padding: 0;
  transition: color 0.3s;
}

.show-password:hover {
  color: #d4af37;
}

/* 表单选项 */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 1.5rem 0 2.5rem;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #b0b0b0;
  cursor: pointer;
  font-size: 0.9rem;
  letter-spacing: 0.5px;
}

.remember-me input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: #8b7355;
}

.forgot-password {
  color: #8b7355;
  text-decoration: none;
  font-size: 0.9rem;
  transition: color 0.3s;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.forgot-password:hover {
  color: #d4af37;
  text-decoration: underline;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #8b7355 0%, #6b5b3b 100%);
  color: #1a1a1a;
  border: 1px solid #8b7355;
  border-radius: 4px;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 2rem;
  position: relative;
  overflow: hidden;
  text-transform: uppercase;
  letter-spacing: 2px;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 10px 20px rgba(139, 115, 85, 0.4);
  background: linear-gradient(135deg, #9c8363 0%, #7b6b4b 100%);
  border-color: #d4af37;
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.btn-loading {
  display: inline-block;
  width: 20px;
  height: 20px;
  border: 3px solid rgba(26, 26, 26, 0.3);
  border-top: 3px solid #1a1a1a;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 表单底部 */
.form-footer {
  text-align: center;
  color: #b0b0b0;
  font-size: 0.95rem;
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 1px solid rgba(100, 100, 100, 0.3);
  letter-spacing: 0.5px;
}

.register-link {
  color: #8b7355;
  text-decoration: none;
  font-weight: 600;
  margin-left: 0.5rem;
  transition: color 0.3s;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.register-link:hover {
  color: #d4af37;
  text-decoration: underline;
}

/* 公告信息 */
.notice-box {
  margin-top: 2rem;
  padding: 1rem;
  background: linear-gradient(135deg, 
    rgba(30, 34, 40, 0.9) 0%, 
    rgba(20, 24, 28, 0.9) 100%);
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 1rem;
  border: 1px solid rgba(139, 115, 85, 0.3);
  position: relative;
  overflow: hidden;
}

.notice-box:before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(180deg, #8b7355, #d4af37);
}

.notice-icon {
  font-size: 1.5rem;
  color: #d4af37;
}

.notice-box p {
  margin: 0;
  color: #e8e6e3;
  font-size: 0.9rem;
  flex: 1;
  letter-spacing: 0.5px;
}

.notice-box strong {
  color: #d4af37;
  font-weight: 700;
}

/* 提示弹窗 */
.error-toast,
.success-toast {
  position: fixed;
  top: 2rem;
  right: 2rem;
  background: rgba(30, 34, 40, 0.95);
  backdrop-filter: blur(10px);
  padding: 1rem 1.5rem;
  border-radius: 4px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.3);
  display: flex;
  align-items: center;
  gap: 1rem;
  animation: slideIn 0.3s ease-out;
  z-index: 1000;
  max-width: 300px;
  cursor: pointer;
  border-left: 4px solid;
}

.error-toast {
  border-left-color: #dc3545;
  background: linear-gradient(135deg, 
    rgba(40, 44, 52, 0.95) 0%, 
    rgba(30, 34, 40, 0.95) 100%);
  border: 1px solid rgba(220, 53, 69, 0.3);
}

.success-toast {
  border-left-color: #28a745;
  background: linear-gradient(135deg, 
    rgba(40, 44, 52, 0.95) 0%, 
    rgba(30, 34, 40, 0.95) 100%);
  border: 1px solid rgba(40, 167, 69, 0.3);
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

.toast-content {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.toast-icon {
  font-size: 1.2rem;
}

.error-toast .toast-content {
  color: #dc3545;
}

.success-toast .toast-content {
  color: #28a745;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .login-wrapper {
    flex-direction: column;
    max-width: 500px;
  }
  
  .brand-side {
    padding: 2rem;
    border-right: none;
    border-bottom: 1px solid rgba(139, 115, 85, 0.2);
  }
  
  .form-side {
    padding: 2rem;
    border-left: none;
  }
  
  .feature {
    flex-direction: column;
    text-align: center;
  }
  
  .social-buttons {
    flex-direction: column;
  }
}

@media (max-width: 576px) {
  .login-container {
    padding: 1rem;
  }
  
  .back-home {
    top: 1rem;
    left: 1rem;
    padding: 0.6rem 1rem;
    font-size: 0.9rem;
  }
  
  .brand-side,
  .form-side {
    padding: 1.5rem;
  }
  
  .form-header h2 {
    font-size: 2rem;
  }
  
  .logo h1 {
    font-size: 2rem;
  }
}
</style>