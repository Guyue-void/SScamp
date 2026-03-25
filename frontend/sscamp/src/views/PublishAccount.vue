<template>
  <div class="publish-page-bright">
    <Header class="header-white" />
    
    <div class="main-container">
      <div class="publish-card shadow-lg">
        <div class="publish-header">
          <h2 class="title-text">上架战术资产</h2>
          <p class="subtitle">请真实填写资产信息，私密信息仅在成交后展示给买家</p>
        </div>

        <form @submit.prevent="handleFormSubmit" class="modern-form">
          <div class="form-section secure-section">
            <h3 class="section-title">🛡️ 私密托管信息 (仅买家可见)</h3>
            <div class="input-grid">
              <div class="field-box">
                <label>游戏账号</label>
                <input v-model="form.account" type="text" placeholder="手机号/邮箱/UID" required />
              </div>
              <div class="field-box">
                <label>游戏密码</label>
                <input v-model="form.password" type="password" placeholder="请输入密码" required />
              </div>
            </div>
          </div>

          <div class="form-section">
            <h3 class="section-title">📋 基础展示信息</h3>
            <div class="field-box">
              <label>资产标题</label>
              <input v-model="form.title" type="text" placeholder="例：全皮肤满级三改 - 专业狙击手号" required />
            </div>

            <div class="input-grid">
              <div class="field-box">
                <label>每日租金 (元)</label>
                <input v-model="form.price" type="number" placeholder="0.00" step="0.01" required />
              </div>
              <div class="field-box">
                <label>纯哈夫币数量</label>
                <input v-model="form.level" type="number" placeholder="单位w" />
              </div>
            </div>

            <div class="field-box">
              <label>详细描述</label>
              <textarea v-model="form.description" placeholder="详细介绍下你的资产亮点，更容易被租出去哦~"></textarea>
            </div>
          </div>

          <div class="form-section">
            <h3 class="section-title">🏷️ 资产标签</h3>
            <div class="tag-selector-wrapper">
              <p class="tag-hint">点击选择推荐标签，或在下方输入自定义标签：</p>
              
              <div class="preset-tags">
                <button 
                  v-for="tag in presetTags" 
                  :key="tag"
                  type="button"
                  :class="{ 'active': form.tags.includes(tag) }"
                  @click="togglePresetTag(tag)"
                >
                  {{ tag }}
                </button>
              </div>

              <div class="custom-tag-input">
                <input 
                  v-model="newTag" 
                  type="text" 
                  placeholder="输入自定义标签后点添加或回车..." 
                  @keyup.enter="addCustomTag"
                />
                <button type="button" @click="addCustomTag" class="add-tag-btn">添加</button>
              </div>

              <div class="selected-tags-wall">
                <span v-for="(tag, index) in form.tags" :key="index" class="live-tag">
                  {{ tag }}
                  <i @click="removeTag(index)">×</i>
                </span>
              </div>
            </div>
          </div>

          <div class="form-section">
            <h3 class="section-title">🖼️ 资产截图 (最多9张)</h3>
            <div class="upload-gallery">
              <div v-for="(img, index) in previewUrls" :key="index" class="preview-item">
                <img :src="img" />
                <div class="del-mask" @click="removeImage(index)">删除</div>
              </div>
              <label v-if="previewUrls.length < 9" class="upload-trigger">
                <span class="plus">+</span>
                <span>上传图片</span>
                <input type="file" multiple accept="image/*" @change="handleImageUpload" hidden />
              </label>
            </div>
          </div>

          <div class="form-footer">
            <button type="submit" class="submit-btn" :disabled="isSubmitting">
              {{ isSubmitting ? '正在同步到战术卫星...' : '确认上架资产' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import Header from '../components/Header.vue'

const router = useRouter()
const isSubmitting = ref(false)
const newTag = ref('')

// 预设标签库
const presetTags = ['有刀皮', '干员红皮', '传说枪皮', '全干员', '纯币50M','纯币75M','纯币100M']

const form = ref({
  account: '',
  password: '',
  title: '',
  price: '',
  level: '',
  description: '',
  tags: [], // 存储选中的所有标签
  images: []
})

const previewUrls = ref([])

// 标签逻辑
const togglePresetTag = (tag) => {
  const i = form.value.tags.indexOf(tag)
  if (i > -1) form.value.tags.splice(i, 1)
  else form.value.tags.push(tag)
}

const addCustomTag = () => {
  const tag = newTag.value.trim()
  if (tag && !form.value.tags.includes(tag)) {
    form.value.tags.push(tag)
    newTag.value = ''
  }
}

const removeTag = (index) => {
  form.value.tags.splice(index, 1)
}

// 图片处理
const handleImageUpload = (e) => {
  const files = Array.from(e.target.files)
  files.forEach(file => {
    if (form.value.images.length >= 9) return
    form.value.images.push(file)
    previewUrls.value.push(URL.createObjectURL(file))
  })
}

const removeImage = (index) => {
  form.value.images.splice(index, 1)
  previewUrls.value.splice(index, 1)
}

// 提交 - 已按照步骤6修改
const handleFormSubmit = async () => {
  // 验证表单
  if (!validateForm()) {
    return
  }
  
  isSubmitting.value = true
  
  // 获取认证token
  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录账号')
    isSubmitting.value = false
    router.push('/login')
    return
  }
  
  const formData = new FormData()
  
  // 1. 基础信息
  formData.append('title', form.value.title)
  formData.append('price', form.value.price)
  formData.append('level', form.value.level)
  formData.append('gameAccount', form.value.account) // 对应后端的 @RequestParam("gameAccount")
  formData.append('gamePassword', form.value.password) // 对应后端的 @RequestParam("gamePassword")
  formData.append('description', form.value.description)
  
  // 2. 将标签数组 ['A', 'B'] 拼成字符串 "A,B" 发送
  if (form.value.tags && form.value.tags.length > 0) {
    formData.append('tags', form.value.tags.join(','))
  } else {
    formData.append('tags', '') // 没标签传空字符串，防止后端报错
  }
  
  // 3. 图片文件
  if (form.value.images && form.value.images.length > 0) {
    form.value.images.forEach(img => {
      formData.append('images', img)
    })
  } else {
    console.log('没有上传图片')
  }
  
  try {
    // 关键修改1：使用正确的后端URL
    const url = 'http://localhost:8080/api/accounts/publish'
    console.log('发布账号请求URL:', url)
    console.log('请求数据:', {
      title: form.value.title,
      price: form.value.price,
      level: form.value.level,
      tags: form.value.tags.join(','),
      imageCount: form.value.images.length
    })
    
    // 关键修改2：添加认证头
    const res = await axios.post(url, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'Authorization': `Bearer ${token}`  // 添加认证头
      }
    })
    
    console.log('发布响应:', res.data)
    
    if (res.data.success) {
      alert(`战术资产上架成功！账号ID: ${res.data.accountId}`)
      // 清空表单
      resetForm()
      // 跳转到市场页面
      router.push('/market')
    } else {
      alert('上架失败：' + (res.data.message || '未知错误'))
    }
    
  } catch (err) {
    console.error('上架详情错误:', err)
    
    if (err.response) {
      console.error('错误状态码:', err.response.status)
      console.error('错误响应:', err.response.data)
      
      switch (err.response.status) {
        case 401:
          alert('登录已过期，请重新登录')
          localStorage.removeItem('token')
          localStorage.removeItem('user_info')
          router.push('/login')
          break
        case 413:
          alert('上架失败：图片文件太大了，请减少图片数量或压缩大小（最大2MB/张）')
          break
        case 400:
          alert('上架失败：请求参数错误 - ' + (err.response.data.message || '请检查填写的信息'))
          break
        case 404:
          alert('上架失败：接口地址错误，请联系管理员')
          break
        case 500:
          alert('上架失败：服务器内部错误 - ' + (err.response.data.message || '请稍后重试'))
          break
        default:
          alert('上架失败：' + (err.response.data?.message || '请检查网络连接'))
      }
    } else if (err.request) {
      alert('上架失败：无法连接到服务器，请检查后端服务是否启动')
    } else {
      alert('上架失败：' + err.message)
    }
  } finally {
    isSubmitting.value = false
  }
}

