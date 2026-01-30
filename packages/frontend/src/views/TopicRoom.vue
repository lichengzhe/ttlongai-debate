<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Loading, showToast } from 'vant'
import { useTopicStore } from '../stores/topic'
import { useOpinionStore } from '../stores/opinion'
import { useAIStore } from '../stores/ai'
import AIAssistant from '../components/AIAssistant.vue'

const route = useRoute()
const router = useRouter()
const topicStore = useTopicStore()
const opinionStore = useOpinionStore()
const aiStore = useAIStore()
const filter = ref('all')
const showAI = ref(false)

const topicId = Number(route.params.id)

onMounted(() => {
  topicStore.fetchTopic(topicId)
  opinionStore.fetchOpinions(topicId)
})

const supportCount = computed(() =>
  opinionStore.opinions.filter(o => o.stance === 'support').length
)

const opposeCount = computed(() =>
  opinionStore.opinions.filter(o => o.stance === 'oppose').length
)

const filterOpinions = (stance: string) => {
  filter.value = stance
  opinionStore.fetchOpinions(topicId, stance === 'all' ? undefined : stance)
}

const askAIGuide = async () => {
  if (!topicStore.currentTopic) {
    showToast('加载中，请稍后')
    return
  }
  showAI.value = true
  aiStore.clearResult()
  try {
    await aiStore.guide({ topic: topicStore.currentTopic.title })
  } catch {
    showToast('AI 请求失败')
  }
}

const goToPublish = () => {
  router.push(`/topic/${topicId}/publish`)
}

const goToOpinion = (id: number) => {
  router.push(`/opinion/${id}`)
}

const goToSummary = () => {
  router.push(`/topic/${topicId}/summary`)
}

const goBack = () => {
  router.back()
}
</script>

<template>
  <div class="topic-room">
    <!-- Header -->
    <header class="header">
      <button class="back-btn" @click="goBack">←</button>
      <div class="page-title">💬 辩论房间</div>
      <div class="page-subtitle">{{ topicStore.currentTopic?.title || '加载中...' }}</div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
      <!-- Topic Card -->
      <section class="topic-card" v-if="topicStore.currentTopic">
        <div class="topic-title">{{ topicStore.currentTopic.title }}</div>
        <div class="topic-desc">{{ topicStore.currentTopic.description }}</div>
        <div class="topic-meta">
          <div class="topic-stats">
            <div class="stat-item">
              <span>👥</span>
              <span>{{ opinionStore.opinions.length }}人参与</span>
            </div>
            <div class="stat-item">
              <span>💬</span>
              <span>{{ opinionStore.opinions.length }}条观点</span>
            </div>
          </div>
          <div class="difficulty-badge difficulty-medium">中等难度</div>
        </div>
      </section>

      <!-- Opinion Stats -->
      <section class="opinion-stats">
        <div class="stat-card support">
          <div class="stat-icon">👍</div>
          <div class="stat-number">{{ supportCount }}</div>
          <div class="stat-label">支持观点</div>
        </div>
        <div class="stat-card oppose">
          <div class="stat-icon">👎</div>
          <div class="stat-number">{{ opposeCount }}</div>
          <div class="stat-label">反对观点</div>
        </div>
      </section>

      <!-- Opinions Section -->
      <section class="opinions-section">
        <div class="section-header">
          <div class="section-title">最新观点</div>
          <div class="filter-tabs">
            <div
              class="filter-tab"
              :class="{ active: filter === 'all' }"
              @click="filterOpinions('all')"
            >全部</div>
            <div
              class="filter-tab"
              :class="{ active: filter === 'support' }"
              @click="filterOpinions('support')"
            >支持</div>
            <div
              class="filter-tab"
              :class="{ active: filter === 'oppose' }"
              @click="filterOpinions('oppose')"
            >反对</div>
          </div>
        </div>

        <!-- Opinion Cards -->
        <div class="opinions-list">
          <div
            v-for="opinion in opinionStore.opinions"
            :key="opinion.id"
            class="opinion-card"
            :class="opinion.stance"
            @click="goToOpinion(opinion.id)"
          >
            <div class="opinion-header">
              <div class="user-avatar">{{ opinion.userName?.charAt(0) || '匿' }}</div>
              <div class="user-info">
                <div class="user-name">{{ opinion.userName || '匿名用户' }}</div>
                <div class="user-level">{{ opinion.userLevel || '思辨新手' }}</div>
              </div>
              <div class="opinion-stance" :class="'stance-' + opinion.stance">
                {{ opinion.stance === 'support' ? '支持' : '反对' }}
              </div>
            </div>
            <div class="opinion-content">{{ opinion.content }}</div>
            <div class="opinion-meta">
              <div class="opinion-actions">
                <div class="action-item">
                  <span>👍</span>
                  <span>{{ opinion.likeCount || 0 }}</span>
                </div>
                <div class="action-item">
                  <span>💬</span>
                  <span>{{ opinion.replyCount || 0 }}</span>
                </div>
              </div>
              <div>刚刚</div>
            </div>
          </div>
        </div>

        <Loading v-if="opinionStore.loading" />
      </section>
    </main>

    <!-- Publish Button -->
    <div class="publish-section">
      <button class="publish-btn" @click="goToPublish">
        ✍️ 发表我的观点
      </button>
    </div>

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

    <AIAssistant
      v-model:show="showAI"
      :loading="aiStore.loading"
      :result="aiStore.result"
      title="AI 思维引导"
      @adopt="() => {}"
    />
  </div>
