<template>
  <div class="personal-center-container">
    <Header class="sublime-header" />
    
    <main class="main-content">
      <div class="container">
        <!-- 页面标题 -->
        <div class="page-header">
          <h1 class="page-title">个人中心</h1>
          <p class="page-subtitle">管理您的个人信息与订单记录</p>
        </div>
        
        <div class="content-layout">
          <!-- 左侧个人信息面板 -->
          <aside class="side-panel shadow-sublime">
            <div class="panel-header">
              <h3>个人资料</h3>
              <div class="panel-badge">已认证</div>
            </div>
            
            <div class="user-quick-info">
              <div class="quick-avatar">
                <img 
                  :src="userInfo.avatar" 
                  alt="用户头像" 
                  class="profile-avatar-large"
                  @error="handleAvatarError"
                />
                <button class="avatar-edit-btn" @click="openAvatarEditor">更换头像</button>
              </div>
              
              <div class="quick-stats">
                <div class="stat-item">
                  <span class="stat-label">用户ID</span>
                  <span class="stat-value">{{ userInfo.id || '--' }}</span>
                </div>
                <div class="stat-item">
                  <span class="stat-label">订单总数</span>
                  <span class="stat-value">{{ orderStats.total || 0 }}</span>
                </div>
              </div>
            </div>
            
            <div class="panel-menu">
              <button 
                v-for="item in menuItems" 
                :key="item.id"
                :class="['menu-item', { 'active': activeMenu === item.id }]"
                @click="switchMenu(item.id)"
              >
                <span class="menu-icon">{{ item.icon }}</span>
                <span class="menu-text">{{ item.text }}</span>
                <span class="menu-badge" v-if="item.badge">{{ item.badge }}</span>
              </button>
            </div>
          </aside>
          
          <!-- 右侧内容区域 -->
          <div class="main-panel">
            <!-- 个人信息编辑区 -->
            <section v-if="activeMenu === 'profile'" class="info-section shadow-sublime">
              <!-- 个人信息表单保持不变 -->
              <div class="section-header">
                <h3>个人信息设置</h3>
                <span class="section-tag">基础信息</span>
              </div>
              
              <div class="form-grid">
                <div class="avatar-upload-section">
                  <div class="avatar-preview">
                    <img 
                      :src="editForm.avatar" 
                      alt="头像预览" 
                      class="avatar-preview-img"
                    />
                    <div class="avatar-overlay">
                      <button class="upload-trigger" @click="triggerAvatarUpload">
                        📷
                      </button>
                    </div>
                  </div>
                  <input 
                    type="file" 
                    ref="avatarInput"
                    accept="image/*"
                    @change="handleAvatarUpload"
                    class="avatar-input"
                    hidden
                  />
                  <p class="upload-hint">支持 JPG/PNG 格式，最大 2MB</p>
                </div>
                
                <div class="info-form">
                  <div class="form-group">
                    <label class="form-label">
                      <span class="label-icon">👤</span>
                      用户昵称
                    </label>
                    <input 
                      type="text" 
                      v-model="editForm.nickname"
                      placeholder="请输入您的昵称"
                      class="sublime-input"
                    />
                    <p class="form-hint">将在平台上显示的名称</p>
                  </div>
                  
                  <div class="form-group">
                    <label class="form-label">
                      <span class="label-icon">📱</span>
                      手机号码
                    </label>
                    <input 
                      type="tel" 
                      v-model="editForm.phone"
                      placeholder="绑定手机号码"
                      class="sublime-input"
                      disabled
                    />
                    <p class="form-hint">用于登录和接收通知</p>
                  </div>
                  
                  <div class="form-group">
                    <label class="form-label">
                      <span class="label-icon">#</span>
                      用户ID
                    </label>
                    <input 
                      type="text" 
                      v-model="editForm.userId"
                      class="sublime-input"
                      disabled
                    />
                    <p class="form-hint">系统生成的唯一标识，不可更改</p>
                  </div>
                  
                  <div class="form-actions">
                    <button class="sublime-btn sublime-btn-primary" @click="saveProfile">
                      保存信息
                    </button>
                    <button class="sublime-btn sublime-btn-secondary" @click="resetForm">
                      恢复默认
                    </button>
                  </div>
                </div>
              </div>
            </section>
            
            <!-- 订单查看区 - 修改这部分 -->
            <section v-if="activeMenu === 'orders'" class="orders-section shadow-sublime">
              <div class="section-header">
                <h3>我的订单</h3>
                <div class="section-actions">
                  <select v-model="orderFilter" class="sublime-select" @change="loadOrders">
                    <option value="">全部订单</option>
                    <option value="pending">待支付</option>
                    <option value="active">租赁中</option>
                    <option value="completed">已完成</option>
                    <option value="cancelled">已取消</option>
                  </select>
                  
                  <select v-model="orderTypeFilter" class="sublime-select" @change="loadOrders">
                    <option value="">全部类型</option>
                    <option value="rented_in">我租入的</option>
                    <option value="rented_out">我租出的</option>
                  </select>
                </div>
              </div>
              
              <!-- 统计卡片 -->
              <div class="order-stats-cards">
                <div class="stat-card" @click="filterOrders('')">
                  <div class="stat-number">{{ orderStats.total || 0 }}</div>
                  <div class="stat-label">全部订单</div>
                </div>
                <div class="stat-card pending" @click="filterOrders('pending')">
                  <div class="stat-number">{{ orderStats.pending || 0 }}</div>
                  <div class="stat-label">待支付</div>
                </div>
                <div class="stat-card active" @click="filterOrders('active')">
                  <div class="stat-number">{{ orderStats.active || 0 }}</div>
                  <div class="stat-label">租赁中</div>
                </div>
                <div class="stat-card completed" @click="filterOrders('completed')">
                  <div class="stat-number">{{ orderStats.completed || 0 }}</div>
                  <div class="stat-label">已完成</div>
                </div>
              </div>
              
              <!-- 加载状态 -->
              <div v-if="loadingOrders" class="orders-container">
                <div class="loading-state">
                  <div class="loading-spinner"></div>
                  <h4>正在加载订单信息...</h4>
                  <p>请稍候，系统正在同步您的订单记录</p>
                </div>
              </div>
              
              <!-- 无订单提示 -->
              <div v-else-if="orders.length === 0" class="orders-container">
                <div class="empty-state">
                  <div class="empty-icon">📋</div>
                  <h4>暂无订单</h4>
                  <p>您还没有任何租出或租入的订单</p>
                  <button class="sublime-btn sublime-btn-primary" @click="$router.push('/')">
                    去浏览账号
                  </button>
                </div>
              </div>
              
              <!-- 订单列表 -->
              <div v-else class="orders-list">
                <div v-for="order in orders" :key="order.id" class="order-card">
                  <div class="order-header">
                    <div class="order-meta">
                      <span class="order-type" :class="order.type">
                        {{ order.type === 'rented_out' ? '租出' : '租入' }}
                      </span>
                      <span class="order-no">订单号: {{ order.orderNo }}</span>
                      <span class="order-time">{{ formatDate(order.createdAt) }}</span>
                    </div>
                    <div class="order-status" :class="order.status">
                      {{ getStatusText(order.status) }}
                    </div>
                  </div>
                  
                  <div class="order-body">
                    <!-- 账号信息 -->
                    <div v-if="order.account" class="account-info">
                      <div class="account-title">{{ order.account.title }}</div>
                      <div class="account-details">
                        <span class="detail-item">💎 哈夫币: {{ order.account.gameLevel }}M</span>
                        <span class="detail-item">💰 日单价: ¥{{ order.dailyPrice }}</span>
                        <span class="detail-item">📅 租期: {{ order.rentalDays }}天</span>
                        <span v-if="order.startTime" class="detail-item">
                          🕐 起: {{ formatDate(order.startTime) }}
                        </span>
                        <span v-if="order.endTime" class="detail-item">
                          🕐 止: {{ formatDate(order.endTime) }}
                        </span>
                      </div>
                    </div>
                    
                    <!-- 用户信息 -->
                    <div v-if="order.otherUser" class="user-info">
                      <div class="user-label">
                        {{ order.type === 'rented_out' ? '租客' : '房东' }}:
                      </div>
                      <div class="user-name">{{ order.otherUser.nickname || order.otherUser.username }}</div>
                    </div>
                  </div>
                  
                  <div class="order-footer">
                    <div class="order-amount">
                      <span class="amount-label">订单总额:</span>
                      <span class="amount-value">¥{{ order.totalAmount }}</span>
                    </div>
                    
                    <div class="order-actions">
                      <button 
                        v-if="order.status === 'pending'" 
                        class="action-btn pay-btn"
                        @click="continuePayment(order)"
                      >
                        继续支付
                      </button>
                      <button 
  v-if="order.status === 'active' && order.type === 'rented_in'" 
  class="action-btn view-btn"
  @click="viewAccountDetails(order.account.id)"
