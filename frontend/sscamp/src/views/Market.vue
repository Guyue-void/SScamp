<template>
  <div class="market-page-light">
    <Header class="header-white" />
    
    <div class="container market-layout">
      <aside class="sidebar shadow-sm">
        <div class="sidebar-header">
          <span class="icon">🔍</span>
          <h3>战术资产筛选</h3>
        </div>

        <div class="sidebar-section">
          <label class="section-label">资产特征 (可多选)</label>
          <div class="tag-grid">
            <button 
              v-for="tag in allAvailableTags" 
              :key="tag"
              :class="{ 'active': selectedTags.includes(tag) }"
              @click="toggleTag(tag)"
              class="tag-btn"
            >
              {{ tag }}
            </button>
          </div>
        </div>

        <div class="sidebar-section">
          <label class="section-label">排序方式</label>
          <select v-model="sortRule" class="modern-select">
            <option value="newest">🕒 最新发布</option>
            <option value="price_asc">💰 租金：从低到高</option>
            <option value="price_desc">💰 租金：从高到低</option>
            <option value="coin_desc">🪙 哈夫币：从多到少</option>
          </select>
        </div>

        <div class="sidebar-section">
          <label class="section-label">租金区间 (元)</label>
          <div class="price-inputs">
            <input type="number" v-model="minPrice" placeholder="最小" />
            <span>-</span>
            <input type="number" v-model="maxPrice" placeholder="最大" />
          </div>
        </div>

        <button class="reset-all-btn" @click="resetFilters">重置所有筛选</button>
      </aside>

      <main class="content-area">
        <div class="content-top">
          <div class="result-count">
            共找到 <span>{{ filteredAccounts.length }}</span> 件符合条件的资产
          </div>
        </div>

        <div v-if="loading" class="loading-container">
          <div class="loader"></div>
          <p>正在检索实时资产库...</p>
        </div>

        <div v-else-if="filteredAccounts.length === 0" class="empty-placeholder">
          <div class="empty-icon">📂</div>
          <p>暂无符合条件的战术资产，请调整筛选条件</p>
        </div>

        <div v-else class="market-grid">
          <div 
            v-for="acc in filteredAccounts" 
            :key="acc.id" 
            class="market-card-light shadow-sm"
            @click="goToDetail(acc.id)"
          >
            <div class="card-image" :style="{ backgroundImage: `url(${acc.displayImage})` }">
              <div class="price-tag">¥{{ acc.price }}<span>/日</span></div>
            </div>
            
            <div class="card-info">
              <h4 class="card-title">{{ acc.title }}</h4>
              
              <div class="card-tags">
                <span 
                  v-for="tag in acc.tagArray" 
                  :key="tag" 
                  class="mini-pill"
                >
                  {{ tag }}
                </span>
              </div>
              
              <div class="card-meta">
                <span class="lvl-info">身价：{{ acc.gameLevel || 0 }} 哈夫币</span>
                <button 
  v-if="account.userId !== currentUserId" 
  class="action-btn" 
  @click.stop="goToDetail(account.id)"
>
  查看详情
</button>
<button 
  v-else 
  class="action-btn off-shelf" 
  @click.stop="offShelf(account.id)"
>
  下架
</button>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import Header from '../components/Header.vue'

const router = useRouter()
const loading = ref(true)
const allAccounts = ref([])

// 筛选状态
const selectedTags = ref([])
const sortRule = ref('newest')
const minPrice = ref(null)
const maxPrice = ref(null)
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

onMounted(() => {
  currentUserId.value = getCurrentUserId()
  fetchAccounts()
})
// 标签库（你可以根据需要在这里增删）
const allAvailableTags = ['有刀皮', '干员红皮', '三改枪械', '全区通用', '满级曼德尔']

// 获取数据
const fetchAll = async () => {
  try {
    loading.value = true
    const res = await axios.get('http://localhost:8080/api/accounts/list')
    allAccounts.value = res.data.map(acc => ({
      ...acc,
      displayImage: acc.imageUrls ? `http://localhost:8080${acc.imageUrls.split(',')[0]}` : 'https://via.placeholder.com/400x225',
      tagArray: acc.tags ? acc.tags.split(',') : []
    }))
  } catch (err) {
    console.error('获取列表失败:', err)
  } finally {
    loading.value = false
  }
}

// 核心过滤与排序逻辑
const filteredAccounts = computed(() => {
  let list = [...allAccounts.value]

  // 1. 标签筛选
  if (selectedTags.value.length > 0) {
    list = list.filter(acc => 
      selectedTags.value.every(t => acc.tagArray.includes(t))
    )
  }

  // 2. 价格区间筛选
  if (minPrice.value !== null && minPrice.value !== '') {
    list = list.filter(acc => acc.price >= minPrice.value)
  }
  if (maxPrice.value !== null && maxPrice.value !== '') {
    list = list.filter(acc => acc.price <= maxPrice.value)
  }

  // 3. 排序逻辑修改
  if (sortRule.value === 'price_asc') {
    list.sort((a, b) => a.price - b.price)
  } else if (sortRule.value === 'price_desc') {
    list.sort((a, b) => b.price - a.price)
  } else if (sortRule.value === 'coin_desc') {
    // 核心修改：按 gameLevel（哈夫币数量）进行倒序排列
    list.sort((a, b) => (b.gameLevel || 0) - (a.gameLevel || 0))
  } else {
    // 默认最新发布
    list.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
  }

  return list
})