// 表单验证函数
const validateForm = () => {
  if (!form.value.title || form.value.title.trim().length < 2) {
    alert('请输入账号标题（至少2个字符）')
    return false
  }
  
  if (!form.value.price || isNaN(form.value.price) || Number(form.value.price) <= 0) {
    alert('请输入有效的价格（大于0）')
    return false
  }
  
  if (!form.value.level || isNaN(form.value.level) || Number(form.value.level) <= 0) {
    alert('请输入有效的游戏等级')
    return false
  }
  
  if (!form.value.account || form.value.account.trim().length === 0) {
    alert('请输入游戏账号')
    return false
  }
  
  if (!form.value.password || form.value.password.trim().length === 0) {
    alert('请输入游戏密码')
    return false
  }
  
  if (!form.value.description || form.value.description.trim().length < 10) {
    alert('请输入详细描述（至少10个字符）')
    return false
  }
  
  // 验证图片大小（最大2MB）
  for (const img of form.value.images) {
    if (img.size > 2 * 1024 * 1024) {
      alert(`图片"${img.name}"大小超过2MB限制，请压缩后重试`)
      return false
    }
  }
  
  return true
}

// 重置表单
const resetForm = () => {
  form.value = {
    account: '',
    password: '',
    title: '',
    price: '',
    level: '',
    description: '',
    tags: [],
    images: []
  }
  previewUrls.value = []
  newTag.value = ''
}
</script>