>
  查看账号
</button>
                      <button 
                        v-if="order.status === 'active' && order.type === 'rented_out'" 
                        class="action-btn contact-btn"
                        @click="contactUser(order)"
                      >
                        联系{{ order.type === 'rented_out' ? '租客' : '房东' }}
                      </button>
                      <button 
                        v-if="order.status === 'pending'" 
                        class="action-btn cancel-btn"
                        @click="cancelOrder(order.id)"
                      >
                        取消订单
                      </button>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 分页 -->
              <div v-if="totalPages > 1" class="pagination">
                <button 
                  :disabled="currentPage === 1" 
                  @click="goToPage(currentPage - 1)"
                  class="page-btn prev-btn"
                >
                  上一页
                </button>
                
                <div class="page-numbers">
                  <span 
                    v-for="page in visiblePages" 
                    :key="page"
                    :class="{ active: page === currentPage }"
                    @click="goToPage(page)"
                    class="page-number"
                  >
                    {{ page }}
                  </span>
                </div>
                
                <button 
                  :disabled="currentPage === totalPages" 
                  @click="goToPage(currentPage + 1)"
                  class="page-btn next-btn"
                >
                  下一页
                </button>
              </div>
            </section>
            
            <!-- 安全设置区 -->
            <section v-if="activeMenu === 'security'" class="security-section shadow-sublime">
              <div class="section-header">
                <h3>安全设置</h3>
                <span class="section-tag">重要</span>
              </div>
              
              <div class="security-content">
                <div class="placeholder-text">
                  <p>安全设置功能开发中，敬请期待...</p>
                  <p>包括：密码修改、登录设备管理、安全验证等功能</p>
                </div>
              </div>
            </section>
            
            <!-- 系统配置区 -->
            <section v-if="activeMenu === 'settings'" class="settings-section shadow-sublime">
              <div class="section-header">
                <h3>系统配置</h3>
                <span class="section-tag">偏好</span>
              </div>
              
              <div class="settings-content">
                <div class="placeholder-text">
                  <p>系统配置功能开发中，敬请期待...</p>
                  <p>包括：通知设置、隐私设置、界面偏好等功能</p>
                </div>
              </div>
            </section>
            
            <!-- 退出登录按钮 -->
            <div class="logout-container">
              <button class="logout-btn-sublime" @click="handleLogout">
                <span class="btn-text">退出登录</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>
    
    <!-- 头像编辑器模态框 -->
    <div v-if="showAvatarEditor" class="modal-overlay">
      <div class="avatar-editor-modal">
        <div class="modal-header">
          <h3>头像编辑</h3>
          <button class="modal-close" @click="closeAvatarEditor">×</button>
        </div>
        <div class="modal-body">
          <p>头像编辑功能开发中...</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import Header from '../components/Header.vue'

