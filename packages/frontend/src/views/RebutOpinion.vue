<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useOpinionStore } from '../stores/opinion'
import { useTopicStore } from '../stores/topic'
import { useAIStore } from '../stores/ai'
import AIAssistant from '../components/AIAssistant.vue'

const route = useRoute()
const router = useRouter()
const opinionStore = useOpinionStore()
const topicStore = useTopicStore()
const aiStore = useAIStore()

const opinionId = Number(route.params.id)
const rebutContent = ref('')
const showAI = ref(false)

onMounted(async () => {
  await opinionStore.fetchOpinion(opinionId)
  if (opinionStore.currentOpinion) {
    await topicStore.fetchTopic(opinionStore.currentOpinion.topicId)
    askAIRebut()
  }
})

const charCount = computed(() => rebutContent.value.length)
const canSubmit = computed(() => rebutContent.value.length >= 20)

const askAIRebut = async () => {
  if (!opinionStore.currentOpinion || !topicStore.currentTopic) {
    return
  }
  showAI.value = true
  aiStore.clearResult()
  try {
    await aiStore.rebut({
      topic: topicStore.currentTopic.title,
      opinion: opinionStore.currentOpinion.content
    })
  } catch {
    showToast('AI 请求失败')
  }
}

const adoptAIResult = (text: string) => {
  rebutContent.value = text
}

const submitRebut = async () => {
  if (rebutContent.value.length < 20) {
    showToast('反驳内容至少20个字')
    return
  }
  if (!opinionStore.currentOpinion) return

  const oppositeStance = opinionStore.currentOpinion.stance === 'support' ? 'oppose' : 'support'
  await opinionStore.submitOpinion(opinionStore.currentOpinion.topicId, {
    stance: oppositeStance,
    content: rebutContent.value
  })
  showToast('反驳发表成功')
  router.back()
}

const clearContent = () => {
  rebutContent.value = ''
}

const goBack = () => router.back()
</script>

<template>
  <div class="rebut-page">
    <!-- Header -->
    <header class="header">
      <button class="back-btn" @click="goBack">←</button>
      <div class="page-title">⚔️ 反驳观点</div>
      <div class="page-subtitle">观点交锋 · 思辩碰撞</div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
      <!-- Debate Info -->
      <section class="debate-info" v-if="topicStore.currentTopic">
        <div class="debate-title">{{ topicStore.currentTopic.title }}</div>
        <div class="debate-topic">{{ topicStore.currentTopic.description }}</div>
      </section>

      </section>

      <!-- Original Opinion -->
      <section class="my-view" v-if="opinionStore.currentOpinion">
        <div class="my-view-title">原观点 ({{ opinionStore.currentOpinion.stance === 'support' ? '支持' : '反对' }})</div>
        <div class="my-view-content">{{ opinionStore.currentOpinion.content }}</div>
      </section>

      <!-- Reply Section -->
      <section class="reply-section">
        <div class="reply-header">
          <div class="reply-title">💬 发表反驳</div>
          <button class="ai-btn" @click="askAIRebut">🤖 AI帮我反驳</button>
        </div>
        <textarea
          v-model="rebutContent"
          class="reply-input"
          placeholder="针对原观点进行反驳，阐述你的理由..."
          maxlength="500"
        ></textarea>
        <div class="char-count">{{ charCount }}/500</div>
        <div class="reply-actions">
          <button class="reply-btn" :disabled="!canSubmit" @click="submitRebut">发表反驳</button>
          <button class="reply-btn secondary" @click="clearContent">清空内容</button>
        </div>
      </section>
    </main>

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

    <AIAssistant
      v-model:show="showAI"
      :loading="aiStore.loading"
      :result="aiStore.result"
      title="AI 反驳建议"
      @adopt="adoptAIResult"
    />
  </div>
</template>

<style scoped>
.rebut-page {
  min-height: 100vh;
  background: #fff;
  max-width: 414px;
  margin: 0 auto;
  position: relative;
  box-shadow: 0 0 20px rgba(0,0,0,0.1);
}

.header {
  background: linear-gradient(135deg, #f44336 0%, #d32f2f 100%);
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
  border-left: 4px solid #f44336;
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

/* My View (Original Opinion) */
.my-view {
  background: linear-gradient(135deg, #226b68, #2a7c79);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  color: white;
  position: relative;
  overflow: hidden;
}

.my-view-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 12px;
  position: relative;
  z-index: 1;
}

.my-view-content {
  font-size: 13px;
  line-height: 1.6;
  position: relative;
  z-index: 1;
}

/* Reply Section */
.reply-section {
  background: #f8f9fa;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.reply-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.ai-btn {
  background: linear-gradient(135deg, #f44336, #d32f2f);
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 15px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
}

.reply-input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 14px;
  resize: vertical;
  min-height: 120px;
  transition: all 0.3s ease;
  font-family: inherit;
  box-sizing: border-box;
}

.reply-input:focus {
  outline: none;
  border-color: #f44336;
}

.char-count {
  text-align: right;
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.reply-actions {
  display: flex;
  gap: 10px;
  margin-top: 12px;
}

.reply-btn {
  background: linear-gradient(135deg, #f44336, #d32f2f);
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.reply-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.reply-btn.secondary {
  background: white;
  color: #f44336;
  border: 2px solid #f44336;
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
