<template>
  <div class="home-container-bright fade-in">
    <Header class="header-white" />
    
    <!-- 租赁天数输入弹窗（与AccountDetail共享） -->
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

    <!-- 错误提示弹窗 -->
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
    
    <main class="main-content-modern">
      <section class="hero-section-modern">
        <div class="container-modern">
          <h1 class="title-modern">三角洲行动战术资产平台</h1>
          <p class="subtitle-modern">安全、便捷的战术资产托管服务，让您轻松体验高端资产</p>
          
          <div class="search-box-modern shadow-lg">
            <div class="search-row-modern">
              <input 
                type="text" 
                v-model="searchKeyword"
                @keyup.enter="performSearch"
                placeholder="搜索标题、武器、皮肤关键词..."
                class="search-input-modern"
              />
              <button class="search-btn-modern" @click="performSearch">
                <span class="search-icon">🔍</span> 搜索资产
              </button>
            </div>

            <div class="filter-row-modern">
              <div class="filter-group-modern">
                <label>💰 价格区间：</label>
                <select v-model="priceRange" class="select-modern">
                  <option value="">全部价格</option>
                  <option value="0-100">¥0-100</option>
                  <option value="101-300">¥101-300</option>
                  <option value="300+">¥300以上</option>
                </select>
              </div>

              <div class="filter-group-modern">
                <label>🏷️ 特权筛选：</label>
                <div class="tag-selector-modern">
                  <button 
                    v-for="tag in allTags" 
                    :key="tag"
                    :class="{ 'active-modern': selectedTags.includes(tag) }"
                    @click="toggleTag(tag)"
                    class="tag-btn-modern"
                  >
                    {{ tag }}
                  </button>
                </div>
              </div>

              <button @click="resetFilters" class="reset-btn-modern">
                <span class="reset-icon">🔄</span> 重置筛选
              </button>
            </div>

            <!-- 搜索提示 -->
            <div v-if="searchKeyword && searchSuggestions.length > 0" class="search-suggestions-modern">
              <div class="suggestion-title-modern">搜索建议：</div>
              <div class="suggestion-tags-modern">
                <span 
                  v-for="suggestion in searchSuggestions" 
                  :key="suggestion"
                  class="suggestion-tag-modern"
                  @click="selectSuggestion(suggestion)"
                >
                  {{ suggestion }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </section>
      
      <section class="stats-section-modern">
        <div class="container-modern">
          <div class="stats-grid-modern">
            <div class="stat-card-modern" v-for="stat in stats" :key="stat.label">
              <div class="stat-icon-modern">{{ stat.icon }}</div>
              <h3 class="stat-value-modern">{{ stat.value }}</h3>
              <p class="stat-label-modern">{{ stat.label }}</p>
            </div>
          </div>
        </div>
      </section>
      
      <section class="accounts-section-modern">
        <div class="container-modern">
          <div class="section-header-modern">
            <h2 class="section-title-modern">
              {{ searchKeyword ? `🔍 搜索结果 (${filteredAccounts.length})` : '🔥 热门推荐' }}
            </h2>
            <button class="view-all-btn-modern" @click="goToMarket">
              查看全部 <span class="arrow-icon">⚡</span>
            </button>
          </div>

          <div v-if="loading" class="loading-box-modern">
            <div class="loading-spinner-modern"></div>
            <p>数据同步中...</p>
          </div>
          
          <div v-else-if="filteredAccounts.length === 0" class="no-results-modern">
            <div class="no-results-icon-modern">🔍</div>
            <h3>未找到匹配的资产</h3>
            <p>尝试使用其他关键词或调整筛选条件</p>
            <button class="reset-search-btn-modern" @click="resetFilters">重置搜索</button>
          </div>
          
          <div v-else class="accounts-grid-modern">
            <div 
              v-for="account in filteredHotAccounts" 
              :key="account.id" 
              class="account-card-modern"
              @click="viewDetail(account.id)"
            >
              <div class="card-image-modern" :style="{ backgroundImage: `url(${getAccountImage(account)})` }">
                <div class="image-overlay-modern"></div>
                <div class="price-tag-modern">
                  <span class="price-currency">¥</span>
                  <span class="price-amount">{{ account.price }}</span>
                  <span class="price-unit">/日</span>
                </div>
                <div class="hot-badge-modern" v-if="account.price < 100">🔥 热销</div>
              </div>
              
              <div class="card-content-modern">
                <h3 class="card-title-modern" v-html="highlightSearchKeyword(account.title)"></h3>
                <div class="tags-row-modern">
                  <span 
                    v-for="tag in account.tags" 
                    :key="tag" 
                    class="tag-pill-modern"
                    :class="{ 'highlight-tag-modern': isTagMatch(tag) }"
                  >
                    <span class="tag-icon-modern">🎯</span>{{ tag }}
                  </span>
                </div>
                <div class="card-bottom-modern">
                  <div class="asset-info-modern">
                    <span class="lvl-badge-modern">💎 哈夫币：{{ account.gameLevel }}M</span>
                    <span class="trust-badge-modern">🛡️ 平台托管</span>
                  </div>
                  <button 
  v-if="account.userId !== currentUserId" 
  class="rent-btn-modern" 
  @click.stop="openRentalDialog(account.id)"
>
  <span class="rent-icon">⚡</span> 立即租用
</button>
<button 
  v-else 
  class="off-shelf-btn-modern" 
  @click.stop="offShelf(account.id)"
>
  <span class="off-icon">🗑️</span> 下架
</button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
      
      <section class="publish-cta-modern container-modern">
        <div class="cta-inner-modern shadow-lg">
          <div class="cta-text-modern">
            <h2>🎮 想出租你的神号？</h2>
            <p>官方托管，到账极速，安全无忧</p>
            <div class="feature-list-modern">
              <span>🛡️ 平台担保</span>
              <span>⚡ 极速到账</span>
              <span>🔒 安全加密</span>
            </div>
          </div>
          <button class="publish-btn-big-modern" @click="goToPublish">
            <span class="publish-icon">⚡</span> 立即发布账号
          </button>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import Header from '../components/Header.vue'

const router = useRouter()
const loading = ref(true)
const allTags = ['有刀皮', '干员红皮', '传说枪皮', '全干员', '纯币50M','纯币75M','纯币100M']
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
const offShelf = async (accountId) => {
  if (!confirm('确定要下架此账号吗？下架后其他用户将无法租用。')) return

  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录')
    return
  }

  try {
    const response = await fetch(`http://localhost:8080/api/accounts/${accountId}/off-shelf`, {
      method: 'PUT',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })
    const result = await response.json()
    if (result.success) {
      alert('下架成功')
      // 刷新列表
      await fetchAccounts()
    } else {
      alert('下架失败：' + result.message)
    }
  } catch (error) {
    console.error('下架失败', error)
    alert('下架失败，请稍后重试')
  }
}