const router = useRouter()
const avatarInput = ref(null)

// 用户信息
const userInfo = reactive({
  id: '',
  nickname: '',
  phone: '',
  avatar: '/default-avatar.png'
})

// 编辑表单
const editForm = reactive({
  nickname: '',
  phone: '',
  userId: '',
  avatar: '/default-avatar.png'
})

// 菜单状态
const activeMenu = ref('profile')
const menuItems = [
  { id: 'profile', icon: '👤', text: '个人资料', badge: null },
  { id: 'orders', icon: '📋', text: '我的订单', badge: '0' },
  { id: 'security', icon: '🔐', text: '安全设置', badge: null },
  { id: 'settings', icon: '⚙️', text: '系统配置', badge: null }
]

// 订单相关状态
const loadingOrders = ref(false)
const orders = ref([])
const orderStats = reactive({
  total: 0,
  pending: 0,
  active: 0,
  completed: 0,
  cancelled: 0
})
const orderFilter = ref('')
const orderTypeFilter = ref('')
const currentPage = ref(1)
const pageSize = 10
const totalPages = ref(1)

const showAvatarEditor = ref(false)

// 切换菜单
const switchMenu = (menuId) => {
  activeMenu.value = menuId
  if (menuId === 'orders') {
    loadOrders()
  }
}

