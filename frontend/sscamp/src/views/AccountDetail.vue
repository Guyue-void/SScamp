<template>
  <div class="detail-page-bright fade-in">
    <Header class="header-fixed" ></Header>
    
    <!-- 新增：租赁天数输入弹窗（与Home.vue相同） -->
    <div v-if="showRentalDialog" class="rental-dialog-overlay">
      <div class="rental-dialog-modern">
        <div class="dialog-header-modern">
          <h3>⚡ 选择租赁天数</h3>
          <span class="dialog-close-modern" @click="closeRentalDialog">×</span>
        </div>
        <div class="dialog-body-modern">
          <div class="dialog-icon">📅</div>
          <p class="dialog-hint-modern">请输入要租赁的天数（1-30天）</p>
          <div class="input-group-modern">
            <input 
              type="number" 
              v-model="rentalDaysInput" 
              min="1" 
              max="30" 
              placeholder="输入天数" 
              class="modern-input"
              @keyup.enter="confirmRental"
              autofocus
            />
            <span class="input-unit-modern">天</span>
          </div>
          <div class="quick-days-modern">
            <span class="quick-label-modern">快捷选择：</span>
            <button 
              v-for="day in [1, 3, 7, 15, 30]" 
              :key="day" 
              class="quick-day-btn-modern"
              @click="rentalDaysInput = day"
            >
              {{ day }}天
            </button>
          </div>
        </div>
        <div class="dialog-footer-modern">
          <button class="dialog-btn-modern cancel-btn-modern" @click="closeRentalDialog">取消</button>
          <button class="dialog-btn-modern confirm-btn-modern" @click="confirmRental">确认租赁</button>
        </div>
      </div>
    </div>

    <!-- 新增：错误提示弹窗（与Home.vue相同） -->
    <div v-if="showErrorDialog" class="error-dialog-overlay">
      <div class="error-dialog-modern">
        <div class="error-header-modern">
          <span class="error-icon-modern">⚠️</span>
          <h3>操作失败</h3>
        </div>
        <div class="error-body-modern">
          <p>{{ errorMessage }}</p>
        </div>
        <div class="error-footer-modern">
          <button class="error-close-btn-modern" @click="closeErrorDialog">确定</button>
        </div>
      </div>
    </div>
    
    <div class="container main-layout" v-if="account">
      <div class="visual-gallery">
        <div class="main-preview shadow-sm">
          <img :src="'http://localhost:8080' + activeImage" alt="账号截图" />
          <div class="img-counter">{{ activeIndex + 1 }} / {{ allImages.length }}</div>
        </div>
        
        <div class="thumbnail-list">
          <div 
            v-for="(img, i) in allImages" 
            :key="i"
            class="thumb-item"
            :class="{ active: activeIndex === i }"
            @click="activeIndex = i"
          >
            <img :src="'http://localhost:8080' + img" />
          </div>
        </div>
      </div>

      <div class="info-panel">
        <div class="tag-row">
          <span class="status-tag">🛡️ 平台托管中</span>
          <span class="tag-blue">极速交付</span>
        </div>
        
        <h1 class="asset-title">{{ account.title }}</h1>
        
        <div class="price-section shadow-sm">
          <div class="price-box">
            <span class="currency">¥</span>
            <span class="amount">{{ account.price }}</span>
            <span class="unit">/ 每日</span>
          </div>
          <!-- 修改按钮点击事件，改为打开租赁弹窗 -->
          <button 
  v-if="account && account.userId !== currentUserId" 
  class="rent-now-btn" 
  @click="handleRent"
>
  立即预约租用
</button>
<button 
  v-else-if="account && account.userId === currentUserId" 
  class="off-shelf-btn" 
  @click="offShelf"
>
  下架
