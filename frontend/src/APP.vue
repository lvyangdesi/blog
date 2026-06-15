<template>
  <div>
    <!-- ====== Hero 区 ====== -->
    <HeroSection
      :is-logged-in="isLoggedIn"
      :current-user="currentUser"
      @show-login="openAuth('login')"
      @show-register="openAuth('register')"
      @logout="logout"
      @start-writing="editorDialogVisible = true"
      @search="handleHeroSearch"
    />

    <!-- ====== 主内容区 ====== -->
    <div class="main-container">
      <!-- 操作栏 -->
            <div class="section-header">
        <h2 class="section-title">📰 最新文章</h2>
      </div>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input v-model="search.title" placeholder="搜索标题" clearable style="width: 200px;" @clear="clearSearch" />
        <el-input v-model="search.author" placeholder="搜索作者" clearable style="width: 200px;" @clear="clearSearch" />
        <el-button type="primary" @click="searchArticles">搜索</el-button>
        <el-button @click="clearSearch">清空</el-button>
      </div>

      <!-- 双栏布局 -->
      <div class="content-layout">
        <!-- ====== 左栏：文章列表 ====== -->
        <div class="article-list">
          <div v-for="article in articles" :key="article.id" class="article-card">
            <!-- 标题 -->
            <h3 class="card-title" @click="viewDetail(article.id)">{{ article.title }}</h3>

            <!-- 元信息 -->
            <div class="card-meta">
              <span class="meta-item">👤 {{ article.author }}</span>
              <span class="meta-dot">·</span>
              <span class="meta-item">📅 {{ formatDate(article.createTime) }}</span>
            </div>

            <!-- 摘要 -->
            <p class="card-excerpt">
              {{ article.content?.length > 200 ? article.content?.slice(0, 200) + "..." : article.content }}
            </p>

            <!-- 底部：统计 + 阅读全文 -->
            <div class="card-footer">
              <div class="card-stats">
                <span class="stat-badge">👁 {{ article.viewCount || 0 }}</span>
                <span class="stat-badge">❤️ {{ article.likeCount || 0 }}</span>
              </div>
              <el-button text type="primary" class="read-more" @click="viewDetail(article.id)">
                阅读全文 <span class="arrow">→</span>
              </el-button>
            </div>

            <!-- 评论 -->
            <div v-if="article.comments?.length" class="card-comments">
              <div class="comments-divider"></div>
              <div
                v-for="comment in getVisibleComments(article)"
                :key="comment.id"
                class="comment-item"
              >
                <strong class="comment-author">{{ comment.author }}</strong>
                <span class="comment-text">{{ comment.content }}</span>
                <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
              </div>
              <el-button
                v-if="article.comments.length > 2 && !expandedComments[article.id]"
                type="primary" link size="small" @click="expandComments(article.id)"
              >
                展开全部 {{ article.comments.length - 2 }} 条
              </el-button>
            </div>

            <!-- 操作栏（登录用户） -->
            <div v-if="isLoggedIn" class="card-actions">
              <el-button size="small" :disabled="liking[article.id]" @click="likeArticle(article.id)">
                👍 点赞
              </el-button>
              <el-button size="small" type="danger" plain @click="deleteArticle(article.id)">
                删除
              </el-button>
              <div class="comment-input-wrap">
                <el-input
                  v-model="commentInputs[article.id]"
                  placeholder="写评论..."
                  size="small"
                  style="flex: 1;"
                  @keyup.enter="postComment(article.id)"
                />
                <el-button size="small" type="primary" @click="postComment(article.id)">评论</el-button>
              </div>
            </div>

            <!-- 操作栏（游客） -->
            <div v-else class="card-actions guest-actions">
              <el-button size="small" @click="openAuth('login')">👍 点赞</el-button>
              <el-input
                placeholder="登录后评论"
                size="small"
                disabled
                style="max-width: 300px;"
              />
            </div>
          </div>

          <!-- 空状态 -->
          <el-empty v-if="!articles.length" :description="loading ? '加载中...' : '还没有文章'" />
        </div>

        <!-- ====== 右栏：侧边栏 ====== -->
        <div class="sidebar-wrapper">
          <Sidebar :articles="articles" @view-article="viewDetail" />
        </div>
      </div>
    </div>

    <!-- ====== 登录/注册弹窗 ====== -->
    <el-dialog v-model="authDialogVisible" :title="activeTab === 'login' ? '登录' : '注册'" width="420px" :close-on-click-modal="false">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" label-width="80px" @keyup.enter="login">
            <el-form-item label="用户名">
              <el-input v-model="loginForm.username" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="loginForm.password" type="password" />
            </el-form-item>
            <el-button type="primary" @click="login" style="width: 100%;">登录</el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" label-width="80px" @keyup.enter="register">
            <el-form-item label="用户名">
              <el-input v-model="registerForm.username" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="registerForm.password" type="password" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="registerForm.nickname" />
            </el-form-item>
            <el-button type="primary" @click="register" style="width: 100%;">注册</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- ====== 编辑文章弹窗 ====== -->
    <el-dialog v-model="editorDialogVisible" title="✍️ 发布新文章" width="600px" :close-on-click-modal="false">
      <el-input v-model="newArticle.title" placeholder="文章标题" size="large" />
      <el-input
        v-model="newArticle.content"
        type="textarea"
        :rows="10"
        placeholder="写点什么..."
        style="margin-top: 16px;"
      />
      <template #footer>
        <el-button @click="editorDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePublish" :loading="publishing">发布文章</el-button>
      </template>
    </el-dialog>

    <!-- ====== 文章详情弹窗 ====== -->
    <el-dialog v-model="detailVisible" :title="detailArticle.title" width="70%">
      <div style="white-space: pre-wrap;">{{ detailArticle.content }}</div>
      <div class="detail-stats">
        👁 {{ detailArticle.viewCount || 0 }} 阅读 · ❤️ {{ detailArticle.likeCount || 0 }} 点赞
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- ====== AI 智能搜索弹窗 ====== -->
    <el-dialog v-model="showAiSearch" title="🤖 AI 智能搜索" width="500px" :before-close="closeAiSearch">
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

      <div v-if="aiResults.length" style="margin-top: 20px;">
        <el-divider>搜索结果</el-divider>
        <div v-for="article in aiResults" :key="article.id" class="ai-result-item">
          <a href="#" @click.prevent="viewDetail(article.id)" style="font-weight: bold; color: #409eff;">
            {{ article.title }}
          </a>
          <div style="font-size: 12px; color: #888;">{{ article.content?.slice(0, 80) }}...</div>
        </div>
      </div>
    </el-dialog>

    <!-- AI 悬浮按钮 -->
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
import { ref, onMounted } from "vue"
import axios from "axios"
import { ElMessage } from "element-plus"
import HeroSection from "./components/HeroSection.vue"
import Sidebar from "./components/Sidebar.vue"
// import amiyaImg from "../阿米娅.png"