// 加载用户信息
const loadUserInfo = async () => {
  const token = localStorage.getItem('token')
  if (token) {
    try {
      const response = await fetch('http://localhost:8080/api/account/profile', {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      })
      
      if (response.ok) {
        const result = await response.json()
        if (result.success) {
          const userData = result.data
          Object.assign(userInfo, {
            id: userData.id,
            nickname: userData.nickname,
            phone: userData.phone,
            avatar: userData.avatarUrl || '/default-avatar.png',
            regDays: userData.regDays || 0
          })
          
          Object.assign(editForm, {
            nickname: userData.nickname,
            phone: userData.phone,
            userId: userData.id,
            avatar: userData.avatarUrl || '/default-avatar.png'
          })
        }
      }
    } catch (error) {
      console.error('加载用户信息失败:', error)
      const savedUser = localStorage.getItem('user_info')
      if (savedUser) {
        const localData = JSON.parse(savedUser)
        Object.assign(userInfo, localData)
        Object.assign(editForm, localData)
      }
    }
  }
}

// 加载订单
const loadOrders = async () => {
  loadingOrders.value = true
  try {
    const token = localStorage.getItem('token')
    if (!token) {
      router.push('/login')
      return
    }
    
    let url = 'http://localhost:8080/api/payment/my-orders'
    const params = new URLSearchParams()
    
    if (orderFilter.value) params.append('status', orderFilter.value)
    if (orderTypeFilter.value) params.append('type', orderTypeFilter.value)
    params.append('page', currentPage.value)
    params.append('size', pageSize)
    
    const queryString = params.toString()
    if (queryString) url += '?' + queryString
    
    const response = await fetch(url, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })
    
    if (response.ok) {
      const result = await response.json()
      if (result.success) {
        orders.value = result.data || []
        if (result.stats) {
          Object.assign(orderStats, result.stats)
        }
        totalPages.value = result.totalPages || 1
        
        // 更新菜单徽章
        const ordersMenuItem = menuItems.find(item => item.id === 'orders')
        if (ordersMenuItem && result.stats) {
          ordersMenuItem.badge = result.stats.total?.toString() || '0'
        }
      } else {
        console.error('加载订单失败:', result.message)
      }
    } else {
      console.error('请求失败:', response.status)
    }
  } catch (error) {
    console.error('加载订单异常:', error)
  } finally {
    loadingOrders.value = false
  }
}

// 工具函数
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getStatusText = (status) => {
  const statusMap = {
    'pending': '待支付',
    'active': '租赁中',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return statusMap[status] || status
}

// 分页相关
const visiblePages = computed(() => {
  const pages = []
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, start + 4)
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
})

const goToPage = (page) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  loadOrders()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 过滤订单
const filterOrders = (status) => {
  orderFilter.value = status
  currentPage.value = 1
  loadOrders()
}

// 订单操作
const continuePayment = (order) => {
  console.log('继续支付订单:', order.orderNo)
  // TODO: 实现继续支付逻辑
  alert('继续支付功能开发中...')
}

const viewAccountDetails = (accountId) => {
  if (accountId) {
    router.push(`/account/${accountId}`)
  } else {
    alert('账号ID无效')
  }
}
const contactUser = (order) => {
  console.log('联系用户:', order.otherUser)
  const userType = order.type === 'rented_out' ? '租客' : '房东'
  const userName = order.otherUser?.nickname || order.otherUser?.username || '未知用户'
  alert(`请联系${userType} ${userName}\n功能开发中...`)
}

const cancelOrder = async (orderId) => {
  if (!confirm('确定要取消此订单吗？')) return
  
  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`http://localhost:8080/api/payment/cancel-order/${orderId}`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })
    
    const result = await response.json()
    if (result.success) {
      alert('订单取消成功')
      loadOrders() // 重新加载
    } else {
      alert('取消失败: ' + result.message)
    }
  } catch (error) {
    console.error('取消订单异常:', error)
    alert('取消失败，请重试')
  }
}