</button>
        </div>

        <div class="detail-grid">
          <div class="detail-item">
            <label>纯哈夫币资产</label>
            <span class="value">哈夫币：{{ account.gameLevel || 0 }}M</span>
          </div>
          <div class="detail-item">
            <label>特权标签</label>
            <div class="tag-container">
              <span v-for="tag in tagList" :key="tag" class="mini-tag">{{ tag }}</span>
              <span v-if="tagList.length === 0" class="no-data">暂无标签</span>
            </div>
          </div>
        </div>

        <div class="description-box">
          <h3>📋 详细描述</h3>
          <p class="desc-text">{{ account.description || '号主很懒，没有留下详细描述...' }}</p>
        </div>
        <!-- 敏感信息区域（仅租客或发布者可见） -->
  <div v-if="canViewCredentials" class="credentials-box">
    <h3>🔑 账号信息</h3>
    <div class="credential-item">
      <span class="credential-label">游戏账号：</span>
      <span class="credential-value">{{ account.gameAccount }}</span>
      <button class="copy-btn" @click="copyToClipboard(account.gameAccount)">复制</button>
    </div>
    <div class="credential-item">
      <span class="credential-label">游戏密码：</span>
      <span class="credential-value">{{ account.gamePassword }}</span>
      <button class="copy-btn" @click="copyToClipboard(account.gamePassword)">复制</button>
    </div>
    <p class="credential-note">⚠️ 请勿泄露账号信息，租用结束后密码将自动失效</p>
  </div>

        <div class="security-notice">
          <p>⚠️ 温馨提示：租用期间请勿开启第三方非法插件，以免封号扣除押金。</p>
        </div>
      </div>
    </div>

    <div v-else class="loading-state">
      <div class="spinner"></div>
      <p>正在拉取战术资产档案...</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import Header from '../components/Header.vue'

const route = useRoute()
const router = useRouter()
const account = ref(null)
const activeIndex = ref(0)

// 新增：弹窗相关状态（与Home.vue相同）
const showRentalDialog = ref(false)
const showErrorDialog = ref(false)
const rentalDaysInput = ref('1')
const errorMessage = ref('')
const currentAccountId = ref(null)
// 获取当前登录用户ID
const currentUserId = ref(null)

const getCurrentUserId = () => {
  const token = localStorage.getItem('token')
  if (!token) return null
  try {
    if (!token.startsWith('delta_token_')) return null
    const parts = token.substring(12).split('_')
    return parseInt(parts[0])
  } catch (e) {
    return null
  }
}

// 下架方法（刷新页面或重新获取详情）
const offShelf = async () => {
  if (!account.value || !account.value.id) return
  if (!confirm('确定要下架此账号吗？下架后其他用户将无法租用。')) return

  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录')
    return
  }

  try {
    const response = await fetch(`http://localhost:8080/api/accounts/${account.value.id}/off-shelf`, {
      method: 'PUT',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })
    const result = await response.json()
    if (result.success) {
      alert('下架成功')
      // 重新加载详情（更新状态）
      await fetchDetail()
    } else {
      alert('下架失败：' + result.message)
    }
  } catch (error) {
    console.error('下架失败', error)
    alert('下架失败，请稍后重试')
  }
}

// 在 onMounted 中获取当前用户ID
onMounted(() => {
  currentUserId.value = getCurrentUserId()
  fetchDetail()
})
// 1. 获取后端完整数据
const fetchDetail = async () => {
  try {
    const token = localStorage.getItem('token');
    const headers = token ? { Authorization: `Bearer ${token}` } : {};
    const res = await axios.get(`http://localhost:8080/api/accounts/${route.params.id}`, { headers });
    // 后端返回的是直接对象，不是包装格式
    account.value = res.data;
    console.log('账号数据:', account.value); // 可选调试
  } catch (err) {
    console.error('获取详情失败:', err);
  }
}
const canViewCredentials = computed(() => {
  return account.value && account.value.gameAccount && account.value.gamePassword;
})
// 2. 图片数组处理
const allImages = computed(() => {
  if (!account.value || !account.value.imageUrls) return []
  return account.value.imageUrls.split(',')
})

const activeImage = computed(() => allImages.value[activeIndex.value] || '')

// 3. 标签数组处理
const tagList = computed(() => {
  if (!account.value || !account.value.tags) return []
  return account.value.tags.split(',')
})

// 修改：点击"立即预约租用"按钮打开租赁弹窗
const handleRent = () => {
  if (!account.value || !account.value.id) {
    showError('账号信息无效，请刷新页面后重试')
    return
  }
  
  // 打开租赁弹窗
  openRentalDialog(account.value.id)
}