const API_BASE = "http://localhost:8080/api"
const isLoggedIn = ref(false)
const currentUser = ref("")
const activeTab = ref("login")
const loading = ref(false)

// 弹窗状态
const authDialogVisible = ref(false)
const editorDialogVisible = ref(false)
const publishing = ref(false)

const loginForm = ref({ username: "", password: "" })
const registerForm = ref({ username: "", password: "", nickname: "" })
const newArticle = ref({ title: "", content: "" })
const articles = ref([])
const search = ref({ title: "", author: "" })
const commentInputs = ref({})
const expandedComments = ref({})
const detailVisible = ref(false)
const detailArticle = ref({})
const showAiSearch = ref(false)
const aiQuestion = ref("")
const aiResults = ref([])
const aiSearching = ref(false)
const liking = ref({})

const floatBtnStyle = ref({ bottom: "30px", right: "30px" })
let dragStart = { x: 0, y: 0 }
let hasMoved = false

// === 弹窗控制 ===

const openAuth = (tab) => {
  activeTab.value = tab
  authDialogVisible.value = true
}

const handlePublish = async () => {
  if (!newArticle.value.title.trim() || !newArticle.value.content.trim()) {
    ElMessage.warning("标题和内容不能为空")
    return
  }
  publishing.value = true
  try {
    await createArticle()
    editorDialogVisible.value = false
    newArticle.value = { title: "", content: "" }
  } finally {
    publishing.value = false
  }
}

// === Hero 区事件 ===

const handleHeroSearch = (query) => {
  search.value.title = query
  searchArticles()
  setTimeout(() => {
    document.querySelector(".content-layout")?.scrollIntoView({ behavior: "smooth", block: "start" })
  }, 200)
}

// === 拖拽 ===

