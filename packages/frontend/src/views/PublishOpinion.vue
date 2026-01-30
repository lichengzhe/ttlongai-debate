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

const topicId = Number(route.params.id)
const stance = ref('')
const content = ref('')
const showAI = ref(false)

onMounted(() => {
  topicStore.fetchTopic(topicId)
})

const charCount = computed(() => content.value.length)
const charCountClass = computed(() => {
  if (charCount.value > 450) return 'error'
  if (charCount.value > 400) return 'warning'
  return ''
})

const canPublish = computed(() =>
  stance.value && content.value.length >= 20 && content.value.length <= 500
)

const selectStance = (s: string) => {
  stance.value = s
}

const submit = async () => {
  if (!stance.value) {
    showToast('请选择立场')
    return
  }
  if (content.value.length < 20) {
    showToast('观点内容至少20个字')
    return
  }
  await opinionStore.submitOpinion(topicId, {
    stance: stance.value,
    content: content.value
  })
  showToast('发表成功')
  router.back()
}

const askAI = async () => {
  if (!stance.value) {
    showToast('请先选择立场')
    return
  }
  if (!topicStore.currentTopic) {
    showToast('加载中，请稍后')
    return
  }
  showAI.value = true
  aiStore.clearResult()
  try {
    await aiStore.assist({
      topic: topicStore.currentTopic.title,
      stance: stance.value as 'support' | 'oppose',
      content: content.value || undefined
    })
  } catch {
    showToast('AI 请求失败')
  }
}

const adoptAIResult = (text: string) => {
  content.value = text
}

const useSuggestion = (text: string) => {
  content.value += text
}

const goBack = () => {
  if (content.value.length > 0) {
    if (confirm('确定要离开吗？你的观点内容将会丢失。')) {
      router.back()
    }
  } else {
    router.back()
  }
}
</script>

<template>
  <div class="publish-page">
    <!-- Header -->
    <header class="header">
      <button class="back-btn" @click="goBack">←</button>
      <div class="page-title">✍️ 发表观点</div>
      <div class="page-subtitle">分享你的独特见解</div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
      <!-- Topic Info -->
      <section class="topic-info" v-if="topicStore.currentTopic">
        <div class="topic-title">{{ topicStore.currentTopic.title }}</div>
        <div class="topic-desc">{{ topicStore.currentTopic.description }}</div>
      </section>

      <!-- Stance Selection -->
      <section class="stance-selection">
        <div class="section-title">选择你的立场</div>
        <div class="stance-options">
          <div
            class="stance-option support"
            :class="{ selected: stance === 'support' }"
            @click="selectStance('support')"
          >
            <div class="stance-icon">👍</div>
            <div class="stance-label">支持</div>
            <div class="stance-desc">认为观点正确</div>
          </div>
          <div
            class="stance-option oppose"
            :class="{ selected: stance === 'oppose' }"
            @click="selectStance('oppose')"
          >
            <div class="stance-icon">👎</div>
            <div class="stance-label">反对</div>
            <div class="stance-desc">认为观点有误</div>
          </div>
        </div>
      </section>

      <!-- Opinion Input -->
      <section class="opinion-input">
        <div class="input-label">表达你的观点</div>
        <div class="textarea-container">
          <textarea
            v-model="content"
            class="opinion-textarea"
            placeholder="请详细阐述你的观点，包括论据和论证过程..."
            maxlength="500"
          ></textarea>
          <div class="char-count" :class="charCountClass">{{ charCount }}/500</div>
        </div>
      </section>

      <!-- Writing Tips -->
      <section class="writing-tips">
        <div class="tips-title">
          <span>💡</span>
          <span>写作提示</span>
        </div>
        <ul class="tips-list">
          <li>明确表达你的立场和观点</li>
          <li>提供具体的论据和例子</li>
          <li>逻辑清晰，论证有力</li>
          <li>语言简洁明了，避免冗长</li>
        </ul>
      </section>

      <!-- AI Suggestions -->
      <section class="ai-suggestions">
        <div class="ai-header">
          <div class="ai-avatar">🤖</div>
          <div class="ai-name">跳跳龙AI助手</div>
          <button class="ai-btn" @click="askAI">AI 帮我写</button>
        </div>
        <div class="suggestion-item" @click="useSuggestion('从技术发展的角度来看，')">
          💭 可以从技术发展的角度分析
        </div>
        <div class="suggestion-item" @click="useSuggestion('考虑到情感和体验因素，')">
          🎨 考虑情感和体验因素
        </div>
        <div class="suggestion-item" @click="useSuggestion('引用具体案例，比如')">
          🔬 引用一些具体的案例
        </div>
      </section>
    </main>

    <!-- Publish Button -->
    <div class="publish-section">
      <button
        class="publish-btn"
        :disabled="!canPublish"
        @click="submit"
      >
        ✍️ 发布观点
      </button>
    </div>

    <AIAssistant
      v-model:show="showAI"
      :loading="aiStore.loading"
      :result="aiStore.result"
      title="AI 辩论助手"
      @adopt="adoptAIResult"
    />
  </div>