onMounted(() => {
  currentUserId.value = getCurrentUserId()
  fetchAccounts()
})
// 弹窗相关状态
const showRentalDialog = ref(false)
const showErrorDialog = ref(false)
const rentalDaysInput = ref('1')
const errorMessage = ref('')
const currentAccountId = ref(null)

// 统计数据显示
const stats = computed(() => [
  { icon: '🎯', value: filteredAccounts.value.length, label: '匹配资产数' },
  { icon: '💰', value: `¥${averagePrice.value}`, label: '平均单价' },
  { icon: '⚡', value: searchKeyword.value ? '搜索结果' : '24h', label: searchKeyword.value ? '关键词匹配' : '极速到账' }
])

// 默认图片 - 留空接口，后续从资源读取
const defaultImages = [
  '', // 图片1 - 留空
  '', // 图片2 - 留空
  '', // 图片3 - 留空
  '', // 图片4 - 留空
  ''  // 图片5 - 留空
]

const allAccounts = ref([])
const searchKeyword = ref('')
const priceRange = ref('')
const selectedTags = ref([])

// 搜索建议
const searchSuggestions = computed(() => {
  if (!searchKeyword.value || searchKeyword.value.length < 2) return []
  
  const keyword = searchKeyword.value.toLowerCase()
  const suggestions = new Set()
  
  allAccounts.value.forEach(account => {
    if (account.title.toLowerCase().includes(keyword)) {
      const words = account.title.split(' ')
      words.forEach(word => {
        if (word.toLowerCase().includes(keyword) && word.length >= 2) {
          suggestions.add(word)
        }
      })
    }
  })
  
  allTags.forEach(tag => {
    if (tag.toLowerCase().includes(keyword)) {
      suggestions.add(tag)
    }
  })
  
  return Array.from(suggestions).slice(0, 5)
})