const onDragStart = (e) => {
  const clientX = e.touches ? e.touches[0].clientX : e.clientX
  const clientY = e.touches ? e.touches[0].clientY : e.clientY
  const btn = e.currentTarget
  const rect = btn.getBoundingClientRect()
  floatBtnStyle.value = { left: rect.left + "px", top: rect.top + "px" }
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
      left: parseFloat(floatBtnStyle.value.left) + dx + "px",
      top: parseFloat(floatBtnStyle.value.top) + dy + "px",
    }
  }

  const onUp = () => {
    document.removeEventListener("mousemove", onMove)
    document.removeEventListener("mouseup", onUp)
    document.removeEventListener("touchmove", onMove)
    document.removeEventListener("touchend", onUp)
    if (!hasMoved) showAiSearch.value = true
  }

  document.addEventListener("mousemove", onMove)
  document.addEventListener("mouseup", onUp, { once: true })
  document.addEventListener("touchmove", onMove, { passive: false })
  document.addEventListener("touchend", onUp, { once: true })
}

// === API 方法 ===

const loadArticles = async () => {
  loading.value = true
  try {
    const res = await axios.get(`${API_BASE}/articles`)
    articles.value = res.data
  } finally {
    loading.value = false
  }
}

const createArticle = async () => {
  const token = localStorage.getItem("blog_token")
  await axios.post(`${API_BASE}/articles`, newArticle.value, {
    headers: { Authorization: `Bearer ${token}` },
  })
  ElMessage.success("发布成功")
  loadArticles()
}

const deleteArticle = async (id) => {
  const token = localStorage.getItem("blog_token")
  if (!token) return ElMessage.error("请先登录")
  try {
    const res = await axios.delete(`${API_BASE}/articles/${id}`, {
      headers: { Authorization: `Bearer ${token}` },
    })
    if (res.data.success) {
      ElMessage.success("删除成功")
      await loadArticles()
    } else {
      ElMessage.error(res.data.message || "删除失败")
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || "删除失败，请稍后重试")
  }
}

const login = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    ElMessage.warning("请输入用户名和密码")
    return
  }
  try {
    const res = await axios.post(`${API_BASE}/auth/login`, loginForm.value)
    localStorage.setItem("blog_token", res.data.token)
    localStorage.setItem("blog_user", res.data.nickname || res.data.username)
    isLoggedIn.value = true
    currentUser.value = localStorage.getItem("blog_user")
    authDialogVisible.value = false
    loginForm.value = { username: "", password: "" }
    loadArticles()
    ElMessage.success("登录成功")
  } catch (error) {
    ElMessage.error(error.response?.data?.message || "登录失败")
  }
}

const register = async () => {
  if (!registerForm.value.username || !registerForm.value.password || !registerForm.value.nickname) {
    ElMessage.warning("请填写所有字段")
    return
  }
  try {
    await axios.post(`${API_BASE}/auth/register`, registerForm.value)
    ElMessage.success("注册成功，请登录")
    activeTab.value = "login"
    registerForm.value = { username: "", password: "", nickname: "" }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || "注册失败")
  }
}

const logout = () => {
  localStorage.removeItem("blog_token")
  localStorage.removeItem("blog_user")
  isLoggedIn.value = false
  ElMessage.info("已退出")
}

const searchArticles = async () => {
  let url = `${API_BASE}/articles/search?`
  if (search.value.title) url += `title=${search.value.title}&`
  if (search.value.author) url += `author=${search.value.author}`
  const res = await axios.get(url)
  articles.value = res.data
}

const clearSearch = () => {
  search.value = { title: "", author: "" }
  loadArticles()
}

const viewDetail = async (id) => {
  await axios.post(`${API_BASE}/articles/${id}/view`)
  const res = await axios.get(`${API_BASE}/articles/${id}`)
  detailArticle.value = res.data
  detailVisible.value = true
  loadArticles()
}

const formatDate = (dateStr) => (dateStr ? new Date(dateStr).toLocaleDateString() : "未知")

const getVisibleComments = (article) => {
  if (!article.comments) return []
  if (expandedComments.value[article.id]) return article.comments
  return article.comments.slice(0, 2)
}

const expandComments = (id) => {
  expandedComments.value[id] = true
}

const likeArticle = async (id) => {
  const token = localStorage.getItem("blog_token")
  if (!token) {
    openAuth("login")
    return
  }
  liking.value[id] = true
  try {
    const res = await axios.post(`${API_BASE}/articles/${id}/like`, {}, {
      headers: { Authorization: `Bearer ${token}` },
    })
    if (res.data.code === 200 || res.data.message?.includes("点赞成功")) {
      const target = articles.value.find((a) => a.id === id)
      if (target) target.likeCount++
      ElMessage.success("点赞成功")
    } else {
      ElMessage({ type: "error", message: res.data.message || "点赞失败" })
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || "点赞失败")
  } finally {
    liking.value[id] = false
  }
}