// 头像相关方法
const triggerAvatarUpload = () => {
  avatarInput.value.click()
}

const handleAvatarUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  if (file.size > 2 * 1024 * 1024) {
    alert('图片大小不能超过2MB')
    return
  }
  
  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录')
    return
  }
  
  const formData = new FormData()
  formData.append('avatar', file)
  
  try {
    const response = await fetch('http://localhost:8080/api/account/avatar', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      },
      body: formData
    })
    
    const result = await response.json()
    if (result.success) {
      const avatarUrl = result.data.avatarUrl
      
      userInfo.avatar = avatarUrl
      editForm.avatar = avatarUrl
      
      const savedUser = localStorage.getItem('user_info')
      if (savedUser) {
        const userData = JSON.parse(savedUser)
        userData.avatar = avatarUrl
        localStorage.setItem('user_info', JSON.stringify(userData))
      }
      
      alert('头像上传成功')
    } else {
      alert('头像上传失败: ' + result.message)
    }
  } catch (error) {
    console.error('上传失败:', error)
    alert('头像上传失败')
  }
}

const openAvatarEditor = () => {
  showAvatarEditor.value = true
}

const closeAvatarEditor = () => {
  showAvatarEditor.value = false
}

const handleAvatarError = () => {
  userInfo.avatar = '/default-avatar.png'
  editForm.avatar = '/default-avatar.png'
}

// 保存个人资料
const saveProfile = async () => {
  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录')
    return
  }
  
  try {
    const response = await fetch('http://localhost:8080/api/account/profile', {
      method: 'PUT',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        nickname: editForm.nickname,
        phone: editForm.phone
      })
    })
    
    const result = await response.json()
    if (result.success) {
      Object.assign(userInfo, {
        nickname: editForm.nickname,
        phone: editForm.phone,
        avatar: editForm.avatar
      })
      
      const userData = {
        id: editForm.userId,
        nickname: editForm.nickname,
        phone: editForm.phone,
        avatar: editForm.avatar
      }
      localStorage.setItem('user_info', JSON.stringify(userData))
      
      alert('个人资料保存成功')
    } else {
      alert('保存失败: ' + result.message)
    }
  } catch (error) {
    console.error('保存失败:', error)
    alert('保存失败，请检查网络连接')
  }
}

const resetForm = () => {
  Object.assign(editForm, userInfo)
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user_info')
  localStorage.removeItem('user_avatar')
  router.push('/login')
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
/* 原有样式保持不变，添加以下新样式 */

/* 订单统计卡片 */
.order-stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 15px;
  margin-bottom: 25px;
}

.stat-card {
  background: white;
  border-radius: 10px;
  padding: 15px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid #e5e7eb;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
}