// 获取账号图片
const getAccountImage = (account) => {
  if (account.imageUrls && account.imageUrls.trim()) {
    return account.imageUrls.startsWith('http') 
      ? account.imageUrls.split(',')[0] 
      : `http://localhost:8080${account.imageUrls.split(',')[0]}`
  }
  // 返回随机的默认图片（当前留空，后续从资源读取）
  const randomIndex = Math.floor(Math.random() * defaultImages.length)
  return defaultImages[randomIndex] || 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjIyNSIgdmlld0JveD0iMCAwIDQwMCAyMjUiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PHJlY3Qgd2lkdGg9IjQwMCIgaGVpZ2h0PSIyMjUiIGZpbGw9IiNGNUY1RjUiIHJ4PSI4Ii8+PGcgZmlsbD0iI0NDRENERCI+PHJlY3QgeD0iMTAwIiB5PSI1MCIgd2lkdGg9IjIwMCIgaGVpZ2h0PSIyNSIgcng9IjQuNSIvPjxyZWN0IHg9IjUwIiB5PSIxMDAiIHdpZHRoPSIzMDAiIGhlaWdodD0iMjAiIHJ4PSI0Ii8+PC9nPjx0ZXh0IHg9IjIwMCIgeT0iMTQwIiBmaWxsPSIjOTk5IiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMTYiIHRleHQtYW5jaG9yPSJtaWRkbGUiPkltYWdlIFBsYWNlaG9sZGVyPC90ZXh0Pjwvc3ZnPg=='
}

const fetchAccounts = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/accounts/list')
    allAccounts.value = res.data.map(acc => ({
      ...acc,
      displayImage: getAccountImage(acc),
      tags: acc.tags ? acc.tags.split(',') : []
    }))
  } finally {
    loading.value = false
  }
}

// 检查标签是否匹配搜索关键词
const isTagMatch = (tag) => {
  if (!searchKeyword.value) return false
  return tag.toLowerCase().includes(searchKeyword.value.toLowerCase())
}

// 高亮显示搜索关键词
const highlightSearchKeyword = (text) => {
  if (!searchKeyword.value) return text
  
  const keyword = searchKeyword.value.toLowerCase()
  const textLower = text.toLowerCase()
  
  if (!textLower.includes(keyword)) return text
  
  const startIndex = textLower.indexOf(keyword)
  const endIndex = startIndex + keyword.length
  
  return (
    text.substring(0, startIndex) +
    '<span class="highlight-modern">' +
    text.substring(startIndex, endIndex) +
    '</span>' +
    text.substring(endIndex)
  )
}

// 模糊匹配函数
const fuzzyMatch = (text, keyword) => {
  if (!keyword) return true
  
  const textLower = text.toLowerCase()
  const keywordLower = keyword.toLowerCase()
  
  if (textLower.includes(keywordLower)) return true
  
  const textWords = textLower.split(/[\s\-_]+/)
  const keywordWords = keywordLower.split(/[\s\-_]+/)
  
  return keywordWords.some(kw => 
    textWords.some(tw => tw.includes(kw))
  )
}

const filteredAccounts = computed(() => {
  return allAccounts.value.filter(acc => {
    let matchPrice = true
    if (priceRange.value === '0-100') matchPrice = acc.price <= 100
    else if (priceRange.value === '101-300') matchPrice = acc.price > 100 && acc.price <= 300
    else if (priceRange.value === '300+') matchPrice = acc.price > 300
    
    const matchTags = selectedTags.value.every(t => acc.tags.includes(t))
    
    let matchSearch = true
    if (searchKeyword.value) {
      const titleMatch = fuzzyMatch(acc.title, searchKeyword.value)
      const tagMatch = acc.tags.some(tag => fuzzyMatch(tag, searchKeyword.value))
      const descMatch = acc.description ? fuzzyMatch(acc.description, searchKeyword.value) : false
      
      matchSearch = titleMatch || tagMatch || descMatch
    }
    
    return matchPrice && matchTags && matchSearch
  })
})