// 新增：弹窗控制方法（与Home.vue相同）
const openRentalDialog = (accountId) => {
  if (!accountId) {
    console.error('无效的账号ID:', accountId)
    showError('账号信息无效，请刷新页面后重试')
    return
  }
  
  currentAccountId.value = accountId
  rentalDaysInput.value = '1'
  showRentalDialog.value = true
  console.log('打开租赁弹窗，账号ID:', accountId)
}

const closeRentalDialog = () => {
  showRentalDialog.value = false
}

const showError = (message) => {
  errorMessage.value = message
  showErrorDialog.value = true
}

const closeErrorDialog = () => {
  showErrorDialog.value = false
  errorMessage.value = ''
}

const confirmRental = async () => {
  const days = parseInt(rentalDaysInput.value)
  if (!days || isNaN(days) || days <= 0 || days > 30) {
    showError('请输入有效的租赁天数（1-30天）')
    return
  }
  
  closeRentalDialog()
  
  if (!currentAccountId.value) {
    showError('账号信息丢失，请重新选择租用')
    return
  }
  
  await processRental(currentAccountId.value, days)
  
  currentAccountId.value = null
}

// 处理租赁逻辑（与Home.vue相同）
const processRental = async (accountId, rentalDays) => {
  console.log('=== 开始处理租赁流程 ===')
  console.log('账号ID:', accountId, '类型:', typeof accountId)
  console.log('租赁天数:', rentalDays)
  
  if (!accountId || accountId === 'null' || accountId === 'undefined') {
    console.error('账号ID无效，实际值:', accountId)
    showError('账号信息无效，请重新选择')
    return
  }
  
  const token = localStorage.getItem('token')
  if (!token) {
    showError('请先登录账号')
    return
  }
  
  let iframe = null
  let cleanupTimeout = null
  
  try {
    const accountIdNum = Number(accountId)
    if (isNaN(accountIdNum) || accountIdNum <= 0) {
      console.error('账号ID不是有效数字:', accountId)
      showError('账号ID格式错误')
      return
    }
    
    const baseUrl = 'http://localhost:8080'
    const url = `${baseUrl}/api/payment/create-order?accountId=${accountIdNum}&rentalDays=${rentalDays}`
    
    console.log('发送支付请求:')
    console.log('- URL:', url)
    console.log('- 账号ID:', accountIdNum)
    console.log('- 租赁天数:', rentalDays)
    console.log('- Token:', token.substring(0, 20) + '...')
    
    showLoading('正在创建订单，请稍候...')
    
    const response = await fetch(url, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })
    
    console.log('响应状态码:', response.status)
    console.log('响应状态文本:', response.statusText)
    
    if (!response.ok) {
      const errorText = await response.text()
      throw new Error(`HTTP错误 ${response.status}: ${errorText}`)
    }
    
    const result = await response.json()
    console.log('响应数据:', result)
    
    if (result.success) {
      console.log('预订单创建成功，订单号:', result.data.orderNo)
      console.log('支付页面HTML长度:', result.data.payPage?.length || 0)
      console.log('支付会话ID:', result.data.sessionId)
      
      if (result.data.sessionId) {
        localStorage.setItem('currentPaymentSession', result.data.sessionId)
        localStorage.setItem('currentOrderNo', result.data.orderNo)
        console.log('已保存支付会话到localStorage')
      }
      
      hideLoading()
      
      iframe = document.createElement('iframe')
      iframe.name = 'alipay_pay_iframe'
      iframe.style.cssText = 'position:fixed;top:0;left:0;width:100%;height:100%;border:none;z-index:9999;background:#fff;'
      
      iframe.onload = () => {
        console.log('支付宝支付页面加载完成')
      }
      
      iframe.onerror = (err) => {
        console.error('支付宝页面加载失败:', err)
        showError('支付宝页面加载失败，请重试')
        safeRemoveElement(iframe)
      }
      
      document.body.appendChild(iframe)
      console.log('iframe 已添加到DOM')
      
      const formContainer = document.createElement('div')
      formContainer.style.display = 'none'
      formContainer.innerHTML = result.data.payPage
      
      const form = formContainer.querySelector('form')
      if (form) {
        console.log('找到支付表单，准备提交')
        
        form.addEventListener('submit', () => {
          console.log('支付宝支付表单正在提交...')
        })
        
        form.target = 'alipay_pay_iframe'
        document.body.appendChild(form)
        form.submit()
        console.log('支付表单已提交')
        
        setTimeout(() => {
          try {
            if (form.parentNode) {
              document.body.removeChild(form)
              console.log('form 已从DOM中移除')
            }
          } catch (err) {
            console.warn('移除form时出错（可能已自动移除）:', err.message)
          }
        }, 100)
        
        const handlePaymentMessage = (event) => {
          const allowedOrigins = ['https://openapi.alipaydev.com', 'https://openapi-sandbox.dl.alipaydev.com']
          console.log('收到消息:', event.data, '来源:', event.origin)
          
          if (allowedOrigins.includes(event.origin) && event.data === 'payment_success') {
            console.log('支付成功消息验证通过')
            window.removeEventListener('message', handlePaymentMessage)
            
            if (cleanupTimeout) {
              clearTimeout(cleanupTimeout)
              cleanupTimeout = null
            }
            
            safeRemoveElement(iframe)
            
            router.push('/payment-success')
          }
        }
        
        window.removeEventListener('message', handlePaymentMessage)
        window.addEventListener('message', handlePaymentMessage)
        
        cleanupTimeout = setTimeout(() => {
          window.removeEventListener('message', handlePaymentMessage)
          console.log('支付流程超时，清理资源')
          safeRemoveElement(iframe)
          
          if (confirm('支付处理时间较长，是否继续等待？')) {
            console.log('用户选择继续等待')
          } else {
            router.push('/personal/orders')
          }
        }, 600000)
        
      } else {
        console.error('支付页面中未找到表单')
        showError('支付页面生成异常，请重试')
        safeRemoveElement(iframe)
        return
      }
      
      setTimeout(() => {
        try {
          if (formContainer.parentNode) {
            document.body.removeChild(formContainer)
            console.log('formContainer 已从DOM中移除')
          }
        } catch (err) {
          console.warn('移除formContainer时出错:', err.message)
        }
      }, 100)
      
    } else {
      console.error('创建预订单失败:', result.message)
      showError('创建订单失败: ' + result.message)
    }
    
  } catch (error) {
    console.error('租用流程异常:', error)
    showError('请求失败: ' + error.message)
    safeRemoveElement(iframe)
  } finally {
    hideLoading()
    console.log('=== 租赁流程结束 ===')
  }
}
const copyToClipboard = (text) => {
  navigator.clipboard.writeText(text).then(() => {
    alert('复制成功');
  }).catch(() => {
    alert('复制失败');
  });
}
// 添加安全的元素移除函数
const safeRemoveElement = (element) => {
  if (!element) {
    console.log('要移除的元素不存在')
    return false
  }
  
  try {
    if (element.parentNode) {
      element.parentNode.removeChild(element)
      console.log('元素已安全移除')
      return true
    } else {
      console.log('元素已无父节点，无需移除')
      return false
    }
  } catch (error) {
    console.warn('安全移除元素时出错:', error.message)
    return false
  }
}