</template>

<style scoped>
.publish-page {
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

/* Topic Info */
.topic-info {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
  border-left: 4px solid #226b68;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.topic-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}

.topic-desc {
  font-size: 12px;
  color: #666;
  line-height: 1.4;
}

/* Stance Selection */
.stance-selection {
  margin-bottom: 20px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.stance-options {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.stance-option {
  background: white;
  border-radius: 12px;
  padding: 16px;
  text-align: center;
  border: 2px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.stance-option:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.stance-option.support.selected {
  border-color: #4caf50;
  background: linear-gradient(135deg, #fff 0%, #f0fff0 100%);
}

.stance-option.oppose.selected {
  border-color: #f44336;
  background: linear-gradient(135deg, #fff 0%, #fff0f0 100%);
}

.stance-icon {
  font-size: 28px;
  margin-bottom: 8px;
}

.stance-label {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.stance-desc {
  font-size: 11px;
  color: #999;
}

/* Opinion Input */
.opinion-input {
  margin-bottom: 20px;
}

.input-label {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.textarea-container {
  position: relative;
}

.opinion-textarea {
  width: 100%;
  min-height: 150px;
  padding: 16px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  resize: none;
  transition: border-color 0.3s ease;
  box-sizing: border-box;
}

.opinion-textarea:focus {
  outline: none;
  border-color: #226b68;
}

.char-count {
  position: absolute;
  bottom: 12px;
  right: 12px;
  font-size: 12px;
  color: #999;
}

.char-count.warning {
  color: #ff9800;
}

.char-count.error {
  color: #f44336;
}

/* Writing Tips */
.writing-tips {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
}

.tips-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
}

.tips-list {
  margin: 0;
  padding-left: 20px;
}

.tips-list li {
  font-size: 12px;
  color: #666;
  line-height: 1.8;
}

/* AI Suggestions */
.ai-suggestions {
  background: linear-gradient(135deg, #f0f8ff 0%, #e6f3ff 100%);
  border: 1px solid #226b68;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
}

.ai-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.ai-avatar {
  font-size: 20px;
  width: 32px;
  height: 32px;
  background: #226b68;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ai-name {
  flex: 1;
  font-size: 13px;
  font-weight: 600;
  color: #226b68;
}

.ai-btn {
  background: linear-gradient(135deg, #226b68, #2a7c79);
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 15px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.ai-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(34, 107, 104, 0.3);
}

.suggestion-item {
  background: white;
  border-radius: 8px;
  padding: 10px 12px;
  margin-bottom: 8px;
  font-size: 12px;
  color: #333;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(34, 107, 104, 0.1);
}

.suggestion-item:last-child {
  margin-bottom: 0;
}

.suggestion-item:hover {
  background: rgba(34, 107, 104, 0.05);
  transform: translateX(4px);
}

/* Publish Button */
.publish-section {
  position: fixed;
  bottom: 20px;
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

.publish-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(34, 107, 104, 0.4);
}

.publish-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  box-shadow: none;
}
</style>
