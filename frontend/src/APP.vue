<template>
  <div>
    <!-- 头部 -->
    <el-header style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; text-align: center; height: auto; padding: 40px;">
      <h1 style="font-size: 48px;">📝 我的博客</h1>
      <p>分享技术，记录生活</p>
    </el-header>

    <!-- 用户栏（登录后显示）-->
    <el-card v-if="isLoggedIn" style="margin: 20px; border-radius: 12px;">
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <span>欢迎，<strong>{{ currentUser }}</strong>！</span>
        <el-button type="danger" @click="logout">退出登录</el-button>
      </div>
    </el-card>

    <div style="max-width: 1200px; margin: 0 auto; padding: 20px;">
      <!-- 登录/注册卡片（未登录时显示）-->
      <el-card v-if="!isLoggedIn" style="margin-bottom: 30px;">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="登录" name="login">
            <el-form :model="loginForm" label-width="80px">
              <el-form-item label="用户名">
                <el-input v-model="loginForm.username" />
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="loginForm.password" type="password" />
              </el-form-item>
              <el-button type="primary" @click="login">登录</el-button>
            </el-form>
          </el-tab-pane>
          <el-tab-pane label="注册" name="register">
            <el-form :model="registerForm" label-width="80px">
              <el-form-item label="用户名">
                <el-input v-model="registerForm.username" />
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="registerForm.password" type="password" />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="registerForm.nickname" />
              </el-form-item>
              <el-button type="primary" @click="register">注册</el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-card>

      <!-- 博客内容（登录后显示）-->
      <div v-if="isLoggedIn">
        <!-- 发布文章 -->
        <el-card style="margin-bottom: 30px;">
          <h3>✍️ 发布新文章</h3>
          <el-input v-model="newArticle.title" placeholder="标题" />
          <el-input v-model="newArticle.content" type="textarea" :rows="5" placeholder="内容" style="margin-top: 15px;" />
          <el-button type="primary" @click="createArticle" style="margin-top: 15px;">发布文章</el-button>
        </el-card>

        <!-- 搜索栏 -->
        <div style="display: flex; gap: 12px; margin-bottom: 20px;">
          <el-input v-model="search.title" placeholder="搜索标题" style="width: 200px;" />
          <el-input v-model="search.author" placeholder="搜索作者" style="width: 200px;" />
          <el-button type="success" @click="searchArticles">搜索</el-button>
          <el-button @click="clearSearch">清空</el-button>
        </div>

        <!-- 文章列表 -->
        <h3>📖 最新文章</h3>
        <div v-for="article in articles" :key="article.id" style="background: white; padding: 20px; border-radius: 16px; margin-bottom: 20px; box-shadow: 0 2px 12px rgba(0,0,0,0.1);">
          <h3>{{ article.title }}</h3>
          <div style="color: #888; font-size: 14px;">作者：{{ article.author }} | 时间：{{ formatDate(article.createTime) }}</div>
          <div class="article-content">
            {{ article.content.length > 200 ? article.content.slice(0, 200) + '...' : article.content }}
          </div>
          <div style="display: flex; gap: 15px; color: #888; font-size: 14px; margin: 8px 0;">
            <span>👀 {{ article.viewCount || 0 }} 阅读</span>
            <span>❤️ {{ article.likeCount || 0 }} 点赞</span>
          </div>
          <div style="margin-top: 16px;">
            <el-button type="primary" size="small" @click="viewDetail(article.id)">📖 查看详情</el-button>
            <el-button type="danger" size="small" @click="deleteArticle(article.id)">删除</el-button>
            <el-button type="success" size="small" @click="likeArticle(article.id)">👍 点赞</el-button>
          </div>

          <!-- 评论列表（折叠版）-->
          <div v-if="article.comments && article.comments.length">
            <div v-for="comment in getVisibleComments(article)" :key="comment.id" style="background: #f9f9f9; padding: 8px; margin: 8px 0; border-radius: 8px;">
              <strong>{{ comment.author }}</strong>：{{ comment.content }}
              <div style="font-size: 12px; color: #aaa;">{{ formatDate(comment.createTime) }}</div>
            </div>
            <el-button v-if="article.comments.length > 2 && !expandedComments[article.id]" 
              type="primary" link @click="expandComments(article.id)">
              展开全部 ({{ article.comments.length - 2 }} 条)
            </el-button>
          </div>

          <!-- 发表评论 -->
          <div style="display: flex; gap: 8px; margin-top: 8px;">
            <el-input v-model="commentInputs[article.id]" placeholder="写评论..." size="small" />
            <el-button type="primary" size="small" @click="postComment(article.id)">评论</el-button>
          </div>
        </div>
      </div>

      <!-- 文章详情弹窗 -->
      <el-dialog v-model="detailVisible" :title="detailArticle.title" width="70%">
        <div style="white-space: pre-wrap;">{{ detailArticle.content }}</div>
        <div style="margin-top: 16px; color: #888;">
          👀 {{ detailArticle.viewCount || 0 }} 阅读 · ❤️ {{ detailArticle.likeCount || 0 }} 点赞
        </div>
        <template #footer>
          <el-button @click="detailVisible = false">关闭</el-button>
        </template>
      </el-dialog>

      <!-- AI 搜索弹窗 -->
      <el-dialog v-model="showAiSearch" title="✨ AI 智能搜索" width="500px" :before-close="closeAiSearch">
        <el-input
          v-model="aiQuestion"
          type="textarea"
          :rows="3"
          placeholder="用自然语言描述你想找的内容，比如：怎么学 Spring Boot？"
        />
        <div style="margin-top: 16px; text-align: right;">
          <el-button @click="closeAiSearch">取消</el-button>
          <el-button type="primary" @click="doAiSearch" :loading="aiSearching">搜索</el-button>
        </div>

        <!-- 搜索结果 -->
        <div v-if="aiResults.length" style="margin-top: 20px;">
          <el-divider>搜索结果</el-divider>
          <div v-for="article in aiResults" :key="article.id" style="margin-bottom: 12px; padding: 8px; background: #f5f5f5; border-radius: 8px;">
            <a href="#" @click.prevent="viewDetail(article.id)" style="font-weight: bold; color: #409eff;">
              {{ article.title }}
            </a>
            <div style="font-size: 12px; color: #888;">{{ article.content?.slice(0, 80) }}...</div>
          </div>
        </div>
      </el-dialog>
    </div>

    <!-- AI 悬浮球 -->
    <div
      class="ai-float-btn"
      :style="floatBtnStyle"
      @mousedown.prevent="onDragStart"
      @touchstart.prevent="onDragStart"
    >
      <img :src="amiyaImg" class="ai-icon" draggable="false" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import amiyaImg from '../阿米娅.png'