</template>

<style scoped>
.topic-room {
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
  padding-bottom: 160px;
}

/* Topic Card */
.topic-card {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  border-left: 4px solid #226b68;
}

.topic-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
}

.topic-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.4;
  margin-bottom: 12px;
}

.topic-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.topic-stats {
  display: flex;
  gap: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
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

/* Opinion Stats */
.opinion-stats {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  border: 1px solid #e0e0e0;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(34, 107, 104, 0.15);
}

.stat-card.support {
  border-color: #4caf50;
  background: linear-gradient(135deg, #fff 0%, #f8fff8 100%);
}

.stat-card.oppose {
  border-color: #f44336;
  background: linear-gradient(135deg, #fff 0%, #fff8f8 100%);
}

.stat-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.stat-number {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #666;
}

/* Opinions Section */
.opinions-section {
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.filter-tabs {
  display: flex;
  background: #f5f5f5;
  border-radius: 20px;
  padding: 2px;
}

.filter-tab {
  padding: 6px 12px;
  border-radius: 18px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.filter-tab.active {
  background: linear-gradient(135deg, #226b68, #2a7c79);
  color: white;
}

.filter-tab:not(.active) {
  color: #666;
}

.filter-tab:not(.active):hover {
  background: #e0e0e0;
}

/* Opinion Card */
.opinion-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  border: 1px solid #e0e0e0;
  transition: all 0.3s ease;
  cursor: pointer;
}

.opinion-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(34, 107, 104, 0.15);
}

.opinion-card.support {
  border-left: 4px solid #4caf50;
}

.opinion-card.oppose {
  border-left: 4px solid #f44336;
}

.opinion-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #226b68, #2a7c79);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
  font-weight: bold;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
  color: #333;
  margin-bottom: 2px;
}

.user-level {
  font-size: 10px;
  color: #999;
}

.opinion-stance {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 10px;
  font-weight: bold;
}

.stance-support {
  background: #e8f5e8;
  color: #4caf50;
}

.stance-oppose {
  background: #ffebee;
  color: #f44336;
}

.opinion-content {
  font-size: 13px;
  color: #333;
  line-height: 1.4;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.opinion-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11px;
  color: #999;
}

.opinion-actions {
  display: flex;
  gap: 15px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  transition: color 0.3s ease;
}

.action-item:hover {
  color: #226b68;
}

/* Publish Button */
.publish-section {
  position: fixed;
  bottom: 80px;
  left: 50%;
  transform: translateX(-50%);
  width: calc(100% - 40px);
  max-width: 374px;
  z-index: 10;
}

.publish-btn {
  width: 100%;
  background: linear-gradient(135deg, #226b68, #2a7c79);
  color: white;
  border: none;
  padding: 14px 20px;
  border-radius: 25px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(34, 107, 104, 0.3);
}

.publish-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(34, 107, 104, 0.4);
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
