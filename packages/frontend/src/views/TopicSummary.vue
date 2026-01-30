<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Loading, showToast } from 'vant'
import { useTopicStore } from '../stores/topic'
import { useOpinionStore } from '../stores/opinion'
import { useAIStore } from '../stores/ai'

const route = useRoute()
const router = useRouter()
const topicStore = useTopicStore()
const opinionStore = useOpinionStore()
const aiStore = useAIStore()

const topicId = Number(route.params.id)
const summaryGenerated = ref(false)

onMounted(async () => {
  await topicStore.fetchTopic(topicId)
  await opinionStore.fetchOpinions(topicId)
  generateSummary()
})

const generateSummary = async () => {
  if (!topicStore.currentTopic || opinionStore.opinions.length === 0) {
    return
  }
  aiStore.clearResult()
  try {
    await aiStore.summary({
      topic: topicStore.currentTopic.title,
      opinions: opinionStore.opinions.map(o => ({
        stance: o.stance,
        content: o.content
      }))
    })
    summaryGenerated.value = true
  } catch {
    showToast('生成总结失败')
  }
}

const totalCount = computed(() => opinionStore.opinions.length)
const supportCount = computed(() => opinionStore.opinions.filter(o => o.stance === 'support').length)
const opposeCount = computed(() => opinionStore.opinions.filter(o => o.stance === 'oppose').length)

const goBack = () => router.back()
const goToSquare = () => router.push('/square')
</script>

<template>
  <div class="summary-page">
    <!-- Header -->
    <header class="header">
      <button class="back-btn" @click="goBack">←</button>
      <div class="page-title">📊 辩论总结</div>
      <div class="page-subtitle">观点总结 · 学习提升</div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
      <!-- Debate Info -->
      <section class="debate-info" v-if="topicStore.currentTopic">
        <div class="debate-title">{{ topicStore.currentTopic.title }}</div>
        <div class="debate-topic">{{ topicStore.currentTopic.description }}</div>
      </section>

      <!-- Stats Section -->
      <section class="stats-section">
        <div class="stat-card">
          <div class="stat-number">{{ totalCount }}</div>
          <div class="stat-label">总观点数</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ supportCount }}</div>
          <div class="stat-label">支持方</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ opposeCount }}</div>
          <div class="stat-label">反对方</div>
        </div>
      </section>

      <!-- AI Summary Section -->
      <section class="summary-section">
        <div class="section-title">
          <span>🤖</span>
          <span>AI 辩论总结</span>
        </div>
        <div class="summary-card">
          <Loading v-if="aiStore.loading" size="24px">AI 正在分析中...</Loading>
          <div v-else-if="aiStore.result" class="summary-text">{{ aiStore.result }}</div>
          <div v-else class="empty-state">暂无观点，无法生成总结</div>
        </div>
        <button v-if="summaryGenerated" class="regenerate-btn" @click="generateSummary">
          重新生成
        </button>
      </section>

      <!-- Action Buttons -->
      <section class="action-buttons">
        <button class="action-btn">分享总结</button>
        <button class="action-btn primary" @click="goToSquare">参与新辩题</button>
      </section>
    </main>

    <!-- Bottom Navigation -->
    <nav class="bottom-nav">
      <div class="nav-item">
        <div class="nav-icon">🏠</div>
        <div class="nav-label">首页</div>
      </div>
      <div class="nav-item active">
        <div class="nav-icon">💬</div>
        <div class="nav-label">思辩广场</div>
      </div>
      <div class="nav-item">
        <div class="nav-icon">📚</div>
        <div class="nav-label">优秀文库</div>
      </div>
      <div class="nav-item">
        <div class="nav-icon">👤</div>
        <div class="nav-label">个人中心</div>
      </div>
    </nav>
  </div>
</template>

<style scoped>
.summary-page {
  min-height: 100vh;
  background: #fff;
  max-width: 414px;
  margin: 0 auto;
  position: relative;
  box-shadow: 0 0 20px rgba(0,0,0,0.1);
}

.header {
  background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
  color: white;
  padding: 20px;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.header::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  50% { transform: translate(-20px, -20px) rotate(180deg); }
}

.back-btn {
  position: absolute;
  left: 20px;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255,255,255,0.2);
  border: none;
  color: white;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  font-size: 18px;
  cursor: pointer;
  z-index: 1;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 4px;
  position: relative;
  z-index: 1;
}

.page-subtitle {
  font-size: 12px;
  opacity: 0.9;
  position: relative;
  z-index: 1;
}

.main-content {
  padding: 20px;
  padding-bottom: 100px;
}

/* Debate Info */
.debate-info {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  border-left: 4px solid #ff9800;
}

.debate-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.debate-topic {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
}

/* Stats Section */
.stats-section {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 25px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 16px 12px;
  text-align: center;
  box-shadow: 0 2px 10px rgba(0,0,0,0.06);
}

.stat-number {
  font-size: 20px;
  font-weight: bold;
  color: #ff9800;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 11px;
  color: #666;
  font-weight: 500;
}

/* Summary Section */
.summary-section {
  margin-bottom: 25px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.summary-card {
  background: white;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  min-height: 150px;
}

.summary-text {
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  color: #333;
}

.empty-state {
  text-align: center;
  color: #999;
  padding: 40px 0;
}

.regenerate-btn {
  background: white;
  border: 2px solid #ff9800;
  color: #ff9800;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 12px;
  cursor: pointer;
  margin-top: 12px;
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.action-btn {
  flex: 1;
  background: white;
  border: 2px solid #ff9800;
  color: #ff9800;
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
}

.action-btn.primary {
  background: linear-gradient(135deg, #ff9800, #f57c00);
  color: white;
  border: none;
}

/* Bottom Navigation */
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: calc(100% - 40px);
  max-width: 374px;
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(10px);
  border-radius: 25px 25px 0 0;
  display: flex;
  justify-content: space-around;
  padding: 12px 0 20px;
  box-shadow: 0 -2px 20px rgba(0,0,0,0.1);
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 12px;
  cursor: pointer;
  border-radius: 15px;
  min-width: 60px;
}

.nav-item.active {
  color: #226b68;
  background: rgba(34,107,104,0.1);
}

.nav-icon {
  font-size: 20px;
  margin-bottom: 4px;
}

.nav-label {
  font-size: 10px;
  font-weight: 500;
}
</style>