const API_BASE = 'http://localhost:8080/api'
const isLoggedIn = ref(false)
const currentUser = ref('')
const activeTab = ref('login')

const loginForm = ref({ username: '', password: '' })
const registerForm = ref({ username: '', password: '', nickname: '' })
const newArticle = ref({ title: '', content: '' })
const articles = ref([])
const search = ref({ title: '', author: '' })
const commentInputs = ref({})
const expandedComments = ref({})
const detailVisible = ref(false)
const detailArticle = ref({})
const showAiSearch = ref(false)
const aiQuestion = ref('')
const aiResults = ref([])
const aiSearching = ref(false)

const floatBtnStyle = ref({ bottom: '30px', right: '30px' })
let dragStart = { x: 0, y: 0 }
let btnStart = { left: 0, top: 0 }
let hasMoved = false

const onDragStart = (e) => {
  const clientX = e.touches ? e.touches[0].clientX : e.clientX
  const clientY = e.touches ? e.touches[0].clientY : e.clientY

  const btn = e.currentTarget
  const rect = btn.getBoundingClientRect()
  floatBtnStyle.value = {
    left: rect.left + 'px',
    top: rect.top + 'px'
  }

  dragStart = { x: clientX, y: clientY }
  hasMoved = false

  const onMove = (me) => {
    const mx = me.touches ? me.touches[0].clientX : me.clientX
    const my = me.touches ? me.touches[0].clientY : me.clientY
    const dx = mx - dragStart.x
    const dy = my - dragStart.y
    if (Math.abs(dx) > 3 || Math.abs(dy) > 3) hasMoved = true
    dragStart = { x: mx, y: my }
    floatBtnStyle.value = {
      left: (parseFloat(floatBtnStyle.value.left) + dx) + 'px',
      top: (parseFloat(floatBtnStyle.value.top) + dy) + 'px'
    }
  }

  const onUp = () => {
    document.removeEventListener('mousemove', onMove)
    document.removeEventListener('mouseup', onUp)
    document.removeEventListener('touchmove', onMove)
    document.removeEventListener('touchend', onUp)
    if (!hasMoved) {
      showAiSearch.value = true
    }
  }

  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onUp, { once: true })
  document.addEventListener('touchmove', onMove, { passive: false })
  document.addEventListener('touchend', onUp, { once: true })
}

const loadArticles = async () => {
  const res = await axios.get(`${API_BASE}/articles`)
  articles.value = res.data
}

const createArticle = async () => {
  const token = localStorage.getItem('blog_token')
  await axios.post(`${API_BASE}/articles`, newArticle.value, {
    headers: { Authorization: `Bearer ${token}` }
  })
  ElMessage.success('发布成功')
  newArticle.value = { title: '', content: '' }
  loadArticles()
}

const deleteArticle = async (id) => {
  const token = localStorage.getItem('blog_token')
  if (!token) return ElMessage.error('请先登录')

  try {
    const res = await axios.delete(`${API_BASE}/articles/${id}`, {
      headers: { Authorization: `Bearer ${token}` }
    })

    if (res.data.success) {
      ElMessage.success('删除成功')
      await loadArticles()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '删除失败，请稍后重试')
  }
}