.stat-card.pending { border-color: #fbbf24; }
.stat-card.active { border-color: #10b981; }
.stat-card.completed { border-color: #3b82f6; }

.stat-number {
  font-size: 2rem;
  font-weight: bold;
  color: #1a1a2e;
  margin-bottom: 5px;
}

.stat-label {
  color: #6b7280;
  font-size: 0.9rem;
}

/* 订单列表样式 */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 30px;
}

.order-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  transition: all 0.3s;
}

.order-card:hover {
  border-color: #667eea;
  box-shadow: 0 5px 20px rgba(102, 126, 234, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f8fafc;
  border-bottom: 1px solid #e5e7eb;
}

.order-meta {
  display: flex;
  align-items: center;
  gap: 15px;
  flex-wrap: wrap;
}

.order-type {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: bold;
}

.order-type.rented_out {
  background: #dbeafe;
  color: #1d4ed8;
}

.order-type.rented_in {
  background: #dcfce7;
  color: #047857;
}

.order-no {
  color: #6b7280;
  font-family: monospace;
  font-size: 0.9rem;
}

.order-time {
  color: #9ca3af;
  font-size: 0.85rem;
}

.order-status {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: bold;
}

.order-status.pending { 
  background: #fef3c7; 
  color: #d97706; 
}

.order-status.active { 
  background: #d1fae5; 
  color: #047857; 
}

.order-status.completed { 
  background: #dbeafe; 
  color: #1d4ed8; 
}

.order-status.cancelled { 
  background: #fee2e2; 
  color: #dc2626; 
}

.order-body {
  padding: 20px;
}

.account-info {
  margin-bottom: 15px;
}

.account-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 10px;
}

.account-details {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  color: #6b7280;
  font-size: 0.9rem;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 15px;
  border-top: 1px solid #e5e7eb;
}

.user-label {
  color: #9ca3af;
  font-size: 0.9rem;
}

.user-name {
  font-weight: 500;
  color: #1a1a2e;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f8fafc;
  border-top: 1px solid #e5e7eb;
  flex-wrap: wrap;
  gap: 15px;
}

.order-amount {
  display: flex;
  align-items: center;
  gap: 10px;
}

.amount-label {
  color: #6b7280;
  font-size: 0.9rem;
}

.amount-value {
  font-size: 1.3rem;
  font-weight: bold;
  color: #ef4444;
}

.order-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.action-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  transition: all 0.3s;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.pay-btn { 
  background: #10b981; 
  color: white; 
}
.view-btn { 
  background: #3b82f6; 
  color: white; 
}
.contact-btn { 
  background: #f59e0b; 
  color: white; 
}
.cancel-btn { 
  background: #ef4444; 
  color: white; 
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e5e7eb;
}

.page-btn {
  padding: 8px 20px;
  border: 1px solid #d1d5db;
  background: white;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  color: #4b5563;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-btn:hover:not(:disabled) {
  background: #f3f4f6;
  border-color: #9ca3af;
}

.page-numbers {
  display: flex;
  gap: 5px;
}

.page-number {
  padding: 8px 12px;
  border: 1px solid #d1d5db;
  background: white;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 40px;
  text-align: center;
  color: #4b5563;
}

.page-number:hover {
  background: #f3f4f6;
  border-color: #9ca3af;
}

.page-number.active {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

/* 加载和空状态 */
.loading-state, .empty-state {
  padding: 40px 0;
  text-align: center;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 3px solid #e5e7eb;
  border-top: 3px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 20px;
  opacity: 0.5;
  color: #9ca3af;
}

.loading-state h4, .empty-state h4 {
  color: #4b5563;
  margin-bottom: 10px;
  font-size: 1.2rem;
}

.loading-state p, .empty-state p {
  color: #9ca3af;
  margin-bottom: 20px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .order-stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .order-header {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .order-meta {
    justify-content: center;
  }
  
  .order-footer {
    flex-direction: column;
    align-items: stretch;
  }
  
  .order-actions {
    justify-content: center;
  }
  
  .pagination {
    flex-direction: column;
  }
}
.personal-center-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
}

.sublime-header {
  position: sticky;
  top: 0;
  z-index: 100;
}

.main-content {
  padding: 2rem 0 4rem;
}

.container {
  max-width: 1400px; /* 放大容器宽度 */
  margin: 0 auto;
  padding: 0 2rem;
}

.page-header {
  margin-bottom: 2.5rem;
  text-align: center;
}

.page-title {
  font-size: 2.5rem; /* 放大标题 */
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 0.5rem;
  background: linear-gradient(90deg, #3f3c3c 0%, #343236 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  font-size: 1.1rem; /* 放大副标题 */
  color: #6b7280;
  font-weight: 400;
}

.content-layout {
  display: grid;
  grid-template-columns: 320px 1fr; /* 调整侧边栏宽度 */
  gap: 2.5rem; /* 增加间距 */
  max-width: 1300px; /* 放大布局宽度 */
  margin: 0 auto;
}

/* 侧边栏样式 */
.side-panel {
  background: white;
  border-radius: 20px;
  padding: 2rem;
  height: fit-content;
  position: sticky;
  top: 120px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #f3f4f6;
}

.panel-header h3 {
  font-size: 1.4rem; /* 放大标题 */
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}

.panel-badge {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0.4rem 0.8rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
}

.user-quick-info {
  margin-bottom: 2.5rem;
}

.quick-avatar {
  text-align: center;
  margin-bottom: 1.8rem;
}

.profile-avatar-large {
  width: 120px; /* 放大头像 */
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #e5e7eb;
  margin: 0 auto 1rem;
  transition: all 0.3s ease;
}

.profile-avatar-large:hover {
  transform: scale(1.05);
  border-color: #667eea;
}

.avatar-edit-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 0.7rem 1.5rem;
  border-radius: 25px;
  font-size: 0.95rem; /* 放大按钮文字 */
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: block;
  margin: 0 auto;
  width: 100%;
  max-width: 200px;
}

.avatar-edit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 20px rgba(102, 126, 234, 0.3);
}

.quick-stats {
  display: flex;
  flex-direction: column;
  gap: 1.2rem; /* 增加间距 */
}

.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background: #f8fafc;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: #f1f5f9;
  transform: translateX(5px);
}

