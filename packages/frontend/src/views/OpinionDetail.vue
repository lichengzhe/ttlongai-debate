<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NavBar, Field, Button, showToast } from 'vant'
import { useOpinionStore } from '../stores/opinion'
import { getReplies, createReply, type Reply } from '../api/reply'

const route = useRoute()
const router = useRouter()
const opinionStore = useOpinionStore()

const opinionId = Number(route.params.id)
const replies = ref<Reply[]>([])
const replyContent = ref('')

onMounted(async () => {
  await opinionStore.fetchOpinion(opinionId)
  const res = await getReplies(opinionId)
  replies.value = res.data
})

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

const goBack = () => router.back()
</script>

<template>
  <div class="opinion-detail">
    <NavBar title="观点详情" left-arrow @click-left="goBack" />

    <div class="main-content">
      <div class="opinion-card" v-if="opinionStore.currentOpinion">
        <div class="opinion-header">
          <div class="user-avatar">
            {{ opinionStore.currentOpinion.userName?.charAt(0) }}
          </div>
          <div class="user-info">
            <div class="user-name">{{ opinionStore.currentOpinion.userName }}</div>
            <div class="user-level">{{ opinionStore.currentOpinion.userLevel }}</div>
          </div>
        </div>
        <div class="opinion-content">{{ opinionStore.currentOpinion.content }}</div>
      </div>

      <div class="replies-section">
        <div class="section-title">回复讨论 ({{ replies.length }})</div>
        <div class="reply-card" v-for="reply in replies" :key="reply.id">
          <div class="reply-header">
            <div class="reply-avatar">{{ reply.userName?.charAt(0) }}</div>
            <div class="reply-name">{{ reply.userName }}</div>
          </div>
          <div class="reply-content">{{ reply.content }}</div>
        </div>
      </div>

      <div class="reply-input">
        <Field v-model="replyContent" type="textarea" rows="2" placeholder="发表你的看法..." />
        <Button type="primary" size="small" @click="submitReply">发表</Button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.opinion-detail {
  min-height: 100vh;
  background: #f5f7fa;
}

.main-content {
  padding: 16px;
}

.opinion-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 16px;
  border-left: 4px solid #4caf50;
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
  background: #226b68;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-name {
  font-size: 15px;
  font-weight: 600;
}

.user-level {
  font-size: 11px;
  color: #999;
}

.opinion-content {
  font-size: 14px;
  line-height: 1.6;
}

.replies-section {
  margin-bottom: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 12px;
}

.reply-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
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
  background: #226b68;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

.reply-name {
  font-size: 12px;
  font-weight: 600;
}

.reply-content {
  font-size: 13px;
  line-height: 1.5;
}

.reply-input {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}
</style>