const login = async () => {
  const res = await axios.post(`${API_BASE}/auth/login`, loginForm.value)
  localStorage.setItem('blog_token', res.data.token)
  localStorage.setItem('blog_user', res.data.nickname || res.data.username)
  isLoggedIn.value = true
  currentUser.value = localStorage.getItem('blog_user')
  loadArticles()
  ElMessage.success('登录成功')
}

const register = async () => {
  await axios.post(`${API_BASE}/auth/register`, registerForm.value)
  ElMessage.success('注册成功，请登录')
  activeTab.value = 'login'
}

const logout = () => {
  localStorage.removeItem('blog_token')
  localStorage.removeItem('blog_user')
  isLoggedIn.value = false
  ElMessage.info('已退出')
}

const searchArticles = async () => {
  let url = `${API_BASE}/articles/search?`
  if (search.value.title) url += `title=${search.value.title}&`
  if (search.value.author) url += `author=${search.value.author}`
  const res = await axios.get(url)
  articles.value = res.data
}

const clearSearch = () => {
  search.value = { title: '', author: '' }
  loadArticles()
}

const viewDetail = async (id) => {
  await axios.post(`${API_BASE}/articles/${id}/view`)
  const res = await axios.get(`${API_BASE}/articles/${id}`)
  detailArticle.value = res.data
  detailVisible.value = true
  loadArticles()
}

const formatDate = (dateStr) => dateStr ? new Date(dateStr).toLocaleDateString() : '未知'

const getVisibleComments = (article) => {
  if (!article.comments) return []
  if (expandedComments.value[article.id]) {
    return article.comments
  }
  return article.comments.slice(0, 2)
}

const expandComments = (id) => {
  expandedComments.value[id] = true
}

const likeArticle = async (id) => {
  const token = localStorage.getItem('blog_token')
  if (!token) return ElMessage.error('请先登录')

  try {
    const res = await axios.post(`${API_BASE}/articles/${id}/like`, {}, {
      headers: { Authorization: `Bearer ${token}` }
    })

    if (res.data.code === 200 || res.data.message?.includes('点赞成功')) {
      const target = articles.value.find(a => a.id === id)
      if (target) target.likeCount++
      ElMessage({ type: 'success', message: '点赞成功' })
    } else {
      ElMessage({ type: 'error', message: res.data.message || '点赞失败' })
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '点赞失败，请稍后重试')
  }
}

const postComment = async (articleId) => {
  const token = localStorage.getItem('blog_token')
  const content = commentInputs.value[articleId]
  if (!content) return

  await axios.post(`${API_BASE}/comments/article/${articleId}`, {
    content,
    author: localStorage.getItem('blog_user') || '匿名'
  }, {
    headers: { Authorization: `Bearer ${token}` }
  })

  commentInputs.value[articleId] = ''
  loadArticles()
}

const closeAiSearch = () => {
  showAiSearch.value = false
  aiQuestion.value = ''
  aiResults.value = []
}

const doAiSearch = async () => {
  const question = aiQuestion.value.trim()
  if (!question) {
    ElMessage.warning('请输入问题')
    return
  }

  // 阅读量最高
if (question.includes('阅读量最高') || question.includes('最多阅读')) {
  const res = await axios.get(`${API_BASE}/articles/top-view`)
  // 假设后端返回的数据里有一篇文章对象
  aiResults.value = res.data.data ? [res.data.data] : [] // 把文章放到结果数组里
  return
}

// 点赞最多
if (question.includes('点赞最多') || question.includes('最高点赞')) {
  const res = await axios.get(`${API_BASE}/articles/top-like`)
  aiResults.value = res.data.data ? [res.data.data] : []
  return
}
  // 3. 其他问题 → AI 搜索
  aiSearching.value = true
  try {
    const res = await axios.post(`${API_BASE}/articles/ai-search`, {
      question: question
    })
    aiResults.value = res.data.data || []
    if (aiResults.value.length === 0) {
      ElMessage.info('没有找到相关文章')
    }
  } catch (error) {
    ElMessage.error('AI 搜索失败')
  } finally {
    aiSearching.value = false
  }
}

onMounted(() => {
  const token = localStorage.getItem('blog_token')
  if (token) {
    isLoggedIn.value = true
    currentUser.value = localStorage.getItem('blog_user')
    loadArticles()
  }
})
</script>

<style>
/* 优先使用系统自带的高质量中文字体 */
*,
*::before,
*::after {
  font-family: 'PingFang SC', 'Microsoft YaHei', '微软雅黑', '苹方', -apple-system, BlinkMacSystemFont, sans-serif !important;
}

.ai-float-btn {
  position: fixed;
  width: 200px;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
  z-index: 1000;
  user-select: none;
  background: transparent !important; /* 关键：透明背景 */
  border: none !important;            /* 去掉边框 */
  outline: none !important;           /* 去掉选中框 */
  box-shadow: none !important;
}

.ai-float-btn:active {
  cursor: grabbing;
}

.ai-icon {
  width: 192px;
  height: 192px;
  border-radius: 50%;
  object-fit: cover;
  mix-blend-mode: multiply;
}
</style>