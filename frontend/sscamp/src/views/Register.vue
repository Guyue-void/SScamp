import axios from 'axios'
<template>
  <div class="register-container">
    <!-- 渐变背景图层 -->
    <div class="bg-layer bg-layer-1"></div>
    <div class="bg-layer bg-layer-2"></div>
    
    <!-- 返回首页按钮 -->
    <router-link to="/" class="back-home">
      <span class="back-icon">←</span> 返回首页
    </router-link>
    
    <!-- 登录链接按钮 -->
    <router-link to="/login" class="back-home login-link">
      已有账号？立即登录 <span class="arrow">→</span>
    </router-link>
    
    <!-- 动态装饰元素 -->
    <div class="decorations">
      <div v-for="i in 12" :key="i" class="decoration" :style="getDecorationStyle(i)"></div>
    </div>
    
    <div class="register-wrapper">
      <!-- 左侧品牌展示区域 -->
      <div class="brand-side">
        <div class="brand-overlay"></div>
        <div class="brand-content">
          <div class="logo">
            <div class="logo-icon">🎮</div>
            <h1>三角洲账号</h1>
            <h2>租赁平台</h2>
            <p class="slogan">专业的游戏账号租赁社区</p>
          </div>
          
          <div class="brand-stats">
            <div class="stat-item">
              <div class="stat-number">10,000+</div>
              <div class="stat-label">优质账号</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">99.8%</div>
              <div class="stat-label">安全交易</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">24h</div>
              <div class="stat-label">实时客服</div>
            </div>
          </div>
          
          <div class="brand-features">
            <div class="feature-card" v-for="feature in features" :key="feature.id">
              <div class="feature-icon">{{ feature.icon }}</div>
              <div class="feature-content">
                <h3>{{ feature.title }}</h3>
                <p>{{ feature.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧注册表单区域 -->
      <div class="form-side">
        <div class="form-box">
          <div class="form-header">
            <div class="header-decoration"></div>
            <h2>加入三角洲</h2>
            <p>开启您的租赁之旅</p>
            <div class="progress-indicator">
              <div class="progress-step active">1</div>
              <div class="progress-step">2</div>
              <div class="progress-step">3</div>
            </div>
          </div>
          
          <!-- 注册表单 -->
          <form @submit.prevent="handleRegister">
            <!-- 用户名 -->
            <div class="form-group">
              <label for="username">
                <span class="label-icon">👤</span>
                用户名
              </label>
              <input 
                type="text" 
                id="username" 
                v-model="registerForm.username" 
                required
                placeholder="请输入用户名（3-20位字符）"
                :disabled="loading"
                @input="validateUsername"
              />
              <div class="input-underline"></div>
              <div v-if="usernameError" class="error-hint animate-error">
                ❌ {{ usernameError }}
              </div>
              <div v-if="!usernameError && registerForm.username.length > 0" class="success-hint animate-success">
                ✅ 用户名格式正确
              </div>
            </div>
            
            <!-- 密码 -->
            <div class="form-group">
              <label for="password">
                <span class="label-icon">🔐</span>
                密码
              </label>
              <input 
                :type="showPassword ? 'text' : 'password'" 
                id="password" 
                v-model="registerForm.password" 
                required
                placeholder="请输入密码（至少6位，包含数字和字母）"
                :disabled="loading"
                @input="validatePassword"
              />
              <div class="input-underline"></div>
              <button 
                type="button" 
                class="show-password"
                @click="togglePassword"
              >
                {{ showPassword ? '🙈' : '👁️' }}
              </button>
              
              <!-- 密码强度指示器 -->
              <div v-if="registerForm.password.length > 0" class="password-strength">
                <div class="strength-label">密码强度：</div>
                <div class="strength-meter">
                  <div 
                    class="strength-bar" 
                    :class="[
                      'strength-' + passwordStrength.level,
                      { 'active': passwordStrength.level >= 1 }
                    ]"
                  ></div>
                  <div 
                    class="strength-bar" 
                    :class="[
                      'strength-' + passwordStrength.level,
                      { 'active': passwordStrength.level >= 2 }
                    ]"
                  ></div>
                  <div 
                    class="strength-bar" 
                    :class="[
                      'strength-' + passwordStrength.level,
                      { 'active': passwordStrength.level >= 3 }
                    ]"
                  ></div>
                </div>
                <div class="strength-text" :class="'strength-' + passwordStrength.level">
                  {{ passwordStrength.text }}
                </div>
              </div>
              
              <!-- 密码规则检查 -->
              <div v-if="registerForm.password.length > 0" class="password-rules">
                <div class="rule-item" :class="{ 'valid': passwordRules.length }">
                  <span class="rule-icon">{{ passwordRules.length ? '✓' : '○' }}</span>
                  至少6位
                </div>
                <div class="rule-item" :class="{ 'valid': passwordRules.letter }">
                  <span class="rule-icon">{{ passwordRules.letter ? '✓' : '○' }}</span>
                  包含字母
                </div>
                <div class="rule-item" :class="{ 'valid': passwordRules.number }">
                  <span class="rule-icon">{{ passwordRules.number ? '✓' : '○' }}</span>
                  包含数字
                </div>
              </div>
            </div>
            
            <!-- 确认密码 -->
            <div class="form-group">
              <label for="confirmPassword">
                <span class="label-icon">✅</span>
                确认密码
              </label>
              <input 
                :type="showConfirmPassword ? 'text' : 'password'" 
                id="confirmPassword" 
                v-model="registerForm.confirmPassword" 
                required
                placeholder="请再次输入密码"
                :disabled="loading"
                @input="validateConfirmPassword"
              />
              <div class="input-underline"></div>
              <button 
                type="button" 
                class="show-password"
                @click="toggleConfirmPassword"
              >
                {{ showConfirmPassword ? '🙈' : '👁️' }}
              </button>
              <div v-if="confirmPasswordError" class="error-hint animate-error">
                ❌ {{ confirmPasswordError }}
              </div>
              <div v-if="!confirmPasswordError && registerForm.confirmPassword.length > 0 && registerForm.password === registerForm.confirmPassword" 
                   class="success-hint animate-success">
                ✅ 密码一致
              </div>
            </div>
            
            <!-- 手机号 -->
            <div class="form-group">
              <label for="phone">
                <span class="label-icon">📱</span>
                手机号
              </label>
              <input 
                type="tel" 
                id="phone" 
                v-model="registerForm.phone" 
                required
                placeholder="请输入11位手机号"
                :disabled="loading"
                @input="validatePhone"
              />
              <div class="input-underline"></div>
              <div v-if="phoneError" class="error-hint animate-error">
                ❌ {{ phoneError }}
              </div>
              <div v-if="!phoneError && registerForm.phone.length === 11 && /^1[3-9]\d{9}$/.test(registerForm.phone)" 
                   class="success-hint animate-success">
                ✅ 手机号格式正确
              </div>
            </div>
            
            <!-- 用户协议 -->
            <div class="form-options">
              <label class="agree-terms">
                <div class="checkbox-wrapper">
                  <input type="checkbox" v-model="agreeTerms" required />
                  <span class="checkmark"></span>
                </div>
                <span class="terms-text">
                  我已阅读并同意 
                  <a href="#" class="terms-link">《用户协议》</a> 
                  和 
                  <a href="#" class="terms-link">《隐私政策》</a>
                </span>
              </label>
            </div>
            
            <!-- 注册按钮 -->
            <button 
              type="submit" 
              :disabled="loading || !agreeTerms || hasErrors" 
              class="register-btn"
              :class="{ 
                'disabled': !agreeTerms || hasErrors,
                'pulse': !loading && agreeTerms && !hasErrors
              }"
            >
              <span v-if="loading" class="btn-loading"></span>
              <span v-else>
                <span class="btn-icon">🚀</span>
                {{ loading ? '注册中...' : '立即注册' }}
              </span>
            </button>
            
            <!-- 登录引导 -->
            <div class="form-footer">
              已有账户？<router-link to="/login" class="login-link">立即登录</router-link>
            </div>
          </form>
        </div>
        
        <!-- 注册奖励公告 -->
        <div class="notice-box">
          <div class="notice-icon">🎁</div>
          <div class="notice-content">
            <h3>新用户专享福利</h3>
            <p>注册即送 <strong>¥50</strong> 租赁优惠券 + 3天免费体验！</p>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 错误提示弹窗 -->
    <transition name="slide-fade">
      <div v-if="errorMessage" class="error-toast" @click="errorMessage = ''">
        <div class="toast-content">
          <div class="toast-icon">❌</div>
          <div class="toast-message">{{ errorMessage }}</div>
        </div>
      </div>
    </transition>
    
    <!-- 成功提示弹窗 -->
    <transition name="slide-fade">
      <div v-if="successMessage" class="success-toast">
        <div class="toast-content">
          <div class="toast-icon">✅</div>
          <div class="toast-message">{{ successMessage }}</div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
