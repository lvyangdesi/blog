<template>
  <div class="hero-wrapper">
    <!-- 顶部导航（搜索 + 写文章 都在这里） -->
    <nav class="hero-nav" :class="{ solid: scrolled }">
      <div class="nav-inner">
        <span class="nav-brand">📝 我的博客</span>

        <!-- 导航搜索 -->
        <div class="nav-search">
          <input
            v-model="query"
            class="nav-search-input"
            placeholder="搜索文章..."
            @keyup.enter="handleSearch"
          />
          <button class="nav-search-btn" @click="handleSearch">🔍</button>
        </div>

        <!-- 导航操作 -->
        <div class="nav-actions">
          <template v-if="isLoggedIn">
            <el-button size="small" round class="nav-write-btn" @click="$emit('startWriting')">
              ✍️ 写文章
            </el-button>
            <span class="nav-user">👋 {{ currentUser }}</span>
            <el-button size="small" round @click="handleLogout">退出</el-button>
          </template>
          <template v-else>
            <el-button size="small" round @click="$emit('showLogin')">登录</el-button>
            <el-button size="small" round type="primary" @click="$emit('showRegister')">注册</el-button>
          </template>
        </div>
      </div>
    </nav>

    <!-- Hero 背景区（纯视觉） -->
    <div class="hero-bg" :style="{ backgroundImage: 'url(' + bgImg + ')' }">
      <div class="hero-overlay"></div>
      <div class="hero-content">
        <h1 class="hero-title">我的博客</h1>
        <p class="hero-subtitle">分享技术，记录生活</p>
      </div>

      <div class="scroll-hint" @click="scrollDown">
        <span class="scroll-text">向下探索</span>
        <span class="scroll-arrow">↓</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from "vue"
import bgImg from "../../背景.png"

const props = defineProps({
  isLoggedIn: Boolean,
  currentUser: String,
})

const emit = defineEmits(["showLogin", "showRegister", "logout", "startWriting", "search"])

const query = ref("")
const scrolled = ref(false)

const onScroll = () => {
  scrolled.value = window.scrollY > 60
}

const handleSearch = () => {
  if (query.value.trim()) {
    emit("search", query.value.trim())
  }
}

const handleLogout = () => {
  emit("logout")
}

const scrollDown = () => {
  window.scrollTo({ top: window.innerHeight, behavior: "smooth" })
}

onMounted(() => window.addEventListener("scroll", onScroll))
onUnmounted(() => window.removeEventListener("scroll", onScroll))
</script>

<style scoped>
.hero-wrapper {
  position: relative;
}

/* === 导航栏 === */
.hero-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  padding: 12px 0;
  transition: background 0.25s, box-shadow 0.25s;
}

.hero-nav.solid {
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.08);
}

.nav-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.nav-brand {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  transition: color 0.25s;
  flex-shrink: 0;
}

.hero-nav.solid .nav-brand {
  color: #333;
}

/* 导航搜索 */
.nav-search {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(8px);
  border-radius: 20px;
  padding: 0 4px 0 14px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  max-width: 260px;
  flex: 1;
  min-width: 0;
  transition: background 0.2s;
}

.nav-search:focus-within {
  background: rgba(255, 255, 255, 0.28);
}

.hero-nav.solid .nav-search {
  background: #f0f2f5;
  border-color: #e0e0e0;
}

.hero-nav.solid .nav-search:focus-within {
  background: #e8eaed;
}

.nav-search-input {
  border: none;
  outline: none;
  background: transparent;
  padding: 6px 0;
  font-size: 13px;
  color: #fff;
  width: 100%;
  min-width: 0;
  font-family: inherit;
}

.hero-nav.solid .nav-search-input {
  color: #333;
}

.nav-search-input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.hero-nav.solid .nav-search-input::placeholder {
  color: #aaa;
}

.nav-search-btn {
  width: 30px;
  height: 30px;
  border: none;
  border-radius: 50%;
  background: transparent;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: background 0.15s;
}

.nav-search-btn:hover {
  background: rgba(255, 255, 255, 0.15);
}

.hero-nav.solid .nav-search-btn {
  color: #888;
}

.hero-nav.solid .nav-search-btn:hover {
  background: #e0e0e0;
}

/* 导航操作 */
.nav-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.nav-user {
  color: #fff;
  font-size: 14px;
  transition: color 0.25s;
}

.hero-nav.solid .nav-user {
  color: #333;
}

.nav-write-btn {
  font-weight: 600;
}

/* === Hero 背景 === */
.hero-bg {
  position: relative;
  width: 100%;
  height: 100vh;
  min-height: 600px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    135deg,
    rgba(0, 0, 0, 0.55) 0%,
    rgba(0, 0, 0, 0.35) 50%,
    rgba(0, 0, 0, 0.55) 100%
  );
}

/* === Hero 内容 === */
.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
  color: #fff;
  padding: 0 20px;
  margin-top: -40px;
}

.hero-title {
  font-size: 56px;
  font-weight: 800;
  letter-spacing: 2px;
  margin: 0 0 12px;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
}

.hero-subtitle {
  font-size: 20px;
  opacity: 0.85;
  margin: 0;
  font-weight: 300;
  letter-spacing: 4px;
}

/* 滚动提示 */
.scroll-hint {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  transition: opacity 0.3s;
  animation: float 2s ease-in-out infinite;
}

.scroll-hint:hover {
  opacity: 1;
}

.scroll-text {
  font-size: 12px;
  letter-spacing: 2px;
}

.scroll-arrow {
  font-size: 20px;
  line-height: 1;
}

@keyframes float {
  0%, 100% { transform: translateX(-50%) translateY(0); }
  50% { transform: translateX(-50%) translateY(8px); }
}

/* 响应式 */
@media (max-width: 768px) {
  .hero-title {
    font-size: 36px;
  }
  .hero-subtitle {
    font-size: 16px;
    letter-spacing: 2px;
    margin: 0;
  }
  .nav-brand {
    font-size: 17px;
  }
  .nav-user {
    display: none;
  }
}

@media (max-width: 640px) {
  .nav-search {
    display: none;
  }
}
</style>