// 显示加载提示
const showLoading = (message = '处理中...') => {
  let loadingEl = document.getElementById('global-loading')
  if (!loadingEl) {
    loadingEl = document.createElement('div')
    loadingEl.id = 'global-loading'
    loadingEl.style.cssText = `
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0,0,0,0.7);
      display: flex;
      justify-content: center;
      align-items: center;
      z-index: 10000;
      color: white;
      font-size: 18px;
    `
    document.body.appendChild(loadingEl)
  }
  
  loadingEl.innerHTML = `
    <div style="text-align: center;">
      <div style="margin-bottom: 20px; font-size: 24px;">⏳</div>
      <div>${message}</div>
    </div>
  `
  loadingEl.style.display = 'flex'
}

// 隐藏加载提示
const hideLoading = () => {
  const loadingEl = document.getElementById('global-loading')
  if (loadingEl) {
    loadingEl.style.display = 'none'
  }
}

onMounted(fetchDetail)
</script>

<style scoped>
/* 🚩 整体背景变亮 */
.detail-page-bright {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #eef1f8 100%);
  padding-bottom: 80px;
  animation: fadeIn 0.8s ease-out;
}
.credentials-box {
  margin-top: 30px;
  padding: 20px;
  background: #f0f9ff;
  border-radius: 16px;
  border: 1px solid #c4e1ff;
  animation: fadeIn 0.5s ease-out;
}