const router = useRouter()

// 表单数据
const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: '',
  phone: ''
})

// 左侧功能列表
const features = ref([
  { id: 1, icon: '✨', title: '快速注册', description: '30秒完成注册，即刻开始租赁' },
  { id: 2, icon: '🛡️', title: '安全保障', description: '银行级加密，保护您的信息安全' },
  { id: 3, icon: '💰', title: '即刻收益', description: '注册即可出租账号获得收益' }
])

// 状态管理
const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const agreeTerms = ref(false)

// 表单验证
const usernameError = ref('')
const passwordError = ref('')
const confirmPasswordError = ref('')
const phoneError = ref('')

// 密码规则检查
const passwordRules = reactive({
  length: false,
  letter: false,
  number: false
})

// 密码强度计算
const passwordStrength = computed(() => {
  const password = registerForm.value.password
  if (!password) return { level: 0, text: '' }
  
  let score = 0
  let level = 0
  let text = ''
  
  // 长度检查
  if (password.length >= 6) score++
  if (password.length >= 8) score++
  if (password.length >= 12) score++
  
  // 包含字母
  if (/[a-zA-Z]/.test(password)) score++
  
  // 包含数字
  if (/\d/.test(password)) score++
  
  // 包含特殊字符
  if (/[!@#$%^&*(),.?":{}|<>]/.test(password)) score++
  
  // 判断强度级别
  if (score <= 2) {
    level = 1
    text = '弱'
  } else if (score <= 4) {
    level = 2
    text = '中'
  } else {
    level = 3
    text = '强'
  }
  
  return { level, text }
})

// 计算属性：检查是否有验证错误
const hasErrors = computed(() => {
  return !!usernameError.value || !!passwordError.value || 
         !!confirmPasswordError.value || !!phoneError.value
})

// 验证用户名
const validateUsername = () => {
  const username = registerForm.value.username
  if (!username) {
    usernameError.value = '用户名不能为空'
  } else if (username.length < 3) {
    usernameError.value = '用户名至少3个字符'
  } else if (username.length > 20) {
    usernameError.value = '用户名不能超过20个字符'
  } else if (!/^[a-zA-Z0-9_\u4e00-\u9fa5]+$/.test(username)) {
    usernameError.value = '只能包含中文、英文、数字和下划线'
  } else {
    usernameError.value = ''
  }
}

// 验证密码
const validatePassword = () => {
  const password = registerForm.value.password
  
  // 更新密码规则状态
  passwordRules.length = password.length >= 6
  passwordRules.letter = /[a-zA-Z]/.test(password)
  passwordRules.number = /\d/.test(password)
  
  if (!password) {
    passwordError.value = '密码不能为空'
  } else if (password.length < 6) {
    passwordError.value = '密码至少6个字符'
  } else if (password.length > 20) {
    passwordError.value = '密码不能超过20个字符'
  } else if (!/[a-zA-Z]/.test(password) || !/\d/.test(password)) {
    passwordError.value = '密码必须包含字母和数字'
  } else {
    passwordError.value = ''
  }
  
  // 同时验证确认密码
  validateConfirmPassword()
}

// 验证确认密码
const validateConfirmPassword = () => {
  const password = registerForm.value.password
  const confirm = registerForm.value.confirmPassword
  
  if (!confirm) {
    confirmPasswordError.value = '请确认密码'
  } else if (password !== confirm) {
    confirmPasswordError.value = '两次输入的密码不一致'
  } else {
    confirmPasswordError.value = ''
  }
}

// 验证手机号
const validatePhone = () => {
  const phone = registerForm.value.phone
  if (!phone) {
    phoneError.value = '手机号不能为空'
  } else if (!/^1[3-9]\d{9}$/.test(phone)) {
    phoneError.value = '请输入正确的11位手机号'
  } else {
    phoneError.value = ''
  }
}

// 切换密码显示
const togglePassword = () => {
  showPassword.value = !showPassword.value
}

const toggleConfirmPassword = () => {
  showConfirmPassword.value = !showConfirmPassword.value
}

// 生成装饰元素样式
const getDecorationStyle = (index) => {
  const size = 5 + Math.random() * 10
  const x = Math.random() * 100
  const y = Math.random() * 100
  const delay = index * 0.2
  const duration = 3 + Math.random() * 4
  
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${x}%`,
    top: `${y}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`
  }
}


// 模拟API调用
// 处理注册提交
const handleRegister = async () => {
  // 验证所有字段
  validateUsername()
  validatePassword()
  validateConfirmPassword()
  validatePhone()
  
  if (hasErrors.value) {
    errorMessage.value = '请修正表单中的错误'
    setTimeout(() => { errorMessage.value = '' }, 3000)
    return
  }
  
  if (!agreeTerms.value) {
    errorMessage.value = '请阅读并同意用户协议'
    setTimeout(() => { errorMessage.value = '' }, 3000)
    return
  }
  
  loading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  
  try {
    // ✅ 修复点：使用真实的Axios请求调用后端接口
    const response = await axios.post('http://localhost:8080/api/account/register', {
      username: registerForm.value.username,
      password: registerForm.value.password,
      confirmPassword: registerForm.value.confirmPassword,
      phone: registerForm.value.phone
    })
    
    // 注意：这里直接使用response.data，因为Axios会自动解析JSON
    if (response.data.success) {
      successMessage.value = response.data.message || '注册成功！'
      
      // 3秒后跳转到登录页
      setTimeout(() => {
        router.push('/login')
      }, 3000)
    } else {
      errorMessage.value = response.data.message || '注册失败'
    }
  } catch (error) {
    console.error('注册失败:', error)
    // 从错误响应中提取消息，或使用默认消息
    errorMessage.value = error.response?.data?.message || error.message || '网络错误，请稍后重试'
    
    // 自动隐藏错误消息
    setTimeout(() => {
      errorMessage.value = ''
    }, 5000)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* 基础容器 */
.register-container {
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
  font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif;
}

@keyframes gradientBG {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

/* 背景图片层 - 新增军事背景图片 */
.register-bg-image {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-image: url('../assets/images/Home.jpg'); /* 这里设置军事背景图片路径 */
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-attachment: fixed;
  z-index: -1;
  opacity: 0.3; /* 设置透明度，让内容更清晰 */
  filter: grayscale(0.2) contrast(1.1) brightness(0.9);
}

/* 渐变背景图层 */
.bg-layer {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 0;
  animation: gradientShift 20s ease infinite;
}

.bg-layer-1 {
  background: linear-gradient(135deg, 
    rgba(30, 34, 40, 0.8) 0%, 
    rgba(20, 24, 28, 0.8) 25%, 
    rgba(40, 44, 52, 0.8) 50%, 
    rgba(30, 34, 40, 0.8) 75%, 
    rgba(20, 24, 28, 0.8) 100%);
  filter: blur(20px);
}

.bg-layer-2 {
  background: radial-gradient(circle at 20% 50%, 
    rgba(139, 115, 85, 0.2) 0%, 
    transparent 50%);
  animation-delay: 5s;
}

@keyframes gradientShift {
  0%, 100% { transform: scale(1) rotate(0deg); }
  25% { transform: scale(1.1) rotate(1deg); }
  50% { transform: scale(1) rotate(0deg); }
  75% { transform: scale(1.1) rotate(-1deg); }
}

/* 装饰元素 - 军事风格 */
.decorations {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 1;
}

.decoration {
  position: absolute;
  background: rgba(139, 115, 85, 0.1);
  border-radius: 50%;
  animation: floatDecoration infinite ease-in-out;
  pointer-events: none;
  border: 1px solid rgba(212, 175, 55, 0.1);
}

@keyframes floatDecoration {
  0%, 100% { 
    transform: translateY(0) scale(1); 
    opacity: 0.3;
  }
  50% { 
    transform: translateY(-20px) scale(1.1); 
    opacity: 0.6;
  }
}

/* 导航按钮 - 军事风格 */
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
  font-size: 0.95rem;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.back-home:hover {
  background: rgba(139, 115, 85, 0.2);
  transform: translateX(-5px);
  color: #d4af37;
  border-color: #d4af37;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
}

.back-icon {
  font-size: 1.2rem;
  transition: transform 0.3s;
  color: #d4af37;
}

.back-home:hover .back-icon {
  transform: translateX(-3px);
}

.login-link {
  left: auto;
  right: 2rem;
  background: linear-gradient(135deg, 
    rgba(139, 115, 85, 0.9) 0%, 
    rgba(107, 91, 59, 0.9) 100%);
  border: 1px solid rgba(212, 175, 55, 0.3);
}

.login-link:hover {
  background: linear-gradient(135deg, 
    rgba(156, 131, 99, 0.9) 0%, 
    rgba(123, 107, 75, 0.9) 100%);
  transform: translateX(5px);
  border-color: #d4af37;
}

.arrow {
  font-size: 1.2rem;
  transition: transform 0.3s;
  color: #d4af37;
}

.login-link:hover .arrow {
  transform: translateX(3px);
}

/* 注册包装器 - 军事风格 */
.register-wrapper {
  display: flex;
  max-width: 1200px;
  width: 100%;
  background: linear-gradient(135deg, 
    rgba(40, 44, 52, 0.9) 0%, 
    rgba(30, 34, 40, 0.9) 100%);
  backdrop-filter: blur(20px);
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  border: 1px solid rgba(139, 115, 85, 0.3);
  position: relative;
  z-index: 2;
  animation: fadeIn 0.8s ease-out;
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

/* 左侧品牌区域 - 军事风格 */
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

.brand-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='200' height='200' viewBox='0 0 200 200'%3E%3Cpath fill='rgba(139,115,85,0.05)' d='M0,0 H200 V200 H0 Z'/%3E%3C/svg%3E");
  opacity: 0.5;
  animation: moveOverlay 20s linear infinite;
}

@keyframes moveOverlay {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

.brand-content {
  text-align: center;
  color: #e8e6e3;
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 400px;
}

.logo {
  margin-bottom: 3rem;
  animation: slideInLeft 0.8s ease-out;
}

.logo-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  display: inline-block;
  animation: bounce 2s infinite;
  filter: drop-shadow(0 5px 15px rgba(0,0,0,0.3));
  text-shadow: 0 0 10px rgba(212, 175, 55, 0.5);
}

.logo h1 {
  font-size: 2.5rem;
  margin: 0.5rem 0;
  color: #d4af37;
  font-weight: 700;
  letter-spacing: 1px;
  text-transform: uppercase;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}

.logo h2 {
  font-size: 1.8rem;
  color: rgba(212, 175, 55, 0.8);
  font-weight: 600;
  margin: 0.5rem 0 1rem 0;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
  text-transform: uppercase;
  letter-spacing: 2px;
}

.slogan {
  font-size: 1rem;
  color: rgba(176, 176, 176, 0.7);
  font-weight: 300;
  letter-spacing: 2px;
  text-transform: uppercase;
  margin-top: 1rem;
}

/* 品牌统计 - 军事风格 */
.brand-stats {
  display: flex;
  justify-content: space-between;
  margin: 3rem 0;
  padding: 2rem 0;
  border-top: 1px solid rgba(139, 115, 85, 0.1);
  border-bottom: 1px solid rgba(139, 115, 85, 0.1);
  animation: slideInLeft 0.8s ease-out 0.2s both;
}

.stat-item {
  flex: 1;
  text-align: center;
  padding: 0 1rem;
}

.stat-number {
  font-size: 1.8rem;
  font-weight: 700;
  color: #d4af37;
  margin-bottom: 0.5rem;
  text-shadow: 0 0 10px rgba(212, 175, 55, 0.5);
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
}

.stat-label {
  font-size: 0.9rem;
  color: rgba(176, 176, 176, 0.8);
  font-weight: 300;
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* 功能卡片 - 军事风格 */
.brand-features {
  animation: slideInLeft 0.8s ease-out 0.4s both;
}

.feature-card {
  display: flex;
  align-items: center;
  margin: 1.5rem 0;
  text-align: left;
  gap: 1.5rem;
  padding: 1.5rem;
  background: rgba(20, 24, 28, 0.6);
  border-radius: 4px;
  border: 1px solid rgba(139, 115, 85, 0.2);
  transition: all 0.3s;
  cursor: pointer;
}

.feature-card:hover {
  background: rgba(139, 115, 85, 0.1);
  transform: translateX(10px);
  border-color: #d4af37;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
}

.feature-icon {
  font-size: 2.2rem;
  min-width: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(139, 115, 85, 0.1);
  width: 60px;
  height: 60px;
  border-radius: 4px;
  transition: all 0.3s;
  color: #d4af37;
  border: 1px solid rgba(212, 175, 55, 0.2);
}

.feature-card:hover .feature-icon {
  transform: scale(1.1) rotate(5deg);
  background: rgba(212, 175, 55, 0.1);
  border-color: #d4af37;
  box-shadow: 0 0 10px rgba(212, 175, 55, 0.3);
}

.feature-content h3 {
  margin: 0;
  font-size: 1.2rem;
  font-weight: 600;
  color: #d4af37;
  margin-bottom: 0.5rem;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.feature-content p {
  margin: 0;
  color: rgba(176, 176, 176, 0.8);
  font-size: 0.9rem;
  line-height: 1.5;
  letter-spacing: 0.5px;
}

/* 右侧表单区域 - 军事风格 */
.form-side {
  flex: 1;
  background: rgba(30, 34, 40, 0.9);
  padding: 3rem;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  animation: slideInRight 0.8s ease-out;
  border-left: 1px solid rgba(139, 115, 85, 0.2);
}

@keyframes slideInLeft {
  from { 
    opacity: 0; 
    transform: translateX(-30px); 
  }
  to { 
    opacity: 1; 
    transform: translateX(0); 
  }
}

@keyframes slideInRight {
  from { 
    opacity: 0; 
    transform: translateX(30px); 
  }
  to { 
    opacity: 1; 
    transform: translateX(0); 
  }
}

.form-box {
  max-width: 400px;
  margin: 0 auto;
  width: 100%;
}

/* 表单头部 - 军事风格 */
.form-header {
  text-align: center;
  margin-bottom: 3rem;
  position: relative;
  padding-bottom: 2rem;
}

.form-header:after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 100px;
  height: 3px;
  background: linear-gradient(90deg, #8b7355, #d4af37);
  border-radius: 1.5px;
}

.form-header h2 {
  font-size: 2.5rem;
  color: #d4af37;
  margin: 0 0 0.5rem 0;
  font-weight: 700;
  letter-spacing: 2px;
  text-transform: uppercase;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}

.form-header p {
  color: #b0b0b0;
  font-size: 1.1rem;
  margin: 0 0 2rem 0;
  font-weight: 300;
  letter-spacing: 0.5px;
}

.progress-indicator {
  display: flex;
  justify-content: center;
  gap: 1rem;
  margin-top: 1.5rem;
}

.progress-step {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(100, 100, 100, 0.5);
  border: 1px solid rgba(139, 115, 85, 0.3);
  transition: all 0.3s;
}

.progress-step.active {
  background: #8b7355;
  border-color: #d4af37;
  transform: scale(1.3);
  box-shadow: 0 0 10px rgba(139, 115, 85, 0.5);
}

/* 表单样式 - 军事风格 */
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
  font-size: 1.2rem;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  color: #8b7355;
}

.form-group input {
  width: 100%;
  padding: 1rem 0;
  background: transparent;
  border: none;
  border-bottom: 2px solid rgba(100, 100, 100, 0.5);
  font-size: 1rem;
  color: #e8e6e3;
  transition: all 0.3s;
  font-weight: 400;
  letter-spacing: 0.5px;
}

.form-group input:focus {
  outline: none;
  border-bottom-color: #8b7355;
  padding-left: 0.5rem;
}

.form-group input:focus + .input-underline {
  width: 100%;
  background: linear-gradient(90deg, #8b7355, #d4af37);
  box-shadow: 0 0 10px rgba(139, 115, 85, 0.3);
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
  border-radius: 1px;
}

.show-password {
  position: absolute;
  right: 0;
  bottom: 1rem;
  background: none;
  border: none;
  color: rgba(100, 100, 100, 0.8);
  cursor: pointer;
  font-size: 1.2rem;
  padding: 0.5rem;
  transition: all 0.3s;
  border-radius: 5px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(20, 24, 28, 0.5);
  border: 1px solid rgba(100, 100, 100, 0.3);
}

.show-password:hover {
  color: #d4af37;
  background: rgba(139, 115, 85, 0.2);
  transform: scale(1.1);
  border-color: #d4af37;
}

/* 提示信息 - 军事风格 */
.error-hint {
  color: #e74c3c;
  font-size: 0.85rem;
  margin-top: 0.5rem;
  display: flex;
  align-items: center;
  gap: 0.3rem;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.success-hint {
  color: #27ae60;
  font-size: 0.85rem;
  margin-top: 0.5rem;
  display: flex;
  align-items: center;
  gap: 0.3rem;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.animate-error {
  animation: shake 0.3s ease;
}

.animate-success {
  animation: pop 0.3s ease;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  20%, 60% { transform: translateX(-3px); }
  40%, 80% { transform: translateX(3px); }
}

@keyframes pop {
  0% { transform: scale(0.8); opacity: 0; }
  100% { transform: scale(1); opacity: 1; }
}

/* 密码强度指示器 - 军事风格 */
.password-strength {
  margin-top: 1rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.strength-label {
  font-size: 0.9rem;
  color: #b0b0b0;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.strength-meter {
  display: flex;
  gap: 4px;
  flex: 1;
  max-width: 100px;
  background: rgba(20, 24, 28, 0.5);
  border-radius: 3px;
  padding: 2px;
  border: 1px solid rgba(100, 100, 100, 0.3);
}

.strength-bar {
  flex: 1;
  height: 6px;
  background: rgba(20, 24, 28, 0.5);
  border-radius: 3px;
  transition: all 0.3s;
  transform: scaleY(0.8);
  border: 1px solid transparent;
}

.strength-bar.active {
  transform: scaleY(1);
  border-color: rgba(212, 175, 55, 0.3);
}

.strength-bar.strength-1.active {
  background: #e74c3c;
  box-shadow: 0 0 5px rgba(231, 76, 60, 0.5);
}

.strength-bar.strength-2.active {
  background: #f39c12;
  box-shadow: 0 0 5px rgba(243, 156, 18, 0.5);
}

.strength-bar.strength-3.active {
  background: #27ae60;
  box-shadow: 0 0 5px rgba(39, 174, 96, 0.5);
}

.strength-text {
  font-size: 0.9rem;
  font-weight: 600;
  min-width: 30px;
  text-align: center;
  border-radius: 10px;
  padding: 2px 8px;
  text-transform: uppercase;
  letter-spacing: 1px;
  border: 1px solid;
}

.strength-text.strength-1 {
  color: #e74c3c;
  background: rgba(231, 76, 60, 0.1);
  border-color: rgba(231, 76, 60, 0.3);
}

.strength-text.strength-2 {
  color: #f39c12;
  background: rgba(243, 156, 18, 0.1);
  border-color: rgba(243, 156, 18, 0.3);
}

.strength-text.strength-3 {
  color: #27ae60;
  background: rgba(39, 174, 96, 0.1);
  border-color: rgba(39, 174, 96, 0.3);
}

/* 密码规则检查 - 军事风格 */
.password-rules {
  display: flex;
  gap: 1.5rem;
  margin-top: 1rem;
  flex-wrap: wrap;
}

.rule-item {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  font-size: 0.85rem;
  color: #999;
  transition: all 0.3s;
  padding: 4px 8px;
  background: rgba(20, 24, 28, 0.5);
  border-radius: 4px;
  border: 1px solid rgba(100, 100, 100, 0.3);
}

.rule-item.valid {
  color: #27ae60;
  background: rgba(39, 174, 96, 0.1);
  border-color: rgba(39, 174, 96, 0.3);
}

.rule-icon {
  font-size: 0.9rem;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
  font-weight: bold;
}

.rule-item.valid .rule-icon {
  animation: pop 0.3s ease;
}

/* 用户协议 - 军事风格 */
.form-options {
  margin: 2rem 0 2.5rem;
}

.agree-terms {
  display: flex;
  align-items: flex-start;
  gap: 0.8rem;
  color: #b0b0b0;
  cursor: pointer;
  font-size: 0.9rem;
  line-height: 1.4;
  user-select: none;
  letter-spacing: 0.5px;
}

.checkbox-wrapper {
  position: relative;
  width: 20px;
  height: 20px;
  flex-shrink: 0;
  margin-top: 2px;
}

.agree-terms input[type="checkbox"] {
  position: absolute;
  opacity: 0;
  width: 100%;
  height: 100%;
  cursor: pointer;
  z-index: 2;
}

.checkmark {
  position: absolute;
  top: 0;
  left: 0;
  width: 20px;
  height: 20px;
  background: rgba(20, 24, 28, 0.5);
  border: 2px solid rgba(139, 115, 85, 0.5);
  border-radius: 4px;
  transition: all 0.3s;
  cursor: pointer;
  z-index: 1;
}

.agree-terms input[type="checkbox"]:checked + .checkmark {
  background: linear-gradient(135deg, #8b7355, #6b5b3b);
  border-color: #d4af37;
  box-shadow: 0 0 10px rgba(139, 115, 85, 0.5);
}

.checkmark:after {
  content: "✓";
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #1a1a1a;
  font-size: 0.8rem;
  opacity: 0;
  transition: opacity 0.3s;
  font-weight: bold;
}

.agree-terms input[type="checkbox"]:checked + .checkmark:after {
  opacity: 1;
}

.terms-text {
  flex: 1;
  line-height: 1.5;
}

.terms-link {
  color: #8b7355;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s;
  position: relative;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-bottom: 1px solid transparent;
}

.terms-link:hover {
  color: #d4af37;
  border-bottom: 1px solid #d4af37;
}

/* 注册按钮 - 军事风格 */
.register-btn {
  width: 100%;
  padding: 1.2rem;
  background: linear-gradient(135deg, #8b7355 0%, #6b5b3b 100%);
  color: #1a1a1a;
  border: 1px solid #8b7355;
  border-radius: 4px;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
  margin: 2rem 0 2.5rem 0;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  letter-spacing: 2px;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
  text-transform: uppercase;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.3);
}

.register-btn:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 15px 30px rgba(139, 115, 85, 0.4);
  background: linear-gradient(135deg, #9c8363 0%, #7b6b4b 100%);
  border-color: #d4af37;
}

.register-btn:disabled,
.register-btn.disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
  background: linear-gradient(135deg, #4a5568, #2d3748);
  border-color: #556;
}

.register-btn.pulse {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { 
    box-shadow: 0 10px 20px rgba(139, 115, 85, 0.3); 
  }
  50% { 
    box-shadow: 0 10px 30px rgba(139, 115, 85, 0.5); 
  }
}

.btn-icon {
  font-size: 1.2rem;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  animation: rocket 1s ease infinite;
}

@keyframes rocket {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-3px); }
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

/* 表单底部 - 军事风格 */
.form-footer {
  text-align: center;
  color: #b0b0b0;
  font-size: 0.95rem;
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 1px solid rgba(100, 100, 100, 0.3);
  font-weight: 300;
  letter-spacing: 0.5px;
}

.form-footer .login-link {
  color: #8b7355;
  text-decoration: none;
  font-weight: 600;
  margin-left: 0.3rem;
  transition: all 0.3s;
  position: relative;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  text-transform: uppercase;
  letter-spacing: 1px;
  border-bottom: 1px solid transparent;
}

.form-footer .login-link:hover {
  color: #d4af37;
  background: rgba(139, 115, 85, 0.1);
  border-bottom: 1px solid #d4af37;
}

/* 注册奖励公告 - 军事风格 */
.notice-box {
  margin-top: 2rem;
  padding: 1.5rem;
  background: linear-gradient(135deg, 
    rgba(30, 34, 40, 0.9) 0%, 
    rgba(20, 24, 28, 0.9) 100%);
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 1.5rem;
  animation: slideInRight 0.8s ease-out 0.3s both;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.3);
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
  border-radius: 4px 0 0 4px;
}

.notice-icon {
  font-size: 2.5rem;
  z-index: 1;
  filter: drop-shadow(0 5px 10px rgba(0,0,0,0.2));
  animation: bounce 2s infinite;
  color: #d4af37;
}

.notice-content {
  flex: 1;
  z-index: 1;
}

.notice-content h3 {
  margin: 0 0 0.5rem 0;
  color: #d4af37;
  font-size: 1.2rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.notice-content p {
  margin: 0;
  color: #e8e6e3;
  font-size: 1rem;
  opacity: 0.9;
  line-height: 1.4;
  letter-spacing: 0.5px;
}

.notice-box strong {
  color: #d4af37;
  font-weight: 800;
  font-size: 1.2rem;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
  animation: pulse 2s infinite;
}

/* 提示弹窗 - 军事风格 */
.error-toast,
.success-toast {
  position: fixed;
  top: 2rem;
  right: 2rem;
  padding: 1.2rem 1.8rem;
  border-radius: 4px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.3);
  display: flex;
  align-items: center;
  gap: 1rem;
  z-index: 1000;
  max-width: 350px;
  cursor: pointer;
  backdrop-filter: blur(10px);
  border: 1px solid;
  border-left: 4px solid;
}

.error-toast {
  background: linear-gradient(135deg, 
    rgba(40, 44, 52, 0.95) 0%, 
    rgba(30, 34, 40, 0.95) 100%);
  border-color: rgba(220, 53, 69, 0.3);
  border-left-color: #dc3545;
  color: #e74c3c;
}

.success-toast {
  background: linear-gradient(135deg, 
    rgba(40, 44, 52, 0.95) 0%, 
    rgba(30, 34, 40, 0.95) 100%);
  border-color: rgba(40, 167, 69, 0.3);
  border-left-color: #28a745;
  color: #27ae60;
}

.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: all 0.3s ease;
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateX(100%);
  opacity: 0;
}

.toast-content {
  display: flex;
  align-items: center;
  gap: 1rem;
  width: 100%;
}

.toast-icon {
  font-size: 1.8rem;
  flex-shrink: 0;
}

.toast-message {
  flex: 1;
  font-weight: 500;
  line-height: 1.4;
  color: #e8e6e3;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .register-wrapper {
    max-width: 1000px;
  }
}

@media (max-width: 992px) {
  .register-wrapper {
    flex-direction: column;
    max-width: 600px;
  }
  
  .brand-side {
    padding: 2.5rem;
    border-right: none;
    border-bottom: 1px solid rgba(139, 115, 85, 0.2);
  }
  
  .form-side {
    padding: 2.5rem;
    border-left: none;
  }
  
  .brand-stats {
    justify-content: space-around;
  }
  
  .feature-card {
    margin: 1rem 0;
  }
  
  .login-link {
    position: relative;
    top: auto;
    right: auto;
    margin: 1rem auto 0 auto;
    width: fit-content;
  }
}

@media (max-width: 768px) {
  .register-container {
    padding: 1.5rem;
  }
  
  .back-home {
    top: 1.5rem;
    left: 1.5rem;
    padding: 0.7rem 1.2rem;
    font-size: 0.9rem;
  }
  
  .brand-side {
    padding: 2rem;
  }
  
  .form-side {
    padding: 2rem;
  }
  
  .form-header h2 {
    font-size: 2.2rem;
  }
  
  .logo h1 {
    font-size: 2.2rem;
  }
  
  .logo h2 {
    font-size: 1.6rem;
  }
  
  .password-strength {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.8rem;
  }
  
  .password-rules {
    flex-direction: column;
    gap: 0.8rem;
  }
}

@media (max-width: 576px) {
  .register-container {
    padding: 1rem;
  }
  
  .back-home {
    top: 1rem;
    left: 1rem;
    padding: 0.6rem 1rem;
    font-size: 0.85rem;
  }
  
  .brand-side,
  .form-side {
    padding: 1.5rem;
  }
  
  .form-header h2 {
    font-size: 1.8rem;
  }
  
  .form-header p {
    font-size: 1rem;
  }
  
  .logo h1 {
    font-size: 1.8rem;
  }
  
  .logo h2 {
    font-size: 1.4rem;
  }
  
  .logo-icon {
    font-size: 3rem;
  }
  
  .stat-number {
    font-size: 1.5rem;
  }
  
  .stat-label {
    font-size: 0.8rem;
  }
  
  .register-btn {
    padding: 1rem;
    font-size: 1rem;
  }
  
  .notice-box {
    padding: 1.2rem;
  }
  
  .notice-icon {
    font-size: 2rem;
  }
  
  .notice-content h3 {
    font-size: 1.1rem;
  }
  
  .notice-content p {
    font-size: 0.9rem;
  }
}
</style>