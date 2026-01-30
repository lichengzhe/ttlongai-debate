<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useOpinionStore } from '../stores/opinion'
import { useTopicStore } from '../stores/topic'
import { useAIStore } from '../stores/ai'
import { getReplies, createReply, type Reply } from '../api/reply'
import AIAssistant from '../components/AIAssistant.vue'

const route = useRoute()
const router = useRouter()
const opinionStore = useOpinionStore()
const topicStore = useTopicStore()
const aiStore = useAIStore()

const opinionId = Number(route.params.id)
const replies = ref<Reply[]>([])
const replyContent = ref('')
const showAI = ref(false)

onMounted(async () => {
  await opinionStore.fetchOpinion(opinionId)
  if (opinionStore.currentOpinion) {
    await topicStore.fetchTopic(opinionStore.currentOpinion.topicId)
  }
  const res = await getReplies(opinionId)
  replies.value = res.data
})

const canSubmit = computed(() => replyContent.value.trim().length >= 5)

const submitReply = async () => {
  if (replyContent.value.length < 5) {
    showToast('回复内容至少5个字')
    return
  }
  await createReply(opinionId, replyContent.value)
  showToast('回复成功')
  replyContent.value = ''
  const res = await getReplies(opinionId)
  replies.value = res.data
}

const askAIReview = async () => {
  if (!opinionStore.currentOpinion || !topicStore.currentTopic) {
    showToast('加载中，请稍后')
    return
  }
  showAI.value = true
  aiStore.clearResult()
  try {
    await aiStore.review({
      topic: topicStore.currentTopic.title,
      opinion: opinionStore.currentOpinion.content
    })
  } catch {
    showToast('AI 请求失败')
  }
}

const adoptAIResult = (text: string) => {
  replyContent.value = text
}

const goBack = () => router.back()
</script>

<template>
  <div class="opinion-page">
    <!-- Header -->
    <header class="header">
      <button class="back-btn" @click="goBack">←</button>
      <div class="page-title">💬 观点详情</div>
      <div class="page-subtitle">深度讨论与交流</div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
      <!-- Opinion Detail Card -->
      <section
        class="opinion-detail-card"
        :class="opinionStore.currentOpinion?.stance"
        v-if="opinionStore.currentOpinion"
      >
        <div class="opinion-header">
          <div class="user-avatar">
            {{ opinionStore.currentOpinion.userName?.charAt(0) || '匿' }}
          </div>
          <div class="user-info">
            <div class="user-name">{{ opinionStore.currentOpinion.userName || '匿名用户' }}</div>
            <div class="user-level">{{ opinionStore.currentOpinion.userLevel || '思辨新手' }}</div>
          </div>
          <div class="opinion-stance" :class="'stance-' + opinionStore.currentOpinion.stance">
            {{ opinionStore.currentOpinion.stance === 'support' ? '支持' : '反对' }}
          </div>
        </div>
        <div class="opinion-content">{{ opinionStore.currentOpinion.content }}</div>
        <div class="opinion-meta">
          <div class="opinion-actions">
            <div class="action-item">
              <span>👍</span>
              <span>{{ opinionStore.currentOpinion.likeCount || 0 }}</span>
            </div>
            <div class="action-item" @click="askAIReview">
              <span>🤖</span>
              <span>AI点评</span>
            </div>
          </div>
          <div>刚刚</div>
        </div>
      </section>

      <!-- Replies Section -->
      <section class="replies-section">
        <div class="section-header">
          <div class="section-title">回复讨论</div>
          <div class="reply-count">{{ replies.length }}条回复</div>
        </div>

        <div class="replies-list">
          <div class="reply-card" v-for="reply in replies" :key="reply.id">
            <div class="reply-header">
              <div class="reply-avatar">{{ reply.userName?.charAt(0) || '匿' }}</div>
              <div class="reply-user-info">
                <div class="reply-user-name">{{ reply.userName || '匿名用户' }}</div>
                <div class="reply-user-level">思辨新手</div>
              </div>
            </div>
            <div class="reply-content">{{ reply.content }}</div>
            <div class="reply-meta">
              <div class="reply-actions">
                <div class="reply-action-item">
                  <span>👍</span>
                  <span>0</span>
                </div>
                <div class="reply-action-item">
                  <span>💬</span>
                  <span>回复</span>
                </div>
              </div>
              <div>刚刚</div>
            </div>
          </div>
        </div>
      </section>

      <!-- Reply Input Section -->
      <section class="reply-input-section">
        <div class="reply-input-label">发表你的看法</div>
        <textarea
          v-model="replyContent"
          class="reply-textarea"
          placeholder="分享你的观点，参与讨论..."
        ></textarea>
        <button
          class="reply-submit-btn"
          :disabled="!canSubmit"
          @click="submitReply"
        >
          发表回复
        </button>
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

    <AIAssistant
      v-model:show="showAI"
      :loading="aiStore.loading"
      :result="aiStore.result"
      title="AI 观点点评"
      @adopt="adoptAIResult"
    />
  </div>
</template>

<style scoped>
.opinion-page {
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

/* Opinion Detail Card */
.opinion-detail-card {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  border-left: 4px solid #4caf50;
}

.opinion-detail-card.oppose {
  border-left-color: #f44336;
}

.opinion-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 15px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #226b68, #2a7c79);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
  font-weight: bold;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 2px;
}

.user-level {
  font-size: 11px;
  color: #999;
}

.opinion-stance {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 11px;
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
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  margin-bottom: 15px;
}

.opinion-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.opinion-actions {
  display: flex;
  gap: 20px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.action-item:hover {
  background: rgba(34, 107, 104, 0.1);
  color: #226b68;
}

/* Replies Section */
.replies-section {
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

.reply-count {
  font-size: 12px;
  color: #999;
}

/* Reply Card */
.reply-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  border: 1px solid #e0e0e0;
  transition: all 0.3s ease;
}

.reply-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(34, 107, 104, 0.15);
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.reply-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #226b68, #2a7c79);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 12px;
  font-weight: bold;
}

.reply-user-info {
  flex: 1;
}

.reply-user-name {
  font-size: 12px;
  font-weight: 600;
  color: #333;
  margin-bottom: 2px;
}

.reply-user-level {
  font-size: 10px;
  color: #999;
}

.reply-content {
  font-size: 13px;
  color: #333;
  line-height: 1.5;
  margin-bottom: 10px;
}

.reply-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11px;
  color: #999;
}

.reply-actions {
  display: flex;
  gap: 15px;
}

.reply-action-item {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  transition: color 0.3s ease;
}

.reply-action-item:hover {
  color: #226b68;
}

/* Reply Input Section */
.reply-input-section {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  border: 1px solid #e0e0e0;
}

.reply-input-label {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}

.reply-textarea {
  width: 100%;
  min-height: 80px;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 13px;
  line-height: 1.5;
  resize: vertical;
  transition: all 0.3s ease;
  font-family: inherit;
  box-sizing: border-box;
}

.reply-textarea:focus {
  outline: none;
  border-color: #226b68;
}

.reply-submit-btn {
  background: linear-gradient(135deg, #226b68, #2a7c79);
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-top: 8px;
}

.reply-submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(34, 107, 104, 0.3);
}

.reply-submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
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
  transition: all 0.3s ease;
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