.credential-item {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
  padding: 8px;
  background: white;
  border-radius: 8px;
}

.credential-label {
  font-weight: bold;
  width: 80px;
  color: #1a1a2e;
}

.credential-value {
  flex: 1;
  font-family: monospace;
  background: #f8f9fa;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 0.9rem;
}

.copy-btn {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  border: none;
  padding: 6px 15px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s ease;
}

.copy-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(147, 51, 234, 0.3);
}

.credential-note {
  font-size: 0.85rem;
  color: #ff6b6b;
  margin-top: 10px;
  padding: 8px;
  background: #fff5f5;
  border-radius: 6px;
}
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
.off-shelf-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #f97316, #ea580c);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 1.1rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  letter-spacing: 0.5px;
}

.off-shelf-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 20px rgba(249, 115, 22, 0.3);
}
.header-fixed {
  background: white !important;
  box-shadow: 0 2px 20px rgba(0,0,0,0.08);
  position: sticky;
  top: 0;
  z-index: 100;
  transition: all 0.3s ease;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 120px 20px 0;
  animation: slideUp 0.6s ease-out 0.2s both;
}

@keyframes slideUp {
  from { 
    opacity: 0; 
    transform: translateY(30px); 
  }
  to { 
    opacity: 1; 
    transform: translateY(0); 
  }
}

.main-layout {
  display: grid;
  grid-template-columns: 1fr 450px;
  gap: 40px;
}

/* 左侧大图展示美化 */
.visual-gallery {
  width: 100%;
  animation: slideInLeft 0.6s ease-out 0.3s both;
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

.main-preview {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  position: relative;
  aspect-ratio: 16 / 9;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid white;
  box-shadow: 0 15px 35px rgba(0,0,0,0.1);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.main-preview:hover {
  box-shadow: 0 20px 40px rgba(0,0,0,0.15);
  transform: translateY(-5px);
}

.main-preview img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  transition: transform 0.5s ease;
}

.main-preview:hover img {
  transform: scale(1.02);
}

.img-counter {
  position: absolute;
  bottom: 20px;
  right: 20px;
  background: rgba(0,0,0,0.7);
  backdrop-filter: blur(10px);
  color: white;
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 500;
  letter-spacing: 0.5px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  z-index: 2;
}

.thumbnail-list {
  display: flex;
  gap: 12px;
  margin-top: 20px;
  overflow-x: auto;
  padding-bottom: 10px;
  scrollbar-width: thin;
  scrollbar-color: #9333ea #f0f0f0;
}

.thumbnail-list::-webkit-scrollbar {
  height: 6px;
}

.thumbnail-list::-webkit-scrollbar-track {
  background: #f0f0f0;
  border-radius: 3px;
}

.thumbnail-list::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  border-radius: 3px;
}

.thumb-item {
  width: 100px;
  height: 60px;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  background: white;
  flex-shrink: 0;
  transition: all 0.3s ease;
  position: relative;
}

.thumb-item:hover {
  transform: scale(1.05);
  border-color: rgba(147, 51, 234, 0.3);
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
}

.thumb-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.thumb-item:hover img {
  transform: scale(1.1);
}

.thumb-item.active {
  border-color: #9333ea;
  box-shadow: 0 5px 15px rgba(147, 51, 234, 0.3);
  transform: translateY(-2px);
}

.thumb-item.active:before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border: 2px solid #9333ea;
  border-radius: 10px;
  animation: pulse 2s infinite;
  z-index: 1;
}