.stat-label {
  font-size: 0.95rem; /* 放大文字 */
  color: #6b7280;
  font-weight: 500;
}

.stat-value {
  font-size: 1.1rem; /* 放大文字 */
  font-weight: 600;
  color: #1a1a2e;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.panel-menu {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.2rem 1.5rem; /* 放大菜单项 */
  background: transparent;
  border: none;
  border-radius: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: left;
  font-size: 1.05rem; /* 放大文字 */
}

.menu-item:hover {
  background: #f8fafc;
  transform: translateX(5px);
}

.menu-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.3);
}

.menu-icon {
  font-size: 1.3rem; /* 放大图标 */
}

.menu-text {
  flex: 1;
  font-weight: 500;
}

.menu-badge {
  background: #ef4444;
  color: white;
  padding: 0.3rem 0.7rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
}

/* 主面板样式 */
.main-panel {
  min-height: 600px;
}

.info-section, .orders-section, .security-section, .settings-section {
  background: white;
  border-radius: 20px;
  padding: 2.5rem; /* 增加内边距 */
  margin-bottom: 2rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2.5rem; /* 增加间距 */
  padding-bottom: 1.5rem;
  border-bottom: 2px solid #f3f4f6;
}

.section-header h3 {
  font-size: 1.8rem; /* 放大标题 */
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}

.section-tag {
  background: linear-gradient(135deg, #10b981 0%, #3b82f6 100%);
  color: white;
  padding: 0.5rem 1.2rem; /* 放大标签 */
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 500;
}

/* 表单网格布局 */
.form-grid {
  display: grid;
  grid-template-columns: 280px 1fr; /* 调整列宽 */
  gap: 3rem; /* 增加间距 */
  align-items: start;
}

.avatar-upload-section {
  text-align: center;
}

.avatar-preview {
  position: relative;
  width: 200px; /* 放大头像预览 */
  height: 200px;
  margin: 0 auto 1.5rem;
  border-radius: 20px;
  overflow: hidden;
  border: 3px solid #e5e7eb;
}

.avatar-preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all 0.3s ease;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.3s ease;
}

.avatar-preview:hover .avatar-overlay {
  opacity: 1;
}

.upload-trigger {
  background: rgba(255, 255, 255, 0.9);
  border: none;
  width: 50px; /* 放大按钮 */
  height: 50px;
  border-radius: 50%;
  font-size: 1.5rem; /* 放大图标 */
  cursor: pointer;
  transition: all 0.3s ease;
}

.upload-trigger:hover {
  background: white;
  transform: scale(1.1);
}

.upload-hint {
  font-size: 0.95rem; /* 放大提示文字 */
  color: #6b7280;
  margin-top: 1rem;
}

/* 表单样式 */
.info-form {
  display: flex;
  flex-direction: column;
  gap: 1.8rem; /* 增加间距 */
}

.form-group {
  margin-bottom: 0.5rem;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  font-size: 1.1rem; /* 放大标签 */
  font-weight: 500;
  color: #1a1a2e;
  margin-bottom: 0.8rem;
}

.label-icon {
  font-size: 1.2rem; /* 放大图标 */
}

.sublime-input {
  width: 100%;
  padding: 1.2rem 1.5rem; /* 放大输入框 */
  font-size: 1.05rem; /* 放大文字 */
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  transition: all 0.3s ease;
  background: white;
}

.sublime-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.sublime-input:disabled {
  background: #f9fafb;
  color: #6b7280;
  cursor: not-allowed;
}

.form-hint {
  font-size: 0.9rem;
  color: #6b7280;
  margin-top: 0.5rem;
  margin-left: 2.8rem;
}