const filteredHotAccounts = computed(() => {
  if (searchKeyword.value) {
    return filteredAccounts.value
  }
  return filteredAccounts.value.slice(0, 8)
})

const averagePrice = computed(() => {
  if (!filteredAccounts.value.length) return 0
  const sum = filteredAccounts.value.reduce((s, a) => s + Number(a.price), 0)
  return (sum / filteredAccounts.value.length).toFixed(0)
})

const toggleTag = (tag) => {
  const i = selectedTags.value.indexOf(tag)
  if (i > -1) selectedTags.value.splice(i, 1); else selectedTags.value.push(tag)
}

const resetFilters = () => { 
  searchKeyword.value = ''; 
  priceRange.value = ''; 
  selectedTags.value = [] 
}

// 执行搜索
const performSearch = () => {
  if (searchKeyword.value.trim()) {
    console.log('执行搜索:', searchKeyword.value)
  }
}

// 选择搜索建议
const selectSuggestion = (suggestion) => {
  searchKeyword.value = suggestion
}

const viewDetail = (id) => router.push(`/account/${id}`)

// 弹窗控制方法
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

// 处理租赁逻辑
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

const goToMarket = () => router.push('/market')
const goToPublish = () => router.push('/publish')

onMounted(() => {
  fetchAccounts()
})
</script>