@keyframes pulse {
  0%, 100% { 
    opacity: 0.5; 
    transform: scale(1); 
  }
  50% { 
    opacity: 0.8; 
    transform: scale(1.02); 
  }
}

/* 右侧信息面板美化 */
.info-panel {
  background: white;
  padding: 30px;
  border-radius: 20px;
  border: 1px solid #eee;
  height: fit-content;
  box-shadow: 0 10px 30px rgba(0,0,0,0.05);
  animation: slideInRight 0.6s ease-out 0.4s both;
  position: sticky;
  top: 120px;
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

.tag-row {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  animation: fadeIn 0.6s ease-out 0.5s both;
}

.status-tag {
  background: linear-gradient(135deg, #ecfdf5, #d1fae5);
  color: #10b981;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 0.85rem;
  font-weight: 600;
  letter-spacing: 0.5px;
  border: 1px solid rgba(16, 185, 129, 0.2);
  transition: all 0.3s ease;
}

.status-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(16, 185, 129, 0.2);
}

.tag-blue {
  background: linear-gradient(135deg, #eff6ff, #dbeafe);
  color: #3b82f6;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 0.85rem;
  font-weight: 600;
  letter-spacing: 0.5px;
  border: 1px solid rgba(59, 130, 246, 0.2);
  transition: all 0.3s ease;
}

.tag-blue:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(59, 130, 246, 0.2);
}

.asset-title {
  font-size: 1.8rem;
  color: #1a1a2e;
  margin: 15px 0 20px;
  line-height: 1.3;
  font-weight: 700;
  animation: fadeIn 0.6s ease-out 0.6s both;
  position: relative;
  padding-bottom: 10px;
}

.asset-title:after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 60px;
  height: 3px;
  background: linear-gradient(135deg, #9333ea, #f093fb);
  border-radius: 2px;
}

.price-section {
  background: linear-gradient(135deg, #9333ea 0%, #f093fb 100%);
  border-radius: 16px;
  padding: 25px;
  color: white;
  margin-bottom: 30px;
  position: relative;
  overflow: hidden;
  animation: fadeIn 0.6s ease-out 0.7s both;
}

.price-section:before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 1px, transparent 1px);
  background-size: 20px 20px;
  opacity: 0.3;
  animation: float 20s linear infinite;
}

@keyframes float {
  0% { transform: translate(0, 0) rotate(0deg); }
  100% { transform: translate(-20px, -20px) rotate(360deg); }
}

.price-box {
  display: flex;
  align-items: baseline;
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.currency {
  font-size: 1.5rem;
  font-weight: 600;
  opacity: 0.9;
  margin-right: 5px;
}

.amount {
  font-size: 2.8rem;
  font-weight: 800;
  margin: 0 5px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
  letter-spacing: -0.5px;
}

.unit {
  font-size: 1rem;
  opacity: 0.9;
  font-weight: 500;
}

.rent-now-btn {
  width: 100%;
  padding: 16px;
  background: white;
  color: #9333ea;
  border: none;
  border-radius: 12px;
  font-size: 1.1rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  position: relative;
  z-index: 1;
  letter-spacing: 0.5px;
  overflow: hidden;
}

.rent-now-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 20px rgba(255,255,255,0.2);
  background: #fdfdfd;
}

.rent-now-btn:before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transition: 0.5s;
}

.rent-now-btn:hover:before {
  left: 100%;
}

.detail-grid {
  display: grid;
  gap: 20px;
  margin-bottom: 30px;
  animation: fadeIn 0.6s ease-out 0.8s both;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.3s ease;
  border-radius: 10px;
  background: #fafafa;
}

.detail-item:hover {
  background: #f5f5f5;
  transform: translateX(5px);
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
}

.detail-item label {
  color: #666;
  font-weight: 500;
  font-size: 0.95rem;
}

.value {
  font-weight: 700;
  color: #333;
  font-size: 1.1rem;
  background: linear-gradient(135deg, #9333ea, #f093fb);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.tag-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: flex-end;
}

.mini-tag {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
  transition: all 0.3s ease;
  border: 1px solid rgba(147, 51, 234, 0.2);
  white-space: nowrap;
}

.mini-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(147, 51, 234, 0.3);
}

