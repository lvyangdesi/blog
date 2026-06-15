<template>
  <div class="sidebar">
    <!-- 站点统计 -->
    <div class="sidebar-card">
      <h4 class="sidebar-title">📊 站点统计</h4>
      <div class="stats-grid">
        <div class="stat-item">
          <span class="stat-value">{{ totalArticles }}</span>
          <span class="stat-label">文章</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ totalComments }}</span>
          <span class="stat-label">评论</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ totalViews }}</span>
          <span class="stat-label">阅读</span>
        </div>
      </div>
    </div>

    <!-- 热门文章 -->
    <div class="sidebar-card">
      <h4 class="sidebar-title">🔥 热门文章</h4>
      <div v-if="topArticles.length" class="top-list">
        <div
          v-for="(article, idx) in topArticles"
          :key="article.id"
          class="top-item"
          @click="$emit('viewArticle', article.id)"
        >
          <span class="top-rank" :class="{ gold: idx === 0, silver: idx === 1, bronze: idx === 2 }">
            {{ idx + 1 }}
          </span>
          <div class="top-info">
            <span class="top-title">{{ article.title }}</span>
            <span class="top-meta">👁 {{ article.viewCount || 0 }}</span>
          </div>
        </div>
      </div>
      <div v-else class="empty-item">暂无数据</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue"

const props = defineProps({
  articles: { type: Array, default: () => [] },
})

defineEmits(["viewArticle"])

const totalArticles = computed(() => props.articles.length)
const totalComments = computed(() =>
  props.articles.reduce((sum, a) => sum + (a.comments?.length || 0), 0)
)
const totalViews = computed(() =>
  props.articles.reduce((sum, a) => sum + (a.viewCount || 0), 0)
)
const topArticles = computed(() =>
  [...props.articles]
    .sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0))
    .slice(0, 5)
)
</script>

<style scoped>
.sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.sidebar-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
}

.sidebar-title {
  margin: 0 0 16px;
  font-size: 15px;
  font-weight: 700;
  color: #333;
}

/* 统计 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.stat-item {
  text-align: center;
  padding: 8px 0;
  border-radius: 8px;
  background: #f7f8fa;
}

.stat-value {
  display: block;
  font-size: 22px;
  font-weight: 800;
  color: #409eff;
  line-height: 1.3;
}

.stat-label {
  display: block;
  font-size: 12px;
  color: #888;
  margin-top: 2px;
}

/* 热门文章 */
.top-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.top-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 6px 8px;
  border-radius: 8px;
  transition: background 0.15s;
}

.top-item:hover {
  background: #f0f4ff;
}

.top-rank {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 800;
  color: #fff;
  background: #d9d9d9;
}

.top-rank.gold {
  background: #f7b731;
}

.top-rank.silver {
  background: #a0aec0;
}

.top-rank.bronze {
  background: #c4a882;
}

.top-info {
  flex: 1;
  min-width: 0;
}

.top-title {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.top-meta {
  font-size: 11px;
  color: #aaa;
}

.empty-item {
  color: #bbb;
  font-size: 13px;
  text-align: center;
  padding: 12px 0;
}
</style>
