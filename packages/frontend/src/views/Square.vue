<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Loading } from 'vant'
import { useTopicStore } from '../stores/topic'

const router = useRouter()
const topicStore = useTopicStore()
const activeTab = ref('hot')

onMounted(() => {
  topicStore.fetchTopics()
})

const goToTopic = (id: number) => {
  router.push(`/topic/${id}`)
}

const goBack = () => {
  router.back()
}

const switchTab = (tab: string) => {
  activeTab.value = tab
}

const chatWithAI = () => {
  // Navigate to AI chat or show AI assistant
}
</script>

<template>
  <div class="square-page">
    <!-- Header -->
    <header class="header">
      <button class="back-btn" @click="goBack">←</button>
      <div class="page-title">💬 思辩广场</div>
      <div class="page-subtitle">热点话题辩论 · 思维训练</div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
      <!-- AI Assistant Section -->
      <section class="ai-assistant-section" @click="chatWithAI">
        <div class="assistant-header">
          <div class="assistant-avatar">🤖</div>
          <div class="assistant-info">
            <div class="assistant-name">跳跳龙AI教练</div>
            <div class="assistant-status">在线 · 点击开始对话</div>
          </div>
          <div class="assistant-indicator">
            <div class="pulse-dot"></div>
            <div class="chat-hint">💬</div>
          </div>
        </div>
        <div class="assistant-message">
          根据你的学习轨迹，我为你推荐了最适合的辩题。你在逻辑推理方面进步很快，建议挑战更有深度的议题！
        </div>
        <div class="recommendation-reason">
          <span class="reason-tag">基于你的兴趣</span>
          <span class="reason-tag">匹配你的水平</span>
          <span class="reason-tag">热门讨论中</span>
        </div>
      </section>

      <!-- Tab Navigation -->
      <nav class="tab-navigation">
        <div
          class="tab-item"
          :class="{ active: activeTab === 'hot' }"
          @click="switchTab('hot')"
        >🔥 热门</div>
        <div
          class="tab-item"
          :class="{ active: activeTab === 'daily' }"
          @click="switchTab('daily')"
        >⚡ 挑战</div>
        <div
          class="tab-item"
          :class="{ active: activeTab === 'classic' }"
          @click="switchTab('classic')"
        >📚 经典</div>
        <div
          class="tab-item"
          :class="{ active: activeTab === 'recommended' }"
          @click="switchTab('recommended')"
        >🎯 适合你</div>
      </nav>

      <!-- Topic Grid -->
      <div class="debate-grid">
        <div
          v-for="topic in topicStore.topics"
          :key="topic.id"
          class="debate-card"
          :class="{ featured: topic.id === 1 }"
          @click="goToTopic(topic.id)"
        >
          <div class="card-header">
            <div class="difficulty-badge difficulty-medium">适合你</div>
            <div class="match-score">匹配度 95%</div>
          </div>
          <div class="card-title">{{ topic.title }}</div>
          <div class="card-desc">{{ topic.description }}</div>
          <div class="card-meta">
            <div class="meta-stats">
              <span>👥 {{ topic.participantCount || 0 }}人</span>
              <span>💬 {{ topic.opinionCount || 0 }}条</span>
            </div>
            <div class="ai-insight">
              <span class="insight-icon">💡</span>
              <span class="insight-text">跳跳龙AI教练：这个辩题能帮你提升论证技巧</span>
            </div>
          </div>
        </div>
      </div>

      <Loading v-if="topicStore.loading" class="loading" />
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
.square-page {
  min-height: 100vh;
  background: #fff;
  max-width: 414px;
  margin: 0 auto;
  position: relative;
  box-shadow: 0 0 20px rgba(0,0,0,0.1);
}