const toggleTag = (tag) => {
  const i = selectedTags.value.indexOf(tag)
  if (i > -1) selectedTags.value.splice(i, 1)
  else selectedTags.value.push(tag)
}

const resetFilters = () => {
  selectedTags.value = []
  sortRule.value = 'newest'
  minPrice.value = null
  maxPrice.value = null
}

const goToDetail = (id) => router.push(`/account/${id}`)

onMounted(fetchAll)
</script>

<style scoped>
.market-page-light {
  min-height: 100vh;
  background-color: #f0f2f5;
  padding-bottom: 60px;
}

.header-white {
  background: white !important;
  box-shadow: 0 1px 10px rgba(0,0,0,0.05);
}

.market-layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 30px;
  margin-top: 100px;
}

/* 侧边栏 */
.sidebar {
  background: white;
  border-radius: 16px;
  padding: 25px;
  height: fit-content;
  position: sticky;
  top: 100px;
}

.sidebar-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 25px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 15px;
}

.sidebar-header h3 { font-size: 1.1rem; color: #1a1a2e; margin: 0; }

.sidebar-section { margin-bottom: 25px; }
.section-label { font-size: 0.85rem; color: #888; display: block; margin-bottom: 12px; }

.tag-grid { display: grid; grid-template-columns: 1fr; gap: 8px; }
.tag-btn {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  padding: 8px 15px;
  border-radius: 8px;
  font-size: 0.85rem;
  color: #495057;
  cursor: pointer;
  text-align: left;
  transition: 0.2s;
}
.tag-btn:hover { border-color: #9333ea; color: #9333ea; }
.tag-btn.active { background: #9333ea; color: white; border-color: #9333ea; }

.modern-select {
  width: 100%;
  padding: 10px;
  border-radius: 8px;
  border: 1px solid #e9ecef;
  background: #f8f9fa;
  outline: none;
}

.price-inputs { display: flex; align-items: center; gap: 10px; }
.price-inputs input {
  width: 100%;
  padding: 8px;
  border-radius: 6px;
  border: 1px solid #e9ecef;
  background: #f8f9fa;
  font-size: 0.85rem;
}

.reset-all-btn {
  width: 100%;
  padding: 12px;
  background: #fff;
  border: 1px solid #dc3545;
  color: #dc3545;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
  margin-top: 10px;
}
.reset-all-btn:hover { background: #dc3545; color: white; }

/* 列表区 */
.content-top { margin-bottom: 20px; }
.result-count { color: #666; font-size: 0.95rem; }
.result-count span { color: #9333ea; font-weight: bold; }

.market-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 25px;
}

.market-card-light {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
}

.market-card-light:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 35px rgba(0,0,0,0.1);
}

.card-image {
  height: 180px;
  background-size: cover;
  background-position: center;
  position: relative;
  background-color: #eee;
}

.price-tag {
  position: absolute;
  bottom: 0;
  right: 0;
  background: rgba(26, 26, 46, 0.9);
  backdrop-filter: blur(5px);
  color: #f093fb;
  padding: 8px 18px;
  font-weight: bold;
  font-size: 1.3rem;
  border-top-left-radius: 16px;
}
.price-tag span { font-size: 0.75rem; color: #ccc; }

.card-info { padding: 20px; }
.card-title {
  font-size: 1.1rem;
  color: #1a1a2e;
  margin: 0 0 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-tags { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 15px; height: 26px; overflow: hidden; }
.mini-pill {
  font-size: 0.7rem;
  background: #f0f3ff;
  color: #3b82f6;
  padding: 2px 10px;
  border-radius: 50px;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #f8f9fa;
}

.lvl-info { color: #9333ea; font-weight: bold; font-size: 0.9rem; }

.action-btn {
  background: linear-gradient(90deg, #9333ea, #f093fb);
  color: white;
  border: none;
  padding: 6px 15px;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: bold;
}

.loading-container { text-align: center; padding: 100px 0; }
.loader {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #9333ea;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin: 0 auto 15px;
}
@keyframes spin { 0% { transform: rotate(0deg); } 100% { transform: rotate(360deg); } }

.empty-placeholder { text-align: center; padding: 100px 0; color: #999; }
.empty-icon { font-size: 3rem; margin-bottom: 15px; }
.shadow-sm { box-shadow: 0 4px 15px rgba(0,0,0,0.05); }
</style>