.form-actions {
  display: flex;
  gap: 1.2rem; /* 增加间距 */
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 2px solid #f3f4f6;
}

.sublime-btn {
  padding: 1rem 2.5rem; /* 放大按钮 */
  font-size: 1.1rem; /* 放大文字 */
  font-weight: 500;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.sublime-btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.sublime-btn-primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 20px rgba(102, 126, 234, 0.3);
}

.sublime-btn-secondary {
  background: #f3f4f6;
  color: #4b5563;
}

.sublime-btn-secondary:hover {
  background: #e5e7eb;
  transform: translateY(-3px);
}

/* 订单区域 */
.section-actions {
  display: flex;
  gap: 1rem;
}

.sublime-select {
  padding: 0.8rem 1.5rem; /* 放大选择框 */
  font-size: 1.05rem; /* 放大文字 */
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.sublime-select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.orders-container {
  min-height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.orders-placeholder {
  text-align: center;
  padding: 3rem; /* 增加内边距 */
}

.placeholder-icon {
  font-size: 4rem; /* 放大图标 */
  margin-bottom: 1.5rem;
  opacity: 0.5;
}

.orders-placeholder h4 {
  font-size: 1.5rem; /* 放大标题 */
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 1rem;
}

.orders-placeholder p {
  font-size: 1.1rem; /* 放大文字 */
  color: #6b7280;
  margin-bottom: 2rem;
}

.loading-pulse {
  width: 60px; /* 放大加载动画 */
  height: 60px;
  margin: 0 auto;
  border: 4px solid #f3f4f6;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 安全设置和系统配置 */
.security-content, .settings-content {
  padding: 3rem 0; /* 增加内边距 */
  text-align: center;
}

.placeholder-text p:first-child {
  font-size: 1.4rem; /* 放大文字 */
  font-weight: 500;
  color: #1a1a2e;
  margin-bottom: 1rem;
}

.placeholder-text p:last-child {
  font-size: 1.1rem; /* 放大文字 */
  color: #6b7280;
  max-width: 500px;
  margin: 0 auto;
  line-height: 1.6;
}

/* 退出登录按钮 */
.logout-container {
  text-align: right;
  margin-top: 3rem;
  padding-top: 2rem;
  border-top: 2px solid #f3f4f6;
}

.logout-btn-sublime {
  background: linear-gradient(135deg, #f87171 0%, #ef4444 100%);
  color: white;
  border: none;
  padding: 1rem 2.5rem; /* 放大按钮 */
  border-radius: 12px;
  font-size: 1.1rem; /* 放大文字 */
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 0.8rem;
}

.logout-btn-sublime:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 20px rgba(239, 68, 68, 0.3);
}

/* 模态框 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(5px);
}

.avatar-editor-modal {
  background: white;
  border-radius: 20px;
  width: 90%;
  max-width: 500px; /* 放大模态框 */
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.8rem 2rem; /* 增加内边距 */
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.modal-header h3 {
  font-size: 1.6rem; /* 放大标题 */
  font-weight: 600;
  margin: 0;
}

.modal-close {
  background: none;
  border: none;
  color: white;
  font-size: 2.5rem; /* 放大关闭按钮 */
  cursor: pointer;
  line-height: 1;
  padding: 0;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.modal-close:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: rotate(90deg);
}

.modal-body {
  padding: 3rem 2rem; /* 增加内边距 */
  text-align: center;
  font-size: 1.2rem; /* 放大文字 */
  color: #6b7280;
}

/* 阴影效果 */
.shadow-sublime {
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.shadow-sublime:hover {
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.12);
  transform: translateY(-5px);
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .content-layout {
    grid-template-columns: 1fr;
    max-width: 800px;
  }
  
  .side-panel {
    position: static;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
  }
  
  .avatar-preview {
    width: 180px;
    height: 180px;
  }
}

@media (max-width: 768px) {
  .container {
    padding: 0 1.5rem;
  }
  
  .page-title {
    font-size: 2rem;
  }
  
  .info-section, .orders-section, .security-section, .settings-section {
    padding: 1.8rem;
  }
  
  .section-header h3 {
    font-size: 1.5rem;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .sublime-btn {
    width: 100%;
  }
}
</style>