.header {
  background: linear-gradient(135deg, #226b68 0%, #2a7c79 100%);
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
  transition: all 0.3s ease;
  z-index: 1;
}

.back-btn:hover {
  background: rgba(255,255,255,0.3);
  transform: translateY(-50%) scale(1.1);
}

.page-title {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 8px;
  position: relative;
  z-index: 1;
}

.page-subtitle {
  font-size: 14px;
  opacity: 0.9;
  position: relative;
  z-index: 1;
}

.main-content {
  padding: 20px;
  padding-bottom: 100px;
}

/* AI Assistant Section */
.ai-assistant-section {
  background: linear-gradient(135deg, #f0f8ff 0%, #e6f3ff 100%);
  border: 1px solid #226b68;
  border-radius: 16px;
  padding: 16px;
  margin-bottom: 20px;
  position: relative;
  overflow: hidden;
  cursor: pointer;
}

.ai-assistant-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #226b68, #4a9b96);
}

.assistant-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.assistant-avatar {
  font-size: 20px;
  width: 36px;
  height: 36px;
  background: #226b68;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.assistant-info {
  flex: 1;
}

.assistant-name {
  font-size: 14px;
  font-weight: 600;
  color: #226b68;
  margin-bottom: 2px;
}

.assistant-status {
  font-size: 11px;
  color: #666;
}

.assistant-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pulse-dot {
  width: 8px;
  height: 8px;
  background: #4caf50;
  border-radius: 50%;
  animation: pulse-dot 1.5s infinite;
}

@keyframes pulse-dot {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.2); }
}

.chat-hint {
  font-size: 16px;
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% { transform: translateY(0); }
  40% { transform: translateY(-4px); }
  60% { transform: translateY(-2px); }
}

.assistant-message {
  font-size: 13px;
  color: #333;
  line-height: 1.5;
  margin-bottom: 10px;
}

.recommendation-reason {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.reason-tag {
  font-size: 10px;
  padding: 2px 6px;
  background: rgba(34, 107, 104, 0.1);
  color: #226b68;
  border-radius: 8px;
  border: 1px solid rgba(34, 107, 104, 0.2);
}

/* Tab Navigation */
.tab-navigation {
  display: flex;
  background: #f5f5f5;
  border-radius: 25px;
  padding: 4px;
  margin-bottom: 20px;
}

.tab-item {
  flex: 1;
  padding: 8px 4px;
  text-align: center;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.tab-item.active {
  background: linear-gradient(135deg, #226b68, #2a7c79);
  color: white;
}

.tab-item:not(.active) {
  color: #666;
}

.tab-item:not(.active):hover {
  background: #e0e0e0;
}

/* Debate Grid */
.debate-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.debate-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #e0e0e0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  transition: all 0.3s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  min-height: 160px;
}

.debate-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(34, 107, 104, 0.15);
}

.debate-card.featured {
  border-color: #226b68;
  background: linear-gradient(135deg, #fff 0%, #f8fffe 100%);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.difficulty-badge {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 10px;
  font-weight: bold;
}

.difficulty-medium {
  background: #fff3e0;
  color: #ff9800;
}

.match-score {
  font-size: 11px;
  color: #226b68;
  font-weight: 600;
  background: rgba(34, 107, 104, 0.1);
  padding: 2px 6px;
  border-radius: 6px;
}

.card-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
  line-height: 1.3;
}

.card-desc {
  font-size: 11px;
  color: #666;
  line-height: 1.3;
  margin-bottom: 8px;
  flex: 1;
}

.card-meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-top: auto;
}

.meta-stats {
  display: flex;
  gap: 6px;
}

.meta-stats span {
  font-size: 9px;
  color: #888;
}

.ai-insight {
  display: flex;
  align-items: center;
  gap: 3px;
  background: rgba(34, 107, 104, 0.05);
  padding: 3px 6px;
  border-radius: 6px;
  border: 1px solid rgba(34, 107, 104, 0.1);
}

.insight-icon {
  font-size: 9px;
}

.insight-text {
  font-size: 9px;
  color: #226b68;
  font-weight: 500;
}

.loading {
  text-align: center;
  padding: 20px;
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
  border: 1px solid rgba(238,238,238,0.5);
  border-bottom: none;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 15px;
  min-width: 60px;
}

.nav-item.active {
  color: #226b68;
  background: rgba(34,107,104,0.1);
}

.nav-item:hover {
  background: rgba(34,107,104,0.05);
}

.nav-icon {
  font-size: 20px;
  margin-bottom: 4px;
  transition: all 0.3s ease;
}

.nav-item.active .nav-icon {
  transform: scale(1.1);
}

.nav-label {
  font-size: 10px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.nav-item.active .nav-label {
  font-weight: 600;
}
</style>