.no-data {
  color: #999;
  font-size: 0.9rem;
  font-style: italic;
}

.description-box {
  margin-top: 25px;
  padding: 20px;
  background: #f9fafb;
  border-radius: 15px;
  border: 1px solid #e5e7eb;
  animation: fadeIn 0.6s ease-out 0.9s both;
  transition: all 0.3s ease;
}

.description-box:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(0,0,0,0.05);
  background: white;
}

.description-box h3 {
  font-size: 1.2rem;
  margin-bottom: 15px;
  color: #1a1a2e;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.desc-text {
  padding: 15px;
  border-radius: 10px;
  color: #666;
  line-height: 1.7;
  font-size: 0.95rem;
  white-space: pre-wrap;
  background: white;
  border: 1px solid #f0f0f0;
}

.security-notice {
  margin-top: 30px;
  padding: 20px;
  border-radius: 12px;
  background: linear-gradient(135deg, #fffbeb, #fef3c7);
  border: 2px solid #f59e0b;
  color: #b45309;
  font-size: 0.9rem;
  animation: fadeIn 0.6s ease-out 1s both;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.security-notice:hover {
  transform: translateX(5px);
  box-shadow: 0 5px 15px rgba(245, 158, 11, 0.2);
}

.security-notice:before {
  content: '⚠️';
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 1.5rem;
  opacity: 0.2;
}

.loading-state {
  text-align: center;
  padding-top: 150px;
  color: #999;
  animation: fadeIn 0.6s ease-out;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #9333ea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
  box-shadow: 0 0 20px rgba(147, 51, 234, 0.2);
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.shadow-sm {
  box-shadow: 0 4px 20px rgba(0,0,0,0.05);
}

/* === 新增：弹窗样式（与Home.vue相同） === */
.rental-dialog-overlay,
.error-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(5px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10000;
  animation: fadeIn 0.3s ease-out;
}

.rental-dialog-modern {
  background: white;
  border-radius: 20px;
  width: 90%;
  max-width: 400px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.2);
  overflow: hidden;
  animation: scaleIn 0.3s ease-out;
}

@keyframes scaleIn {
  from { 
    opacity: 0; 
    transform: scale(0.9); 
  }
  to { 
    opacity: 1; 
    transform: scale(1); 
  }
}

.dialog-header-modern {
  background: linear-gradient(135deg, #9333ea 0%, #f093fb 100%);
  padding: 25px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(255,255,255,0.2);
}

.dialog-header-modern h3 {
  margin: 0;
  color: white;
  font-size: 1.3rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.dialog-close-modern {
  color: white;
  font-size: 24px;
  cursor: pointer;
  font-weight: 300;
  transition: transform 0.2s;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255,255,255,0.1);
}

.dialog-close-modern:hover {
  transform: scale(1.1);
  background: rgba(255,255,255,0.2);
}

.dialog-body-modern {
  padding: 30px 25px;
  text-align: center;
}

.dialog-icon {
  font-size: 3.5rem;
  margin-bottom: 20px;
  color: #9333ea;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { 
    opacity: 1; 
    transform: scale(1); 
  }
  50% { 
    opacity: 0.8; 
    transform: scale(1.1); 
  }
}

.dialog-hint-modern {
  color: #666;
  margin-bottom: 25px;
  font-size: 1rem;
  font-weight: 500;
  line-height: 1.5;
}

.input-group-modern {
  position: relative;
  margin: 20px 0;
}

.modern-input {
  width: 100%;
  background: #f8f9fa;
  border: 2px solid #e9ecef;
  border-radius: 10px;
  padding: 16px 60px 16px 20px;
  font-size: 1.3rem;
  color: #333;
  text-align: center;
  font-weight: 700;
  transition: all 0.3s;
  outline: none;
}

.modern-input:focus {
  border-color: #9333ea;
  box-shadow: 0 0 0 3px rgba(147, 51, 234, 0.1);
  background: white;
}

.input-unit-modern {
  position: absolute;
  right: 20px;
  top: 50%;
  transform: translateY(-50%);
  color: #9333ea;
  font-weight: 700;
  font-size: 1rem;
}

.quick-days-modern {
  margin-top: 25px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
  align-items: center;
}

.quick-label-modern {
  color: #666;
  font-size: 0.9rem;
  font-weight: 500;
  margin-right: 8px;
}

.quick-day-btn-modern {
  background: white;
  border: 2px solid #e9ecef;
  color: #666;
  padding: 8px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 0.9rem;
  font-weight: 500;
}

.quick-day-btn-modern:hover {
  background: #9333ea;
  color: white;
  border-color: #9333ea;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(147, 51, 234, 0.2);
}

.dialog-footer-modern {
  display: flex;
  gap: 12px;
  padding: 20px 25px;
  background: #f8f9fa;
  border-top: 1px solid #e9ecef;
}

.dialog-btn-modern {
  flex: 1;
  padding: 14px;
  border: none;
  border-radius: 10px;
  font-weight: 700;
  cursor: pointer;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  transition: all 0.3s;
  font-size: 0.95rem;
}

.cancel-btn-modern {
  background: white;
  color: #666;
  border: 2px solid #e9ecef;
}

.cancel-btn-modern:hover {
  background: #f8f9fa;
  border-color: #ccc;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.confirm-btn-modern {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  border: 2px solid #9333ea;
}

.confirm-btn-modern:hover {
  background: linear-gradient(135deg, #8a2be2, #da70d6);
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(147, 51, 234, 0.3);
}

/* === 错误弹窗 === */
.error-dialog-modern {
  background: white;
  border-radius: 20px;
  width: 90%;
  max-width: 350px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.2);
  overflow: hidden;
  animation: scaleIn 0.3s ease-out;
  border-top: 4px solid #ff6b6b;
}

.error-header-modern {
  background: linear-gradient(135deg, #ff6b6b, #ee5a52);
  padding: 25px;
  text-align: center;
  border-bottom: 1px solid rgba(255,255,255,0.2);
}

.error-icon-modern {
  font-size: 2.5rem;
  display: block;
  margin-bottom: 15px;
  color: white;
}

.error-header-modern h3 {
  margin: 0;
  color: white;
  font-size: 1.2rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.error-body-modern {
  padding: 30px 25px;
  text-align: center;
}

.error-body-modern p {
  color: #333;
  margin: 0;
  font-size: 1rem;
  line-height: 1.6;
  font-weight: 500;
}

.error-footer-modern {
  padding: 20px 25px;
  text-align: center;
  background: #f8f9fa;
  border-top: 1px solid #e9ecef;
}

.error-close-btn-modern {
  background: linear-gradient(135deg, #ff6b6b, #ee5a52);
  color: white;
  border: none;
  padding: 12px 40px;
  border-radius: 10px;
  font-weight: 700;
  cursor: pointer;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  transition: all 0.3s;
  font-size: 0.95rem;
  min-width: 120px;
}

.error-close-btn-modern:hover {
  background: linear-gradient(135deg, #ff5252, #e74c3c);
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 107, 107, 0.3);
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .main-layout {
    grid-template-columns: 1fr;
    gap: 30px;
  }
  
  .info-panel {
    position: static;
  }
}

@media (max-width: 768px) {
  .container {
    padding: 100px 15px 0;
  }
  
  .main-layout {
    gap: 25px;
  }
  
  .asset-title {
    font-size: 1.6rem;
  }
  
  .amount {
    font-size: 2.4rem;
  }
  
  .thumb-item {
    width: 80px;
    height: 50px;
  }
  
  .dialog-footer-modern {
    flex-direction: column;
  }
  
  .quick-days-modern {
    flex-direction: column;
    align-items: stretch;
  }
  
  .quick-day-btn-modern {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .container {
    padding: 90px 10px 0;
  }
  
  .info-panel {
    padding: 20px;
  }
  
  .price-section {
    padding: 20px;
  }
  
  .amount {
    font-size: 2rem;
  }
  
  .rent-now-btn {
    padding: 14px;
    font-size: 1rem;
  }
  
  .rental-dialog-modern,
  .error-dialog-modern {
    width: 95%;
  }
}
</style>