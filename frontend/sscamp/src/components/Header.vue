<template>
  <header class="header">
    <div class="container">
      <div class="logo">
        <h2>三角洲账号租赁平台</h2>
      </div>
      <nav class="nav">
        <ul>
          <li><router-link to="/">首页</router-link></li>
          <li v-if="!isLoggedIn"><router-link to="/login">登录</router-link></li>
          <li v-if="!isLoggedIn"><router-link to="/register">注册</router-link></li>
          <li v-if="isLoggedIn" class="user-menu-item">
            <router-link to="/personal" class="user-profile-link">
              <div class="avatar-wrapper">
                <img 
                  :src="userAvatar" 
                  alt="用户头像" 
                  class="user-avatar"
                  @error="handleAvatarError"
                />
              </div>
              <span>个人中心</span>
            </router-link>
          </li>
        </ul>
      </nav>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const userAvatar = ref('')

// 从localStorage获取用户头像，如果没有则使用默认头像
const loadUserAvatar = () => {
  const savedAvatar = localStorage.getItem('user_avatar')
  userAvatar.value = savedAvatar || '/default-avatar.png' // 默认头像路径
}

// 头像加载失败时使用默认头像
const handleAvatarError = () => {
  userAvatar.value = '/default-avatar.png'
}

onMounted(() => {
  if (isLoggedIn.value) {
    loadUserAvatar()
  }
})
</script>

<style scoped>
.header {
  background: linear-gradient(
    135deg, 
    rgba(30, 34, 40, 0.95) 0%, 
    rgba(20, 24, 28, 0.95) 100%
  );
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.5);
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid rgba(139, 115, 85, 0.3);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 2rem;
}

.logo h2 {
  color: #d4af37; /* 暗金色 */
  margin: 0;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
  text-transform: uppercase;
  letter-spacing: 2px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.7);
  font-size: 1.5rem;
  position: relative;
  padding-left: 20px;
}

.logo h2:before {
  content: '⚔️';
  position: absolute;
  left: -10px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 1.2rem;
}

.nav ul {
  display: flex;
  list-style: none;
  margin: 0;
  padding: 0;
  gap: 2rem;
  align-items: center;
}

.nav a {
  text-decoration: none;
  color: #e8e6e3;
  font-weight: 600;
  transition: all 0.3s;
  padding: 8px 16px;
  border-radius: 4px;
  text-transform: uppercase;
  letter-spacing: 1px;
  font-size: 0.9rem;
  position: relative;
  border: 1px solid transparent;
}

.nav a:hover {
  color: #d4af37;
  background: rgba(139, 115, 85, 0.1);
  border: 1px solid rgba(139, 115, 85, 0.3);
}

.nav a.router-link-active {
  color: #d4af37;
  background: rgba(139, 115, 85, 0.15);
  border: 1px solid rgba(139, 115, 85, 0.5);
  box-shadow: 0 0 10px rgba(139, 115, 85, 0.3);
}

.nav a.router-link-active:after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 2px;
  background: #d4af37;
  border-radius: 1px;
}

/* 新增的用户菜单项样式 */
.user-menu-item {
  position: relative;
}

.user-profile-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
}

.avatar-wrapper {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid rgba(212, 175, 55, 0.5);
  background: linear-gradient(135deg, rgba(30, 34, 40, 0.9), rgba(20, 24, 28, 0.9));
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.user-profile-link:hover .avatar-wrapper {
  border-color: #d4af37;
  box-shadow: 0 0 15px rgba(212, 175, 55, 0.3);
  transform: scale(1.05);
}

.user-profile-link:hover .user-avatar {
  transform: scale(1.1);
}

/* 导航项悬停效果增强 */
.nav li {
  position: relative;
}

.nav li:hover > a {
  color: #d4af37;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .container {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }
  
  .logo h2 {
    font-size: 1.3rem;
    text-align: center;
    padding-left: 0;
  }
  
  .logo h2:before {
    display: none;
  }
  
  .nav ul {
    gap: 1rem;
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .nav a {
    padding: 6px 12px;
    font-size: 0.8rem;
  }
  
  .user-profile-link span {
    display: none;
  }
  
  .avatar-wrapper {
    width: 32px;
    height: 32px;
  }
}

/* 军事风格细节增强 */
.nav a:before {
  content: '▸';
  margin-right: 8px;
  font-size: 0.8em;
  color: #8b7355;
  opacity: 0.7;
}

.nav a:hover:before {
  color: #d4af37;
  opacity: 1;
}

.nav a.router-link-active:before {
  content: '▶';
  color: #d4af37;
  opacity: 1;
}

/* 军事风格徽章效果 */
.header:after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 1px;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(139, 115, 85, 0.5) 20%,
    rgba(139, 115, 85, 0.8) 50%,
    rgba(139, 115, 85, 0.5) 80%,
    transparent 100%
  );
}
</style>