<style scoped>
.publish-page-bright {
  min-height: 100vh;
  background: linear-gradient(135deg, #f4f7fe 0%, #eef2ff 100%);
  padding-bottom: 60px;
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
}

.main-container {
  max-width: 900px;
  margin: 100px auto 0;
  padding: 0 20px;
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

/* 发布卡片美化 */
.publish-card {
  background: white;
  border-radius: 24px;
  padding: 40px;
  border: 1px solid #eee;
  border-top: 4px solid #9333ea;
  position: relative;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.publish-card:hover {
  box-shadow: 0 20px 50px rgba(0,0,0,0.1);
  transform: translateY(-5px);
}

.publish-card:before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(147, 51, 234, 0.1) 0%, transparent 70%);
  z-index: 0;
  animation: rotate 20s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.publish-header {
  margin-bottom: 40px;
  text-align: center;
  position: relative;
  z-index: 1;
  animation: fadeIn 0.6s ease-out 0.3s both;
}

.title-text {
  font-size: 2.2rem;
  color: #1a1a2e;
  font-weight: 800;
  margin-bottom: 10px;
  background: linear-gradient(135deg, #9333ea, #f093fb);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
}

.subtitle {
  color: #666;
  font-size: 1.1rem;
  font-weight: 400;
  max-width: 600px;
  margin: 0 auto;
  line-height: 1.6;
}

.modern-form {
  position: relative;
  z-index: 1;
}

/* 表单分区美化 */
.form-section {
  margin-bottom: 35px;
  padding-bottom: 30px;
  border-bottom: 2px solid #f0f0f0;
  position: relative;
  z-index: 1;
  animation: slideInLeft 0.6s ease-out 0.4s both;
  transition: all 0.3s ease;
}

@keyframes slideInLeft {
  from { 
    opacity: 0; 
    transform: translateX(-20px); 
  }
  to { 
    opacity: 1; 
    transform: translateX(0); 
  }
}

.form-section:hover {
  transform: translateX(5px);
  border-bottom-color: #9333ea;
}

.form-section:nth-child(2) {
  animation-delay: 0.5s;
}

.form-section:nth-child(3) {
  animation-delay: 0.6s;
}

.form-section:nth-child(4) {
  animation-delay: 0.7s;
}

.section-title {
  font-size: 1.2rem;
  color: #1a1a2e;
  margin-bottom: 25px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 10px;
  border-bottom: 2px solid #f0f0f0;
  font-weight: 700;
  letter-spacing: 0.3px;
}

/* 安全区域美化 */
.secure-section {
  background: linear-gradient(135deg, rgba(236, 249, 255, 0.8), rgba(232, 245, 255, 0.8));
  border: 2px solid #dbeafe;
  border-radius: 20px;
  position: relative;
  overflow: hidden;
  padding: 20px;
  transition: all 0.3s ease;
}

.secure-section:hover {
  border-color: #93c5fd;
  box-shadow: 0 10px 25px rgba(219, 234, 254, 0.5);
  transform: translateY(-3px);
}

.secure-section:before {
  content: '🛡️';
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 2rem;
  opacity: 0.1;
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.input-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.field-box {
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  animation: fadeIn 0.6s ease-out;
}

.field-box label {
  font-size: 0.95rem;
  color: #666;
  margin-bottom: 10px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
  letter-spacing: 0.3px;
}

.field-box label:before {
  content: '';
  width: 6px;
  height: 6px;
  background: linear-gradient(135deg, #9333ea, #f093fb);
  border-radius: 50%;
  display: inline-block;
}

input, textarea {
  padding: 14px 18px;
  border-radius: 12px;
  border: 2px solid #ddd;
  background: #fff;
  outline: none;
  transition: all 0.3s ease;
  font-size: 1rem;
  font-family: inherit;
  color: #333;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

input:focus, textarea:focus {
  border-color: #9333ea;
  box-shadow: 0 0 0 4px rgba(147, 51, 234, 0.1);
  transform: translateY(-2px);
}

textarea {
  height: 140px;
  resize: none;
  line-height: 1.6;
}

/* 自定义标签样式 */
.tag-selector-wrapper {
  background: linear-gradient(135deg, #f9f9f9, #f5f5f5);
  padding: 25px;
  border-radius: 16px;
  border: 2px solid #f0f0f0;
  transition: all 0.3s ease;
}

.tag-selector-wrapper:hover {
  border-color: #9333ea;
  box-shadow: 0 10px 25px rgba(0,0,0,0.05);
}

.tag-hint {
  font-size: 0.9rem;
  color: #666;
  margin-bottom: 15px;
  font-weight: 500;
  line-height: 1.6;
}

.preset-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
}

.preset-tags button {
  padding: 8px 20px;
  border-radius: 8px;
  border: 2px solid #ddd;
  background: white;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s ease;
  font-weight: 500;
  letter-spacing: 0.3px;
  position: relative;
  overflow: hidden;
}

.preset-tags button:hover {
  border-color: #9333ea;
  color: #9333ea;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(147, 51, 234, 0.1);
}

.preset-tags button.active {
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  border-color: #9333ea;
  box-shadow: 0 5px 15px rgba(147, 51, 234, 0.3);
  padding-left: 30px;
  transform: translateY(-2px);
}

.preset-tags button.active:before {
  content: '+';
  position: absolute;
  left: 10px;
  font-weight: 700;
  animation: pop 0.3s ease;
}

@keyframes pop {
  0% { transform: scale(0); }
  100% { transform: scale(1); }
}

.custom-tag-input {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.custom-tag-input input {
  flex: 1;
  border-radius: 10px;
  padding: 12px 18px;
  background: white;
  border: 2px solid #ddd;
  transition: all 0.3s ease;
}

.custom-tag-input input:focus {
  border-color: #9333ea;
  box-shadow: 0 0 0 4px rgba(147, 51, 234, 0.1);
}

.add-tag-btn {
  padding: 0 25px;
  background: linear-gradient(135deg, #1a1a2e, #333);
  color: white;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-weight: 600;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.add-tag-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(26, 26, 46, 0.3);
  background: linear-gradient(135deg, #2d2d4d, #444);
}

.selected-tags-wall {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding-top: 15px;
  border-top: 2px solid #f0f0f0;
  animation: fadeIn 0.6s ease-out;
}

.live-tag {
  background: linear-gradient(135deg, #ede9fe, #ddd6fe);
  color: #6d28d9;
  padding: 8px 20px;
  border-radius: 50px;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  letter-spacing: 0.3px;
  box-shadow: 0 4px 12px rgba(109, 40, 217, 0.2);
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.live-tag:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(109, 40, 217, 0.3);
  border-color: #6d28d9;
  background: linear-gradient(135deg, #ddd6fe, #c4b5fd);
}

.live-tag i {
  cursor: pointer;
  font-style: normal;
  font-size: 18px;
  line-height: 1;
  width: 20px;
  height: 20px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: rgba(255,255,255,0.3);
  border-radius: 50%;
  transition: all 0.3s ease;
  font-weight: 700;
}

.live-tag i:hover {
  background: rgba(109, 40, 217, 0.3);
  color: white;
  transform: scale(1.1);
}

/* 上传样式美化 */
.upload-gallery {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 10px;
}

.preview-item {
  width: 140px;
  height: 140px;
  border-radius: 16px;
  overflow: hidden;
  position: relative;
  border: 2px solid transparent;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  box-shadow: 0 8px 20px rgba(0,0,0,0.1);
}

.preview-item:hover {
  transform: translateY(-8px) scale(1.05);
  border-color: #9333ea;
  box-shadow: 0 15px 30px rgba(147, 51, 234, 0.3);
}

.preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.preview-item:hover img {
  transform: scale(1.1);
}

.del-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(220, 53, 69, 0.9), rgba(192, 57, 43, 0.9));
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.3s ease;
  cursor: pointer;
  font-weight: 600;
  letter-spacing: 1px;
  text-transform: uppercase;
  font-size: 0.9rem;
  backdrop-filter: blur(2px);
}

.preview-item:hover .del-mask {
  opacity: 1;
}

.upload-trigger {
  width: 140px;
  height: 140px;
  border: 3px dashed #ddd;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #aaa;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  background: #fafafa;
  position: relative;
  overflow: hidden;
}

.upload-trigger:hover {
  border-color: #9333ea;
  background: linear-gradient(135deg, #f0e6ff, #e9d5ff);
  color: #9333ea;
  transform: scale(1.05);
  box-shadow: 0 10px 25px rgba(147, 51, 234, 0.2);
}

.plus { 
  font-size: 2.5rem; 
  margin-bottom: 8px; 
  font-weight: 300;
  transition: all 0.3s ease;
}

.upload-trigger:hover .plus {
  transform: scale(1.2) rotate(90deg);
}

/* 提交按钮美化 */
.form-footer {
  margin-top: 40px;
  text-align: center;
  animation: fadeIn 0.6s ease-out 0.8s both;
}

.submit-btn {
  width: 100%;
  padding: 20px;
  background: linear-gradient(135deg, #9333ea, #f093fb);
  color: white;
  border: none;
  border-radius: 15px;
  font-size: 1.2rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  letter-spacing: 1px;
  position: relative;
  overflow: hidden;
  text-transform: uppercase;
  box-shadow: 0 10px 20px rgba(147, 51, 234, 0.3);
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(147, 51, 234, 0.4);
  background: linear-gradient(135deg, #8a2be2, #da70d6);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
  background: linear-gradient(135deg, #95a5a6, #7f8c8d);
}

.submit-btn:before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transition: 0.5s;
}

.submit-btn:hover:before:not(:disabled) {
  left: 100%;
}

.shadow-lg {
  box-shadow: 0 20px 50px rgba(0,0,0,0.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-container {
    margin: 80px auto 0;
    padding: 0 15px;
  }
  
  .publish-card {
    padding: 30px 20px;
  }
  
  .title-text {
    font-size: 1.8rem;
  }
  
  .input-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }
  
  .upload-gallery {
    gap: 15px;
  }
  
  .preview-item, .upload-trigger {
    width: 120px;
    height: 120px;
  }
  
  .submit-btn {
    padding: 18px;
    font-size: 1.1rem;
  }
}

@media (max-width: 480px) {
  .main-container {
    margin: 70px auto 0;
  }
  
  .publish-card {
    padding: 25px 15px;
  }
  
  .title-text {
    font-size: 1.6rem;
  }
  
  .subtitle {
    font-size: 1rem;
  }
  
  .section-title {
    font-size: 1.1rem;
  }
  
  .preset-tags {
    gap: 8px;
  }
  
  .preset-tags button {
    padding: 6px 12px;
    font-size: 0.85rem;
  }
  
  .preview-item, .upload-trigger {
    width: 100px;
    height: 100px;
  }
  
  .submit-btn {
    padding: 16px;
    font-size: 1rem;
  }
}
</style>