<style scoped>
/* === 全局样式 === */
.home-container-bright {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #eef1f8 100%);
  padding-bottom: 80px;
  animation: fadeIn 0.8s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.header-white {
  background: white !important;
  box-shadow: 0 2px 20px rgba(0,0,0,0.08);
  position: sticky;
  top: 0;
  z-index: 100;
  transition: all 0.3s ease;
}

.container-modern {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.main-content-modern {
  padding-top: 100px;
}

/* === Hero区域 === */
.hero-section-modern {
  padding: 40px 0 30px;
  text-align: center;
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

.title-modern {
  font-size: 2.8rem;
  color: #1a1a2e;
  font-weight: 800;
  margin-bottom: 15px;
  background: linear-gradient(135deg, #9333ea, #f093fb);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
}

.subtitle-modern {
  color: #666;
  font-size: 1.1rem;
  max-width: 600px;
  margin: 0 auto 30px;
  line-height: 1.6;
  font-weight: 400;
}

/* === 搜索框 === */
.search-box-modern {
  background: white;
  border-radius: 20px;
  padding: 30px;
  border: 1px solid #eee;
  margin-top: 20px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.05);
  animation: slideUp 0.6s ease-out 0.3s both;
}

.search-row-modern {
  display: flex;
  gap: 15px;
  margin-bottom: 25px;
}

.search-input-modern {
  flex: 1;
  background: #f8f9fa;
  border: 2px solid #e9ecef;
  padding: 16px 24px;
  border-radius: 12px;
  outline: none;
  font-size: 1rem;
  color: #333;
  transition: all 0.3s ease;
}

.search-input-modern:focus {
  border-color: #9333ea;
  box-shadow: 0 0 0 4px rgba(147, 51, 234, 0.1);
  background: white;
}

.search-input-modern::placeholder {
  color: #999;
}

.search-btn-modern {
  background: linear-gradient(135deg, #9333ea 0%, #f093fb 100%);
  color: white;
  border: none;
  padding: 0 40px;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
  font-size: 1rem;
  white-space: nowrap;
}

.search-btn-modern:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(147, 51, 234, 0.3);
  background: linear-gradient(135deg, #8a2be2 0%, #da70d6 100%);
}

.search-icon {
  font-size: 1.1rem;
}

.filter-row-modern {
  display: flex;
  align-items: center;
  gap: 20px;
  border-top: 1px solid #f0f0f0;
  padding-top: 20px;
  flex-wrap: wrap;
}

.filter-group-modern {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 200px;
}

.filter-group-modern label {
  color: #666;
  font-weight: 500;
  font-size: 0.95rem;
  white-space: nowrap;
}

.select-modern {
  background: white;
  border: 2px solid #e9ecef;
  color: #333;
  padding: 10px 15px;
  border-radius: 8px;
  cursor: pointer;
  outline: none;
  transition: all 0.3s ease;
  font-size: 0.95rem;
  min-width: 120px;
}

.select-modern:focus {
  border-color: #9333ea;
  box-shadow: 0 0 0 3px rgba(147, 51, 234, 0.1);
}

.tag-selector-modern {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  flex: 1;
}

.tag-btn-modern {
  background: white;
  border: 2px solid #e9ecef;
  color: #666;
  padding: 6px 15px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.85rem;
  font-weight: 500;
  white-space: nowrap;
}

.tag-btn-modern:hover {
  border-color: #9333ea;
  color: #9333ea;
  transform: translateY(-2px);
}

.tag-btn-modern.active-modern {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  border-color: #9333ea;
  box-shadow: 0 4px 12px rgba(147, 51, 234, 0.2);
}

.reset-btn-modern {
  background: none;
  border: 2px solid #e9ecef;
  color: #9333ea;
  padding: 8px 20px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 0.9rem;
  margin-left: auto;
}

.reset-btn-modern:hover {
  background: #9333ea;
  color: white;
  border-color: #9333ea;
  transform: translateY(-2px);
}

.reset-icon {
  font-size: 0.9rem;
}

/* === 搜索建议 === */
.search-suggestions-modern {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
  animation: fadeIn 0.3s ease-out;
}

.suggestion-title-modern {
  color: #666;
  font-size: 0.9rem;
  margin-bottom: 10px;
  font-weight: 500;
}

.suggestion-tags-modern {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.suggestion-tag-modern {
  background: rgba(147, 51, 234, 0.1);
  color: #9333ea;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 0.85rem;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(147, 51, 234, 0.2);
  font-weight: 500;
}

.suggestion-tag-modern:hover {
  background: rgba(147, 51, 234, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(147, 51, 234, 0.1);
}

.highlight-modern {
  background-color: rgba(212, 175, 55, 0.3);
  color: #9333ea;
  padding: 0 2px;
  border-radius: 2px;
  font-weight: bold;
}

.highlight-tag-modern {
  background-color: rgba(147, 51, 234, 0.2) !important;
  border-color: #9333ea !important;
  color: #9333ea !important;
  font-weight: bold;
}

/* === 统计卡片 === */
.stats-section-modern {
  margin: 40px 0;
  animation: slideUp 0.6s ease-out 0.4s both;
}

.stats-grid-modern {
  display: flex;
  gap: 20px;
  justify-content: center;
}

.stat-card-modern {
  background: white;
  padding: 30px 20px;
  border-radius: 16px;
  flex: 1;
  text-align: center;
  border: 1px solid #eee;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
  transition: all 0.3s ease;
  max-width: 300px;
}

.stat-card-modern:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.1);
  border-color: #9333ea;
}

.stat-icon-modern {
  font-size: 2.5rem;
  margin-bottom: 15px;
  opacity: 0.9;
}

.stat-value-modern {
  font-size: 2.2rem;
  color: #1a1a2e;
  margin: 5px 0;
  font-weight: 800;
  background: linear-gradient(135deg, #9333ea, #f093fb);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label-modern {
  color: #666;
  margin: 5px 0 0;
  font-size: 0.95rem;
  font-weight: 500;
}

/* === 加载动画 === */
.loading-box-modern {
  padding: 60px 0;
  text-align: center;
  color: #666;
  animation: fadeIn 0.6s ease-out;
}

.loading-spinner-modern {
  width: 50px;
  height: 50px;
  border: 3px solid rgba(147, 51, 234, 0.1);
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

/* === 无结果提示 === */
.no-results-modern {
  padding: 60px 0;
  text-align: center;
  color: #666;
  animation: fadeIn 0.6s ease-out;
}

.no-results-icon-modern {
  font-size: 4rem;
  margin-bottom: 20px;
  opacity: 0.5;
  color: #9333ea;
}

.no-results-modern h3 {
  color: #1a1a2e;
  margin-bottom: 10px;
  font-size: 1.5rem;
  font-weight: 700;
}

.no-results-modern p {
  color: #666;
  margin-bottom: 20px;
  font-size: 1rem;
}

.reset-search-btn-modern {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  border: none;
  padding: 12px 30px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.95rem;
}

.reset-search-btn-modern:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(147, 51, 234, 0.3);
  background: linear-gradient(135deg, #8a2be2, #da70d6);
}

/* === 账号卡片 === */
.accounts-section-modern {
  margin-top: 40px;
  animation: slideUp 0.6s ease-out 0.5s both;
}

.section-header-modern {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.section-title-modern {
  font-size: 1.8rem;
  color: #1a1a2e;
  font-weight: 700;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.view-all-btn-modern {
  background: white;
  border: 2px solid #9333ea;
  color: #9333ea;
  padding: 10px 24px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.95rem;
}

.view-all-btn-modern:hover {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  transform: translateX(5px);
  box-shadow: 0 8px 20px rgba(147, 51, 234, 0.2);
}

.arrow-icon {
  font-size: 1.1rem;
  transition: transform 0.3s ease;
}

.view-all-btn-modern:hover .arrow-icon {
  transform: translateX(3px);
}

.accounts-grid-modern {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 25px;
  margin-top: 20px;
}

.account-card-modern {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #eee;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
  display: flex;
  flex-direction: column;
  height: 100%;
}

.account-card-modern:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(0,0,0,0.1);
  border-color: #9333ea;
}

.card-image-modern {
  height: 180px;
  background-size: cover;
  background-position: center;
  background-color: #f8f9fa;
  position: relative;
  border-bottom: 1px solid #eee;
}

.image-overlay-modern {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, transparent 50%, rgba(0,0,0,0.3) 100%);
}

.price-tag-modern {
  position: absolute;
  bottom: 15px;
  right: 15px;
  background: linear-gradient(135deg, #9333ea 0%, #f093fb 100%);
  color: white;
  padding: 8px 16px;
  border-radius: 8px;
  font-weight: 700;
  font-size: 1.3rem;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  border: 1px solid rgba(255,255,255,0.2);
  display: flex;
  align-items: baseline;
  gap: 2px;
  z-index: 2;
}

.price-currency {
  font-size: 0.9rem;
  opacity: 0.9;
  font-weight: 600;
}

.price-amount {
  font-weight: 800;
  margin: 0 2px;
}

.price-unit {
  font-size: 0.7rem;
  opacity: 0.8;
  font-weight: 500;
  margin-left: 2px;
}

.hot-badge-modern {
  position: absolute;
  top: 15px;
  left: 15px;
  background: linear-gradient(135deg, #ff6b6b, #ee5a52);
  color: white;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  z-index: 2;
  border: 1px solid rgba(255,255,255,0.3);
  box-shadow: 0 2px 8px rgba(238, 90, 82, 0.3);
}

.card-content-modern {
  padding: 20px;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.card-title-modern {
  margin: 0 0 12px;
  font-size: 1.1rem;
  color: #1a1a2e;
  font-weight: 700;
  line-height: 1.4;
  min-height: 3em;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.tags-row-modern {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 15px;
  min-height: 2.5em;
}

.tag-pill-modern {
  font-size: 0.7rem;
  background: #f8f9fa;
  color: #9333ea;
  padding: 4px 10px;
  border-radius: 4px;
  border: 1px solid rgba(147, 51, 234, 0.2);
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  gap: 3px;
  white-space: nowrap;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.tag-icon-modern {
  font-size: 0.6rem;
  opacity: 0.8;
}

.card-bottom-modern {
  margin-top: auto;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.asset-info-modern {
  display: flex;
  flex-direction: column;
  gap: 5px;
  flex: 1;
  min-width: 0;
}

.lvl-badge-modern {
  color: #9333ea;
  font-weight: 600;
  font-size: 0.85rem;
  display: flex;
  align-items: center;
  gap: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.trust-badge-modern {
  color: #10b981;
  font-size: 0.75rem;
  display: flex;
  align-items: center;
  gap: 5px;
  font-weight: 500;
  white-space: nowrap;
}

.rent-btn-modern {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.9rem;
  white-space: nowrap;
  flex-shrink: 0;
}

.rent-btn-modern:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 20px rgba(147, 51, 234, 0.3);
  background: linear-gradient(135deg, #8a2be2, #da70d6);
}

.rent-icon {
  font-size: 1rem;
}

/* === CTA区域 === */
.publish-cta-modern {
  margin-top: 60px;
  animation: slideUp 0.6s ease-out 0.6s both;
}

.cta-inner-modern {
  background: white;
  padding: 40px;
  border-radius: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1px solid #eee;
  box-shadow: 0 4px 20px rgba(0,0,0,0.05);
  transition: all 0.3s ease;
}

.cta-inner-modern:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 30px rgba(0,0,0,0.1);
  border-color: #9333ea;
}

.cta-text-modern h2 {
  margin: 0;
  color: #1a1a2e;
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 10px;
  font-family: 'Arial Black', 'Segoe UI', sans-serif;
  display: flex;
  align-items: center;
  gap: 10px;
}

.cta-text-modern p {
  margin: 10px 0 15px;
  color: #666;
  font-size: 1rem;
  font-weight: 400;
}

.feature-list-modern {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
  margin-top: 15px;
}

.feature-list-modern span {
  background: rgba(147, 51, 234, 0.1);
  color: #9333ea;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
  gap: 5px;
  border: 1px solid rgba(147, 51, 234, 0.2);
  font-weight: 500;
}

.publish-btn-big-modern {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  border: none;
  padding: 16px 40px;
  border-radius: 12px;
  font-weight: 700;
  cursor: pointer;
  font-size: 1.1rem;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.publish-btn-big-modern:hover {
  transform: scale(1.05);
  box-shadow: 0 12px 25px rgba(147, 51, 234, 0.3);
  background: linear-gradient(135deg, #8a2be2, #da70d6);
}

.publish-icon {
  font-size: 1.2rem;
}

/* === 弹窗样式（统一风格） === */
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
.off-shelf-btn-modern {
  background: linear-gradient(135deg, #f97316, #ea580c);
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.9rem;
  white-space: nowrap;
  flex-shrink: 0;
}

.off-shelf-btn-modern:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 20px rgba(249, 115, 22, 0.3);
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

.shadow-lg {
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
}

/* === 响应式设计 === */
@media (max-width: 1024px) {
  .stats-grid-modern {
    gap: 15px;
  }
  
  .accounts-grid-modern {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 20px;
  }
  
  .cta-inner-modern {
    flex-direction: column;
    gap: 25px;
    text-align: center;
  }
  
  .feature-list-modern {
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .main-content-modern {
    padding-top: 80px;
  }
  
  .title-modern {
    font-size: 2.2rem;
  }
  
  .search-row-modern {
    flex-direction: column;
  }
  
  .search-btn-modern {
    width: 100%;
    justify-content: center;
    padding: 16px;
  }
  
  .filter-row-modern {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .filter-group-modern {
    width: 100%;
    justify-content: space-between;
  }
  
  .reset-btn-modern {
    margin-left: 0;
    width: 100%;
    justify-content: center;
  }
  
  .stats-grid-modern {
    flex-direction: column;
    align-items: center;
  }
  
  .stat-card-modern {
    width: 100%;
    max-width: 100%;
  }
  
  .section-header-modern {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .view-all-btn-modern {
    align-self: flex-start;
  }
  
  .accounts-grid-modern {
    grid-template-columns: repeat(auto-fill, minmax(100%, 1fr));
  }
  
  .card-image-modern {
    height: 200px;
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
  .title-modern {
    font-size: 1.8rem;
  }
  
  .subtitle-modern {
    font-size: 1rem;
  }
  
  .search-box-modern {
    padding: 20px;
  }
  
  .section-title-modern {
    font-size: 1.5rem;
  }
  
  .price-tag-modern {
    padding: 6px 12px;
    font-size: 1.1rem;
  }
  
  .card-content-modern {
    padding: 15px;
  }
  
  .card-title-modern {
    font-size: 1rem;
  }
  
  .cta-inner-modern {
    padding: 25px 20px;
  }
  
  .cta-text-modern h2 {
    font-size: 1.5rem;
  }
  
  .publish-btn-big-modern {
    padding: 14px 25px;
    font-size: 1rem;
  }
  
  .rental-dialog-modern,
  .error-dialog-modern {
    width: 95%;
  }
}
</style>