const postComment = async (articleId) => {
  const token = localStorage.getItem("blog_token")
  if (!token) {
    openAuth("login")
    return
  }
  const content = commentInputs.value[articleId]
  if (!content) return
  await axios.post(
    `${API_BASE}/comments/article/${articleId}`,
    { content, author: localStorage.getItem("blog_user") || "匿名" },
    { headers: { Authorization: `Bearer ${token}` } }
  )
  commentInputs.value[articleId] = ""
  loadArticles()
}

const closeAiSearch = () => {
  showAiSearch.value = false
  aiQuestion.value = ""
  aiResults.value = []
}

const doAiSearch = async () => {
  const question = aiQuestion.value.trim()
  if (!question) {
    ElMessage.warning("请输入问题")
    return
  }
  if (question.includes("阅读量最高") || question.includes("最多阅读")) {
    const res = await axios.get(`${API_BASE}/articles/top-view`)
    aiResults.value = res.data.data ? [res.data.data] : []
    return
  }
  if (question.includes("点赞最多") || question.includes("最高点赞")) {
    const res = await axios.get(`${API_BASE}/articles/top-like`)
    aiResults.value = res.data.data ? [res.data.data] : []
    return
  }
  aiSearching.value = true
  try {
    const res = await axios.post(`${API_BASE}/articles/ai-search`, { question })
    aiResults.value = res.data.data || []
    if (aiResults.value.length === 0) ElMessage.info("没有找到相关文章")
  } catch (error) {
    ElMessage.error("AI 搜索失败")
  } finally {
    aiSearching.value = false
  }
}

onMounted(() => {
  loadArticles()
  const token = localStorage.getItem("blog_token")
  if (token) {
    isLoggedIn.value = true
    currentUser.value = localStorage.getItem("blog_user")
  }
})
</script>

<style>
*,
*::before,
*::after {
  font-family: "PingFang SC", "Microsoft YaHei", "微软雅黑", "苹方", -apple-system, BlinkMacSystemFont, sans-serif !important;
}

body {
  margin: 0;
  padding: 0;
  background: #f5f6f8;
}

.main-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px 60px;
}

/* 操作栏 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  margin: 0;
  font-size: 22px;
  font-weight: 800;
  color: #222;
}

/* 搜索栏 */
.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 28px;
  flex-wrap: wrap;
}

/* === 双栏布局 === */
.content-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 32px;
  align-items: start;
}

.article-list {
  min-width: 0;
}

/* === 文章卡片 === */
.article-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  transition: box-shadow 0.2s;
}

.article-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.card-title {
  margin: 0 0 10px;
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
  cursor: pointer;
  transition: color 0.15s;
  line-height: 1.4;
}

.card-title:hover {
  color: #409eff;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 14px;
  font-size: 13px;
  color: #999;
}

.meta-dot {
  color: #ddd;
}

.card-excerpt {
  margin: 0 0 16px;
  font-size: 14px;
  line-height: 1.7;
  color: #555;
}

/* 卡片底部 */
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.card-stats {
  display: flex;
  gap: 12px;
}

.stat-badge {
  font-size: 13px;
  color: #888;
  background: #f5f6f8;
  padding: 3px 10px;
  border-radius: 20px;
}

.read-more {
  font-size: 14px;
  font-weight: 600;
}

.arrow {
  display: inline-block;
  transition: transform 0.15s;
}

.read-more:hover .arrow {
  transform: translateX(4px);
}

/* 评论 */
.card-comments {
  padding-top: 12px;
}

.comments-divider {
  height: 1px;
  background: #f0f0f0;
  margin-bottom: 12px;
}

.comment-item {
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-author {
  font-size: 13px;
  color: #409eff;
  margin-right: 6px;
}

.comment-text {
  font-size: 13px;
  color: #444;
}

.comment-time {
  display: block;
  font-size: 11px;
  color: #bbb;
  margin-top: 2px;
}

/* 操作栏 */
.card-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 14px;
  flex-wrap: wrap;
}

.guest-actions {
  opacity: 0.65;
}

.comment-input-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 200px;
}

/* 侧边栏 */
.sidebar-wrapper {
  position: sticky;
  top: 80px;
}

.detail-stats {
  margin-top: 16px;
  color: #888;
}

.ai-result-item {
  margin-bottom: 12px;
  padding: 8px;
  background: #f5f5f5;
  border-radius: 8px;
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
  background: transparent !important;
  border: none !important;
  outline: none !important;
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

/* === 响应式 === */
@media (max-width: 768px) {
  .content-layout {
    grid-template-columns: 1fr;
  }

  .sidebar-wrapper {
    position: static;
  }

  .main-container {
    padding: 24px 16px 40px;
  }

  .card-title {
    font-size: 17px;
  }
}
</style>

